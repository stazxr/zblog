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

    /** 同一会话恰好被另一节点续签时，重新读取最新快照。 */
    private static final int MAX_ATTEMPTS = 3;
    private static final int LOCK_COUNT = 256;
    private static final ReentrantLock[] SESSION_LOCKS = new ReentrantLock[LOCK_COUNT];

    static {
        for (int i = 0; i < LOCK_COUNT; i++) {
            SESSION_LOCKS[i] = new ReentrantLock();
        }
    }

    /**
     * 存储令牌。
     *
     * @param uid      用户的唯一标识符（通常是用户 ID）
     * @param token    令牌信息
     * @param duration 令牌的有效时间，单位为秒
     */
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
            if (current != null && differentSession(current, token)) {
                GlobalCache.remove(tokenAccessTimeKey(current));
            }
            GlobalCache.put(key, token.copy(), duration, TimeUnit.SECONDS);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 更新访问令牌
     *
     * @param uid      用户的唯一标识符（通常是用户 ID）
     * @param token    令牌信息
     */
    @Override
    public void update(String uid, TokenPayload token) {
        validateToken(uid, token);
        ReentrantLock lock = getLock(uid);
        lock.lock();
        try {
            String key = tokenKey(uid);
            TokenPayload current = GlobalCache.get(key);
            if (current == null || differentSession(current, token)) {
                throw new IllegalStateException("会话已过期或发生变化");
            }
            if (token.isKickOut()) {
                for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
                    TokenPayload kicked = current.copy();
                    kicked.setKickOut(true);
                    if (GlobalCache.replaceIfEquals(key, current, kicked)) {
                        return;
                    }
                    current = GlobalCache.get(key);
                    if (current == null || differentSession(current, token)) {
                        break;
                    }
                }
                throw new IllegalStateException("会话已过期或发生变化");
            }
            if (current.isKickOut()) {
                throw new IllegalStateException("会话已被踢出");
            }
            if (Objects.equals(current.getAccessTokenId(), token.getAccessTokenId())) {
                return;
            }
            Date renewTime = token.getRenewTime();
            if (renewTime == null || (current.getRenewTime() != null && !renewTime.after(current.getRenewTime()))) {
                throw new IllegalStateException("续签快照已失效");
            }
            TokenPayload updated = current.copy();
            updated.setAccessTokenId(token.getAccessTokenId());
            updated.setRenewTime(renewTime);
            if (!GlobalCache.replaceIfEquals(key, current, updated)) {
                throw new IllegalStateException("会话已过期或发生变化");
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * 条件更新访问令牌。只有当前会话、刷新令牌和原访问令牌均匹配，且会话未过期、未被踢出时才允许更新。
     * 不延长会话有效期。
     *
     * @param uid 用户ID
     * @param refreshTokenId 当前刷新令牌ID
     * @param expectedAccessTokenId 读取会话时的访问令牌ID
     * @param accessTokenId 新访问令牌ID
     * @param renewTime 续签时间
     * @param expirationTime 刷新令牌过期时间（提交时再次检查）
     * @return 是否成功提交续签
     */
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
            return GlobalCache.replaceIfEquals(key, current, updated);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 获取令牌。
     *
     * @param uid 用户的唯一标识符（通常是用户 ID）
     * @return 令牌信息，若不存在则返回 null
     */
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

    /**
     * 移除令牌。
     *
     * @param uid 用户的唯一标识符（通常是用户 ID）
     */
    @Override
    public void remove(String uid) {
        removeCurrent(uid, null);
    }

    /**
     * 仅删除指定登录周期的会话，避免旧请求注销新登录。
     *
     * @param uid 用户的唯一标识符（通常是用户 ID）
     * @param sessionId 会话ID
     * @return 是否删除成功
     */
    @Override
    public boolean removeSession(String uid, String sessionId) {
        return removeCurrent(uid, Objects.requireNonNull(sessionId, "sessionId"));
    }

    /**
     * 记录令牌访问时间。
     *
     * @param token 令牌信息
     * @param accessTime  访问时间
     */
    @Override
    public void updateAccessTime(TokenPayload token, Date accessTime) {
        Objects.requireNonNull(token, "token");
        Objects.requireNonNull(accessTime, "accessTime");
        ReentrantLock lock = getLock(token.getUserId());
        lock.lock();
        try {
            String key = tokenKey(token.getUserId());
            TokenPayload current = GlobalCache.get(key);
            if (current == null || current.isKickOut() || differentSession(current, token)) {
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

    /**
     * 加载令牌访问时间
     *
     * @param token 令牌信息
     */
    @Override
    public void loadLastAccessTime(TokenPayload token) {
        String millis = GlobalCache.get(tokenAccessTimeKey(token));
        Date latest = millis == null ? token.getLoginTime() : new Date(Long.parseLong(millis));
        Date previous = token.getLastAccessTime();
        if (previous == null || (latest != null && latest.after(previous))) {
            token.setLastAccessTime(latest == null ? null : new Date(latest.getTime()));
        }
    }

    // 管理端可按用户强制下线，普通注销必须匹配原会话。
    private boolean removeCurrent(String uid, String expectedSession) {
        ReentrantLock lock = getLock(uid);
        lock.lock();
        try {
            String key = tokenKey(uid);
            for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
                TokenPayload token = GlobalCache.get(key);
                if (token == null || (expectedSession != null && !expectedSession.equals(token.getSessionId()))) {
                    return false;
                }
                // 管理端也只删除第一次读取到的登录会话，不追删并发的新登录。
                expectedSession = token.getSessionId();
                if (GlobalCache.removeIfEquals(key, token)) {
                    GlobalCache.remove(tokenAccessTimeKey(token));
                    return true;
                }
            }
            throw new IllegalStateException("会话并发更新，注销失败");
        } finally {
            lock.unlock();
        }
    }

    private void validateToken(String uid, TokenPayload token) {
        if (token == null || uid == null || !uid.equals(token.getUserId()) || token.getAccessTokenId() == null) {
            throw new IllegalArgumentException("会话参数无效");
        }
    }

    private boolean differentSession(TokenPayload current, TokenPayload token) {
        return !Objects.equals(current.getUserId(), token.getUserId())
            || !Objects.equals(current.getRefreshTokenId(), token.getRefreshTokenId())
            || (current.getRefreshTokenId() == null
                && !Objects.equals(current.getAccessTokenId(), token.getAccessTokenId())
        );
    }

    private String tokenKey(String uid) {
        return String.format(TOKEN_CACHE_KEY, uid);
    }

    // 开启续签时，同一登录周期复用刷新令牌ID；否则使用访问令牌ID隔离不同登录。
    private String tokenAccessTimeKey(TokenPayload token) {
        return String.format(TOKEN_ACCESS_TIME_CACHE_KEY, token.getUserId(), token.getSessionId());
    }

    private ReentrantLock getLock(String uid) {
        int hash = Objects.requireNonNull(uid, "uid").hashCode();
        return SESSION_LOCKS[(hash ^ (hash >>> 16)) & (LOCK_COUNT - 1)];
    }
}
