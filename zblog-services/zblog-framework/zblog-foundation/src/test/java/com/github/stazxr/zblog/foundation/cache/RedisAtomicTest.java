package com.github.stazxr.zblog.foundation.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.security.jwt.storage.TokenPayload;
import com.github.stazxr.zblog.foundation.security.jwt.storage.impl.JwtTokenStorageImpl;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Date;
import com.github.stazxr.zblog.foundation.cache.autoconfigure.RedisAutoConfiguration;
import com.github.stazxr.zblog.foundation.cache.redis.RedisCache;
import com.github.stazxr.zblog.foundation.ratelimit.autoconfigure.RateLimitAutoConfiguration;
import com.github.stazxr.zblog.foundation.ratelimit.core.RateLimitService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** 指定独立测试实例的 redis.test.port 后运行，测试键均有过期时间。 */
@EnabledIfSystemProperty(named = "redis.test.port", matches = "[0-9]+")
class RedisAtomicTest {
    private static LettuceConnectionFactory factory;
    private static RedisCache<String, Object> cache;

    @BeforeAll
    static void init() {
        factory = new LettuceConnectionFactory("127.0.0.1", Integer.getInteger("redis.test.port"));
        factory.afterPropertiesSet();
        cache = new RedisCache<>(new RedisAutoConfiguration().redisTemplate(factory, new ObjectMapper()));
    }

    @AfterAll
    static void close() {
        factory.destroy();
    }

    @Test
    void consumeOnceAndCompareOwner() {
        String key = UUID.randomUUID().toString();
        cache.put(key, "验证码", 30, TimeUnit.SECONDS);
        assertEquals("验证码", cache.scan(key + "*").get(key));
        assertFalse(cache.removeIfEquals(key, "old"));
        assertEquals(1, IntStream.range(0, 16).parallel()
                .filter(i -> "验证码".equals(cache.getAndRemove(key))).count());
        cache.put(key, "owner", 30, TimeUnit.SECONDS);
        assertTrue(cache.removeIfEquals(key, "owner"));
        assertNull(cache.get(key));
    }

    @Test
    void waitingReaderSeesSlowLoaderResult() throws Exception {
        String key = UUID.randomUUID().toString();
        cache.put("redisCacheLock:" + key, "busy", 200, TimeUnit.MILLISECONDS);
        assertEquals("loaded", cache.getOrLoad(key, () -> "loaded", 30, TimeUnit.SECONDS));
        assertEquals("loaded", cache.getAndRemove(key));
    }

    @Test
    void rejectedUserDoesNotUseIpQuota() {
        RateLimitService limiter = new RateLimitService(new StringRedisTemplate(factory),
                new RateLimitAutoConfiguration().rateLimitScript());
        String id = UUID.randomUUID().toString();
        assertTrue(limiter.tryAcquire(id, 30, 1));
        assertFalse(limiter.tryAcquire(Arrays.asList(id + "-ip", id), 30, 1));
        assertTrue(limiter.tryAcquire(id + "-ip", 30, 1));
    }

    @Test
    void redisSessionPreservesNewLoginAndAccessTime() {
        Object previous = ReflectionTestUtils.getField(GlobalCache.class, "CACHE");
        String uid = UUID.randomUUID().toString();
        JwtTokenStorageImpl storage = new JwtTokenStorageImpl();
        ReflectionTestUtils.setField(GlobalCache.class, "CACHE", cache);
        try {
            Date now = new Date();
            storage.put(uid, new TokenPayload(uid, "test", now, "a1", "r1"), 60);
            Date latest = new Date(now.getTime() + 1000);
            storage.updateAccessTime(storage.get(uid), latest);
            assertEquals(latest, storage.get(uid).getLastAccessTime());
            assertTrue(storage.renewAccessToken(uid, "r1", "a1", "a2", now, new Date(now.getTime() + 60000)));
            storage.put(uid, new TokenPayload(uid, "test", now, "a3", "r2"), 60);
            assertFalse(storage.removeSession(uid, "r1"));
            assertEquals("a3", storage.get(uid).getAccessTokenId());
            assertTrue(storage.removeSession(uid, "r2"));
            assertNull(storage.get(uid));
        } finally {
            ReflectionTestUtils.setField(GlobalCache.class, "CACHE", previous);
        }
    }

    /**
     * 验证外置比较脚本能准确处理负数、跨符号更新和相邻的长整数边界值。
     */
    @Test
    void competingNodesReplaceOnlyOneSnapshotAndKeepExpiry() {
        String key = UUID.randomUUID().toString();
        cache.put(key, new TokenPayload(key, "test", new Date(), "old", "session"), 30, TimeUnit.SECONDS);
        long ttl = cache.getTtl(key);
        TokenPayload snapshot = (TokenPayload) cache.get(key);
        long winners = IntStream.range(0, 16).parallel().filter(i -> {
            TokenPayload next = snapshot.copy();
            next.setAccessTokenId("new" + i);
            return cache.replaceIfEquals(key, snapshot, next);
        }).count();
        assertEquals(1, winners);
        assertTrue(cache.getTtl(key) > 0 && cache.getTtl(key) <= ttl);
        assertFalse(cache.removeIfEquals(key, snapshot));
        TokenPayload latest = (TokenPayload) cache.getAndRemove(key);
        assertTrue(latest.getAccessTokenId().startsWith("new"));
        assertFalse(cache.replaceIfEquals(key, latest, snapshot));
        assertNull(cache.get(key));
    }

    @Test
    void putIfGreaterPreservesLongPrecision() {
        String key = UUID.randomUUID().toString();
        assertEquals(Long.MIN_VALUE, cache.putIfGreater(key, Long.MIN_VALUE, 30, TimeUnit.SECONDS));
        assertEquals(-2L, cache.putIfGreater(key, -2L, 30, TimeUnit.SECONDS));
        assertEquals(-2L, cache.putIfGreater(key, -10L, 30, TimeUnit.SECONDS));
        assertEquals(Long.MAX_VALUE - 1, cache.putIfGreater(key, Long.MAX_VALUE - 1, 30, TimeUnit.SECONDS));
        assertEquals(Long.MAX_VALUE, cache.putIfGreater(key, Long.MAX_VALUE, 30, TimeUnit.SECONDS));
        assertEquals(Long.MAX_VALUE, cache.putIfGreater(key, Long.MAX_VALUE - 1, 30, TimeUnit.SECONDS));
        assertEquals(String.valueOf(Long.MAX_VALUE), cache.getAndRemove(key));
    }
}
