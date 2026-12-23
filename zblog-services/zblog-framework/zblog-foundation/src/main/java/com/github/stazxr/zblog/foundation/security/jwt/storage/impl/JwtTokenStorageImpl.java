package com.github.stazxr.zblog.foundation.security.jwt.storage.impl;

import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.security.jwt.storage.JwtTokenStorage;
import com.github.stazxr.zblog.foundation.security.jwt.storage.TokenPayload;

import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 该类实现了 {@link JwtTokenStorage} 接口，提供了对令牌进行存储、获取、过期处理的功能。
 * 该实现基于缓存 {@link GlobalCache} 存储 JWT。
 *
 * @author SunTao
 * @since 2022-01-19
 */
public class JwtTokenStorageImpl implements JwtTokenStorage {
    /**
     * 令牌信息缓存键模板。
     */
    private static final String TOKEN_CACHE_KEY = "TOKEN:%s";
    private static final String TOKEN_ACCESS_TIME_CACHE_KEY = "TOKEN_ACCESS_TIME:%s:%s";

    private final ConcurrentHashMap<String, ReentrantLock> updateLockMap = new ConcurrentHashMap<>();

    /**
     * 存储令牌。
     *
     * @param uid      用户的唯一标识符（通常是用户 ID）
     * @param token    令牌信息
     * @param duration 令牌的有效时间，单位为秒
     */
    @Override
    public void put(String uid, TokenPayload token, int duration) {
        GlobalCache.put(tokenKey(uid), token, duration, TimeUnit.SECONDS);
    }

    /**
     * 刷新令牌。
     *
     * @param uid   用户的唯一标识符（通常是用户 ID）
     * @param token 令牌信息
     */
    @Override
    public void update(String uid, TokenPayload token) {
        ReentrantLock lock = getLock(uid);
        lock.lock();
        try {
            String cacheKey = tokenKey(uid);
            long ttl = GlobalCache.expire(cacheKey);
            if (ttl <= 0) {
                throw new IllegalStateException("会话已过期");
            }
            GlobalCache.put(cacheKey, token, ttl, TimeUnit.MILLISECONDS);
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
        TokenPayload token = GlobalCache.get(tokenKey(uid));
        if (token != null) {
            loadLastAccessTime(token);
        }
        return token;
    }

    /**
     * 移除令牌。
     *
     * @param uid 用户的唯一标识符（通常是用户 ID）
     */
    @Override
    public void remove(String uid) {
        // 与续签共用用户锁，避免当前节点的续签请求在注销后写回令牌。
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

    /**
     * 记录令牌访问时间。
     *
     * @param token      令牌信息
     * @param accessTime 访问时间
     */
    @Override
    public void updateAccessTime(TokenPayload token, Date accessTime) {
        Date lastAccessTime = token.getLastAccessTime();
        if (lastAccessTime != null && !accessTime.after(lastAccessTime)) {
            return;
        }

        long ttl = GlobalCache.expire(tokenKey(token.getUserId()));
        if (ttl > 0) {
            // 只更新独立的访问时间，沿用令牌剩余有效期，避免迟到的请求覆盖较新的时间。
            long latest = GlobalCache.putIfGreater(tokenAccessTimeKey(token), accessTime.getTime(), ttl, TimeUnit.MILLISECONDS);
            token.setLastAccessTime(new Date(latest));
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
        if (millis != null) {
            token.setLastAccessTime(new Date(Long.parseLong(millis)));
        } else if (token.getLastAccessTime() == null) {
            token.setLastAccessTime(token.getLoginTime());
        }
    }

    private String tokenKey(String uid) {
        return String.format(TOKEN_CACHE_KEY, uid);
    }

    // 续签仅更换短令牌，同一登录周期复用访问时间。
    private String tokenAccessTimeKey(TokenPayload token) {
        return String.format(TOKEN_ACCESS_TIME_CACHE_KEY, token.getUserId(), token.getRefreshTokenId());
    }

    private ReentrantLock getLock(String uid) {
        return updateLockMap.computeIfAbsent(uid, k -> new ReentrantLock());
    }
}
