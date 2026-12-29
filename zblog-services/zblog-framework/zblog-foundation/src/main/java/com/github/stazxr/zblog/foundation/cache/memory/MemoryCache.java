package com.github.stazxr.zblog.foundation.cache.memory;

import com.github.stazxr.zblog.foundation.cache.BaseCache;
import com.github.stazxr.zblog.foundation.cache.Cache;
import com.github.stazxr.zblog.foundation.cache.CacheSample;
import com.github.stazxr.zblog.util.collection.TimeMap;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 基于内存的缓存实现，使用 {@link TimeMap} 进行缓存存储和管理。
 *
 * @param <K> 键类型
 * @param <V> 值类型
 *
 * @author SunTao
 * @since 2024-08-22
 */
public class MemoryCache<K, V> extends BaseCache<K, V> {
    protected final TimeMap<K, V> cacheMap = new TimeMap<>();

    /**
     * 固定分段锁，避免缓存键过期后仍被锁池引用
     */
    private final Object[] locks = new Object[256];

    public MemoryCache() {
        java.util.Arrays.setAll(locks, index -> new Object());
    }

    /**
     * 获取缓存值
     *
     * @param key 缓存键
     * @return 缓存值，不存在返回 null
     */
    @Override
    public V get(K key) {
        return cacheMap.get(key);
    }

    /**
     * 模糊查询缓存池数据
     *
     * @param pattern 查询参数
     * @return 缓存池
     */
    @Override
    public Map<K, V> scan(String pattern) {
        return cacheMap.scanKey(pattern);
    }

    /**
     * 放入缓存
     *
     * @param key     缓存键
     * @param value   缓存值
     * @param timeout 过期时间
     * @param unit    时间单位
     */
    @Override
    public void put(K key, V value, long timeout, TimeUnit unit) {
        if (value == null) {
            remove(key);
            return;
        }

        synchronized (getLock(key)) {
            cacheMap.put(key, value, timeout > 0 ? Cache.toPositiveMillis(timeout, unit) : -1);
        }
    }

    /**
     * 删除缓存
     *
     * @param key 缓存键
     */
    @Override
    public void remove(K key) {
        if (key != null) {
            synchronized (getLock(key)) {
                cacheMap.remove(key);
            }
        }
    }

    /**
     * 仅当缓存中不存在指定 key 时，才写入缓存值（原子语义）。
     *
     * <p>并发情况下通过 key 级锁保证原子性。</p>
     *
     * @param key 缓存键
     * @param value 要写入的缓存值
     * @param timeout 过期时间
     * @param unit 时间单位
     * @return
     * <ul>
     * <li>true：写入成功（key 原本不存在）</li>
     * <li>false：key 已存在，未写入</li>
     * </ul>
     * @throws IllegalArgumentException if value = null
     */
    @Override
    public Boolean setIfAbsent(K key, V value, long timeout, TimeUnit unit) {
        if (value == null) {
            throw new IllegalArgumentException("cache value must not be null");
        }

        // 快速路径，避免加锁
        if (cacheMap.get(key) != null) {
            return false;
        }

        // key 级别锁，避免并发写入
        synchronized (getLock(key)) {
            if (cacheMap.get(key) != null) {
                return false;
            }

            put(key, value, timeout, unit);

            return true;
        }
    }

    /**
     * 获取缓存中的值；当缓存不存在或已过期时，通过加载器加载数据并写入缓存。
     *
     * @param key     缓存键
     * @param loader  数据加载器，用于在缓存未命中时获取数据
     * @param timeout 缓存过期时间
     * @param unit    过期时间单位
     * @return 缓存中的值或加载得到的值；若加载结果为空则返回 {@code null}
     */
    @Override
    public V getOrLoad(K key, Supplier<V> loader, long timeout, TimeUnit unit) {
        // 1, 先读缓存
        V value = cacheMap.get(key);
        if (value != null) {
            return value;
        }

        // 2, 本地 key 级别锁（防止同一 key 被并发击穿）
        synchronized (getLock(key)) {
            // 3, 双重检查
            value = cacheMap.get(key);
            if (value != null) {
                return value;
            }

            // 4, 加载数据
            value = loader.get();

            // 5, 写入缓存（遵循 put 的 TTL 语义）
            if (value != null) {
                put(key, value, timeout, unit);
            }

            return value;
        }
    }

