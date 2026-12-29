package com.github.stazxr.zblog.foundation.cache.util;

import com.github.stazxr.zblog.foundation.cache.Cache;
import com.github.stazxr.zblog.foundation.cache.CacheSample;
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

    /**
     * 查询剩余有效期，不修改过期时间。
     *
     * @param key 缓存键
     * @return 剩余毫秒数，-1 表示永久有效，-2 表示键不存在
     */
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

    /**
     * 按条件采集当前缓存引擎的键和剩余有效期，不读取缓存值。
     *
     * @param filter 缓存键筛选条件
     * @return 包含引擎名称、扫描数量、截断标记和匹配键剩余有效期的样本
     */
    public static CacheSample sample(java.util.function.Predicate<String> filter) {
        checkInitialized();
        return CACHE.sample(filter);
    }

    /**
     * 删除指定缓存，并将底层缓存的删除结果返回给调用方。
     *
     * @param key 缓存键
     * @return 删除成功返回 true，键不存在时返回 false
     */
    public static boolean evict(String key) {
        checkInitialized();
        return CACHE.evict(key);
    }

    /**
     * 精确查询单个键的剩余有效期，不遍历缓存池。调用方负责判断是否允许查询该键。
     *
     * @param key     完整缓存键
     * @param allowed 是否允许查询，传入 false 时跳过有效期查询
     * @return 未获允许或键无效时返回空样本，键不存在时剩余有效期为 -2
     */
    public static CacheSample sampleKey(String key, boolean allowed) {
        checkInitialized();
        CacheSample sample = new CacheSample(CACHE.getClass().getSimpleName().replace("Cache", ""));
        if (allowed && sample.accept(key, name -> true)) {
            sample.getEntries().put(key, CACHE.getTtl(key));
        }
        return sample;
    }

    /**
     * 获取当前缓存引擎提供的运行指标，统计范围由具体引擎决定。
     *
     * @return 可用的运行指标，未提供指标时返回空映射
     */
    public static Map<String, Object> metrics() {
        checkInitialized();
        return CACHE.metrics();
    }

    /** 原子消费一次性缓存。 */
    @SuppressWarnings("unchecked")
    public static <T> T getAndRemove(String key) {
        checkInitialized();
        return (T) CACHE.getAndRemove(key);
    }

    /**
     * 仅当旧值匹配且尚未过期时原子替换，保留原到期时间。
     *
     * @param key 缓存键
     * @param expected 读取的旧值
     * @param replacement 新值
     * @return 是否替换成功，永久键或已失效的键返回 false
     */
    public static boolean replaceIfEquals(String key, Object expected, Object replacement) {
        checkInitialized();
        return CACHE.replaceIfEquals(key, expected, replacement);
    }

    /** 仅释放当前请求持有的记录。 */
    public static boolean removeIfEquals(String key, Object expected) {
        checkInitialized();
        return CACHE.removeIfEquals(key, expected);
    }

    /** 仅扫描数据，避免为在线会话逐条查询 TTL。 */
    public static Map<String, Object> scanValues(String pattern) {
        checkInitialized();
        return CACHE.scan(pattern);
    }
}
