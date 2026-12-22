package com.github.stazxr.zblog.foundation.cache;

import com.github.stazxr.zblog.foundation.cache.memory.MemoryCache;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.*;

class PutIfGreaterTest {
    private final Cache<String, String> cache = new MemoryCache<>();

    @Test
    void preserveGreaterValueAndExpiry() {
        assertEquals(-10L, cache.putIfGreater("key", -10, 1, TimeUnit.MINUTES));
        assertEquals(-2L, cache.putIfGreater("key", -2, 60, TimeUnit.SECONDS));
        assertEquals(-2L, cache.putIfGreater("key", -3, 1, TimeUnit.SECONDS));
        assertEquals(-2L, cache.putIfGreater("key", -2, 1, TimeUnit.SECONDS));
        assertTrue(cache.getTtl("key") > 1000);
        assertThrows(IllegalArgumentException.class, () -> cache.putIfGreater("key", 1, 1, TimeUnit.NANOSECONDS));
    }

    @Test
    void retainLargestLongAcrossConcurrentWrites() {
        LongStream.range(0, 500).parallel().forEach(i ->
                cache.putIfGreater("id", Long.MAX_VALUE - i, 1, TimeUnit.MINUTES));
        assertEquals(Long.toString(Long.MAX_VALUE), cache.get("id"));
    }
}