    /**
     * 获取TTL
     *
     * @param key 键
     * @return TTL
     * | 返回值 | 含义      |
     * | --- | ------- |
     * | >0  | 剩余时间    |
     * | -1  | 永不过期    |
     * | -2  | key 不存在 |
     */
    @Override
    public Long getTtl(K key) {
        return cacheMap.getExpire(key);
    }

    /**
     * 键不存在或新值更大时，原子写入十进制字符串并设置有效期。
     * 新值相同或更小时，保留原值和剩余有效期。同一键应统一使用本方法更新。
     * 同一缓存键的读取、比较和写入共用一把锁。
     *
     * @param key     缓存键
     * @param value   待比较的有符号长整数
     * @param timeout 写入成功后的有效期，换算后至少为 1 毫秒
     * @param unit    有效期的时间单位
     * @return 本次比较后实际保留的数值
     */
    @Override
    @SuppressWarnings("unchecked")
    public long putIfGreater(K key, long value, long timeout, TimeUnit unit) {
        long ttlMillis = Cache.toPositiveMillis(timeout, unit);
        synchronized (getLock(key)) {
            V previous = get(key);
            if (previous != null) {
                long current = Long.parseLong(previous.toString());
                if (current >= value) {
                    return current;
                }
            }
            put(key, (V) Long.toString(value), ttlMillis, TimeUnit.MILLISECONDS);
            return value;
        }
    }

    private Object getLock(K key) {
        return locks[key.hashCode() & (locks.length - 1)];
    }

    /**
     * 遍历当前进程中的缓存键，仅对通过筛选的键查询剩余有效期。
     *
     * @param filter 缓存键筛选条件
     * @return 包含引擎名称、扫描数量、截断标记和匹配键剩余有效期的样本
     */
    @Override
    public CacheSample sample(java.util.function.Predicate<String> filter) {
        CacheSample sample = new CacheSample("Memory");
        java.util.Iterator<K> keys = cacheMap.keyIterator();
        while (keys.hasNext() && sample.hasCapacity()) {
            K key = keys.next();
            String name = String.valueOf(key);
            if (sample.accept(name, filter)) {
                sample.getEntries().put(name, getTtl(key));
            }
        }
        return sample;
    }

    /**
     * 先检查键是否存在，再执行删除。检查和删除分两步完成。
     *
     * @param key 缓存键
     * @return 检查时键不存在返回 false，否则执行删除并返回 true
     */
    @Override
    public boolean evict(K key) {
        return getAndRemove(key) != null;
    }

    /**
     * 原子取出并删除，未命中返回 null。
     *
     * @param key 缓存键
     * @return 缓存值
     */
    @Override
    public V getAndRemove(K key) {
        synchronized (getLock(key)) {
            V value = get(key);
            cacheMap.remove(key);
            return value;
        }
    }

    /**
     * 仅当当前值与给定的非空值一致时删除。
     *
     * @param key 缓存键
     * @param expected 期望值
     * @return 是否删除成功
     */
    @Override
    public boolean removeIfEquals(K key, V expected) {
        synchronized (getLock(key)) {
            if (!Objects.requireNonNull(expected).equals(get(key))) {
                return false;
            }
            cacheMap.remove(key);
            return true;
        }
    }

    /**
     * 仅当旧值匹配且尚未过期时原子替换，保留原到期时间。
     *
     * @param key 缓存键
     * @param expected 读取的旧值
     * @param replacement 新值
     * @return 是否替换成功，永久键或已失效的键返回 false
     */
    @Override
    public boolean replaceIfEquals(K key, V expected, V replacement) {
        synchronized (getLock(key)) {
            return cacheMap.replaceIfEquals(key, expected, replacement);
        }
    }
}
