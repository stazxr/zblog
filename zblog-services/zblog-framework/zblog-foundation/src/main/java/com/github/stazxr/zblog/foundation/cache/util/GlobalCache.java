package com.github.stazxr.zblog.foundation.cache.util;

import com.github.stazxr.zblog.foundation.cache.Cache;
import com.github.stazxr.zblog.foundation.cache.CacheInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 全局缓存工具类。
 *
 * @author SunTao
 * @since 2024-08-22
 */
public final class GlobalCache {
    /**
     * 全局缓存实例（必须在应用启动时初始化）
     */
    private static Cache<String, Object> CACHE;

    private GlobalCache() {
        // 工具类禁止实例化
    }

    /**
     * 初始化全局缓存，只能初始化一次
     */
    public static synchronized void init(Cache<String, Object> cache) {
        if (CACHE != null) {
            return; // 已初始化，不覆盖
        }
        if (cache == null) {
            throw new IllegalArgumentException("Cache instance cannot be null");
        }
        CACHE = cache;
    }

    private static void checkInitialized() {
        if (CACHE == null) {
            throw new IllegalStateException("GlobalCache not initialized. Please call GlobalCache.init(...) at startup.");
        }
    }

    public static void put(String key, Object value) {
        checkInitialized();
        CACHE.put(key, value, -1, TimeUnit.MILLISECONDS);
    }

    public static void put(String key, Object value, long timeout, TimeUnit unit) {
        checkInitialized();
        CACHE.put(key, value, timeout, unit);
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(String key) {
        checkInitialized();
        return (T) CACHE.get(key);
    }

    public static void remove(String... keys) {
        checkInitialized();
        if (keys != null) {
            for (String key : keys) {
                CACHE.remove(key);
            }
        }
    }

    /**
     * 键不存在或新值更大时，原子写入十进制字符串并设置有效期。
     * 新值相同或更小时，保留原值和剩余有效期。同一键应统一使用本方法更新。
     *
     * @param key     缓存键
     * @param value   待比较的有符号长整数
     * @param timeout 写入成功后的有效期，换算后至少为 1 毫秒
     * @param unit    有效期的时间单位
     * @return 本次比较后实际保留的数值
     * @throws IllegalArgumentException 有效期或时间单位无效
     */
    public static long putIfGreater(String key, long value, long timeout, TimeUnit unit) {
        checkInitialized();
        return CACHE.putIfGreater(key, value, timeout, unit);
    }

    public static long expire(String key) {
        checkInitialized();
        return CACHE.getTtl(key);
    }

    public static List<CacheInfo> scan(String pattern, boolean showValue) {
        checkInitialized();
        List<CacheInfo> cacheInfoList = new ArrayList<>();
        Map<String, Object> dataList = CACHE.scan(pattern);
        if (dataList != null && !dataList.isEmpty()) {
            String simpleName = CACHE.getClass().getSimpleName();
            for (String key : dataList.keySet()) {
                CacheInfo cacheInfo = new CacheInfo();
                cacheInfo.setKey(key);
                cacheInfo.setValue(dataList.get(key));
                cacheInfo.setTtl(CACHE.getTtl(key));
                cacheInfo.setCachePool(simpleName);
                cacheInfo.setShowValue(showValue);
                cacheInfoList.add(cacheInfo);
            }
        }
        return cacheInfoList;
    }

    public static Boolean setIfAbsent(String key, Object value, long timeout, TimeUnit unit) {
        checkInitialized();
        return CACHE.setIfAbsent(key, value, timeout, unit);
    }

    @SuppressWarnings("unchecked")
    public static <T> T getOrLoad(String key, Supplier<T> loader, long timeout, TimeUnit unit) {
        checkInitialized();
        return (T) CACHE.getOrLoad(key, (Supplier<Object>) loader, timeout, unit);
    }

    /**
     * TTL 随机抖动，避免雪崩
     */
    public static long jitter(long timeout) {
        long delta = Math.max(1, timeout / 10);
        return timeout + ThreadLocalRandom.current().nextLong(delta);
    }
}
