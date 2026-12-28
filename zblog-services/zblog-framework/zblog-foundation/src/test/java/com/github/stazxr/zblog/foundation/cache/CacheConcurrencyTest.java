package com.github.stazxr.zblog.foundation.cache;

import com.github.stazxr.zblog.foundation.cache.memory.MemoryCache;
import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.captcha.CaptchaCache;
import com.github.stazxr.zblog.foundation.captcha.CaptchaVerifyResult;
import com.github.stazxr.zblog.foundation.captcha.handler.CaptchaHandlerImpl;
import com.github.stazxr.zblog.foundation.idempotence.Idempotent;
import com.github.stazxr.zblog.foundation.idempotence.IdempotentAspect;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 验证缓存消费与幂等租约的并发语义。 */
class CacheConcurrencyTest {
    @BeforeAll
    static void init() {
        GlobalCache.init(new MemoryCache<>());
    }

    @Test
    void captchaCanOnlyBeVerifiedOnce() {
        CaptchaHandlerImpl handler = new CaptchaHandlerImpl(null);
        String id = UUID.randomUUID().toString();
        CaptchaCache.put(id, "1234", 60);
        assertEquals(1, IntStream.range(0, 64).parallel()
                .filter(i -> handler.verifyCaptcha(id, "1234") == CaptchaVerifyResult.SUCCESS).count());
        CaptchaCache.put(id, "1234", 60);
        assertEquals(CaptchaVerifyResult.INCORRECT, handler.verifyCaptcha(id, "wrong"));
        assertEquals(CaptchaVerifyResult.EXPIRED, handler.verifyCaptcha(id, "1234"));
        assertEquals(CaptchaVerifyResult.EXPIRED, handler.verifyCaptcha("missing", "1234"));
    }

    @Test
    void expiredKeysAreInvisibleAndCanBeReused() throws InterruptedException {
        MemoryCache<String, Object> cache = new MemoryCache<>();
        cache.put("item", "old", 1, TimeUnit.MILLISECONDS);
        Thread.sleep(20);
        assertTrue(cache.scan("item*").isEmpty());
        assertTrue(cache.setIfAbsent("item", "new", 1, TimeUnit.MINUTES));
        assertFalse(cache.removeIfEquals("item", "old"));
        assertEquals("new", cache.getAndRemove("item"));
        assertNull(cache.getAndRemove("item"));
        assertThrows(IllegalArgumentException.class, () -> cache.put("item", "a", 1, TimeUnit.NANOSECONDS));
    }

    @Idempotent(key = "#_c + ':' + #_m + ':' + #p0")
    public void action(String id) {
    }

    @Test
    void failedRequestCannotReleaseReplacementLease() throws Throwable {
        Method method = getClass().getMethod("action", String.class);
        String id = UUID.randomUUID().toString();
        String key = "idempotent:" + getClass().getName() + ":action:" + id;
        ProceedingJoinPoint point = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        when(point.getSignature()).thenReturn(signature);
        when(signature.getMethod()).thenReturn(method);
        when(point.getTarget()).thenReturn(this);
        when(point.getArgs()).thenReturn(new Object[]{id});
        RuntimeException failure = new RuntimeException();
        when(point.proceed()).thenAnswer(call -> {
            assertNotNull(GlobalCache.get(key));
            GlobalCache.put(key, "replacement");
            throw failure;
        });
        assertSame(failure, assertThrows(RuntimeException.class,
                () -> new IdempotentAspect().around(point, method.getAnnotation(Idempotent.class))));
        assertEquals("replacement", GlobalCache.getAndRemove(key));
    }
}
