package com.github.stazxr.zblog.foundation.security.jwt.storage.impl;

import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.security.jwt.storage.JwtTokenStorage;
import com.github.stazxr.zblog.foundation.security.jwt.storage.TokenPayload;

import java.util.Date;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 基于 {@link GlobalCache} 的 JWT 会话存储。
 * 同一 JVM 内，同一用户的登录、续签、踢出、注销及访问时间更新使用同一分段锁。
 * 多实例共享 Redis 时，本地锁不提供跨实例的原子性保证。
 *
 * @author SunTao
 * @since 2022-01-19
 */
public class JwtTokenStorageImpl implements JwtTokenStorage {
    private static final String TOKEN_CACHE_KEY = "TOKEN:%s";
    private static final String TOKEN_ACCESS_TIME_CACHE_KEY = "TOKEN_ACCESS_TIME:%s:%s";

    private static final int LOCK_COUNT = 256;
    private static final ReentrantLock[] SESSION_LOCKS = new ReentrantLock[LOCK_COUNT];

    static {
        for (int i = 0; i < LOCK_COUNT; i++) {
            SESSION_LOCKS[i] = new ReentrantLock();
        }
    }

    @Override
    public void put(String uid, TokenPayload token, int duration) {
        validateToken(uid, token);
        if (duration <= 0) {
            throw new IllegalArgumentException("会话有效期必须大于零");
        }
        ReentrantLock lock = getLock(uid);
        lock.lock();
        try {
            String key = tokenKey(uid);
            TokenPayload current = GlobalCache.get(key);
            if (current != null && !sameSession(current, token)) {
                GlobalCache.remove(tokenAccessTimeKey(current));
            }
            GlobalCache.put(key, token.copy(), duration, TimeUnit.SECONDS);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void update(String uid, TokenPayload token) {
        validateToken(uid, token);
        ReentrantLock lock = getLock(uid);
        lock.lock();
        try {
            String key = tokenKey(uid);
            TokenPayload current = GlobalCache.get(key);
            if (current == null || !sameSession(current, token)) {
                throw new IllegalStateException("会话已过期或发生变化");
            }
            TokenPayload updated = current.copy();
            if (token.isKickOut()) {
                // 踢出只更新状态，不能将旧快照中的访问令牌覆盖回去。
                updated.setKickOut(true);
            } else {
                if (current.isKickOut()) {
                    throw new IllegalStateException("会话已被踢出");
                }
                if (!Objects.equals(current.getAccessTokenId(), token.getAccessTokenId())) {
                    Date renewTime = token.getRenewTime();
                    if (renewTime == null || (current.getRenewTime() != null && !renewTime.after(current.getRenewTime()))) {
                        throw new IllegalStateException("续签快照已失效");
                    }
                    updated.setAccessTokenId(token.getAccessTokenId());
                    updated.setRenewTime(renewTime);
                }
            }
            if (!writeWithRemainingTtl(key, updated)) {
                throw new IllegalStateException("会话已过期");
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean renewAccessToken(String uid, String refreshTokenId, String expectedAccessTokenId,
                                    String accessTokenId, Date renewTime, Date expirationTime) {
        if (refreshTokenId == null || expectedAccessTokenId == null || accessTokenId == null || renewTime == null
                || expirationTime == null || expectedAccessTokenId.equals(accessTokenId)) {
            throw new IllegalArgumentException("续签参数无效");
        }
        ReentrantLock lock = getLock(uid);
        lock.lock();
        try {
            String key = tokenKey(uid);
            TokenPayload current = GlobalCache.get(key);
            if (!new Date().before(expirationTime) || current == null || current.isKickOut() || !uid.equals(current.getUserId())
                    || !refreshTokenId.equals(current.getRefreshTokenId())
                    || !expectedAccessTokenId.equals(current.getAccessTokenId())) {
                return false;
            }
            TokenPayload updated = current.copy();
            updated.setAccessTokenId(accessTokenId);
            updated.setRenewTime(renewTime);
            return writeWithRemainingTtl(key, updated);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public TokenPayload get(String uid) {
        ReentrantLock lock = getLock(uid);
        lock.lock();
        try {
            TokenPayload token = GlobalCache.get(tokenKey(uid));
            if (token == null) {
                return null;
            }
            TokenPayload snapshot = token.copy();
            loadLastAccessTime(snapshot);
            return snapshot;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void remove(String uid) {
        ReentrantLock lock = getLock(uid);
        lock.lock();
        try {
            TokenPayload token = GlobalCache.get(tokenKey(uid));
            GlobalCache.remove(tokenKey(uid));
            if (token != null) {
                GlobalCache.remove(tokenAccessTimeKey(token));
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void updateAccessTime(TokenPayload token, Date accessTime) {
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(accessTime, "accessTime");
        ReentrantLock lock = getLock(token.getUserId());
        lock.lock();
        try {
            String key = tokenKey(token.getUserId());
            TokenPayload current = GlobalCache.get(key);
            if (current == null || current.isKickOut() || !sameSession(current, token)) {
                return;
            }
            long ttl = GlobalCache.expire(key);
            if (ttl > 0) {
                loadLastAccessTime(token);
                Date lastAccessTime = token.getLastAccessTime();
                if (lastAccessTime == null || accessTime.after(lastAccessTime)) {
                    long latest = GlobalCache.putIfGreater(tokenAccessTimeKey(token), accessTime.getTime(), ttl, TimeUnit.MILLISECONDS);
                    token.setLastAccessTime(new Date(latest));
                }
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void loadLastAccessTime(TokenPayload token) {
        String millis = GlobalCache.get(tokenAccessTimeKey(token));
        Date latest = millis == null ? token.getLoginTime() : new Date(Long.parseLong(millis));
        Date previous = token.getLastAccessTime();
        if (previous == null || (latest != null && latest.after(previous))) {
            token.setLastAccessTime(latest == null ? null : new Date(latest.getTime()));
        }
    }

    private boolean writeWithRemainingTtl(String key, TokenPayload token) {
        long ttl = GlobalCache.expire(key);
        if (ttl <= 0) {
            return false;
        }
        GlobalCache.put(key, token.copy(), ttl, TimeUnit.MILLISECONDS);
        return true;
    }

    private void validateToken(String uid, TokenPayload token) {
        if (token == null || uid == null || !uid.equals(token.getUserId()) || token.getAccessTokenId() == null) {
            throw new IllegalArgumentException("会话参数无效");
        }
    }

    private boolean sameSession(TokenPayload current, TokenPayload token) {
        return Objects.equals(current.getUserId(), token.getUserId())
                && Objects.equals(current.getRefreshTokenId(), token.getRefreshTokenId())
                && (current.getRefreshTokenId() != null || Objects.equals(current.getAccessTokenId(), token.getAccessTokenId()));
    }

    private String tokenKey(String uid) {
        return String.format(TOKEN_CACHE_KEY, uid);
    }

    // 开启续签时，同一登录周期复用刷新令牌ID；否则使用访问令牌ID隔离不同登录。
    private String tokenAccessTimeKey(TokenPayload token) {
        String sessionId = token.getRefreshTokenId() == null ? token.getAccessTokenId() : token.getRefreshTokenId();
        return String.format(TOKEN_ACCESS_TIME_CACHE_KEY, token.getUserId(), sessionId);
    }

    private ReentrantLock getLock(String uid) {
        int hash = Objects.requireNonNull(uid, "uid").hashCode();
        return SESSION_LOCKS[(hash ^ (hash >>> 16)) & (LOCK_COUNT - 1)];
    }
}
