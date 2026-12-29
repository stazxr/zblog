package com.github.stazxr.zblog.util.collection;

import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.UuidUtils;
import com.github.stazxr.zblog.util.thread.ThreadUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 一个带有过期时间功能的映射类。
 *
 * @param <K> 键的类型
 * @param <V> 值的类型
 *
 * @author SunTao
 * @since 2024-08-21
 */
public class TimeMap<K, V> {
    private final ConcurrentHashMap<K, Entry<V>> dataMap;

    /** 值与到期时间一起替换，清理旧记录时不会删除同键的新值。 */
    private static final class Entry<V> {
        final V value;
        final Instant deadline;

        Entry(V value, long millis) {
            this.value = value;
            this.deadline = millis < 0 ? null : Instant.now().plusMillis(millis);
        }

        Entry(V value, Instant deadline) {
            this.value = value;
            this.deadline = deadline;
        }

        boolean expired(Instant now) {
            return deadline != null && !now.isBefore(deadline);
        }
    }

    /**
     * 创建一个新的 TimeMap 实例，使用默认的线程池名称。
     */
    public TimeMap() {
        this("TimeMapExpiredCheckThread-" + UuidUtils.gen8BitUuidStr());
    }

    /**
     * 创建一个新的 TimeMap 实例，并指定线程的名称。
     *
     * @param name 线程的名称
     */
    public TimeMap(String name) {
        dataMap = new ConcurrentHashMap<>();
        startExpiredCheckThread(name);
    }

    /**
     * 将键值对存储到映射中（不会过期）。
     *
     * @param key        键
     * @param value      值
     */
    public V put(K key, V value) {
        return put(key, value, -1);
    }

    /**
     * 将键值对存储到映射中，并指定过期时间。
     *
     * @param key        键
     * @param value      值
     * @param expireTime 过期时间（毫秒）
     */
    public V put(K key, V value, long expireTime) {
        if (key == null) {
            return null;
        }
        if (value == null) {
            remove(key);
        } else {
            dataMap.put(key, new Entry<>(value, expireTime));
        }
        return value;
    }

    /**
     * 仅当旧值匹配且尚未过期时原子替换，保留原到期时间。
     *
     * @param key 缓存键
     * @param expected 读取的旧值
     * @param replacement 新值
     * @return 是否替换成功，永久键或已失效的键返回 false
     */
    public boolean replaceIfEquals(K key, V expected, V replacement) {
        Objects.requireNonNull(expected);
        Objects.requireNonNull(replacement);

        Entry<V> entry = dataMap.get(key);
        return entry != null && entry.deadline != null && expected.equals(entry.value)
                && !entry.expired(Instant.now())
                && dataMap.replace(key, entry, new Entry<>(replacement, entry.deadline));
    }

    /**
     * 获取指定键的值。如果该键已经过期，则返回 null。
     *
     * @param key 键
     * @return 值，如果键过期则返回 null
     */
    public V get(K key) {
        Entry<V> entry = key == null ? null : dataMap.get(key);
        if (entry != null && entry.expired(Instant.now())) {
            dataMap.remove(key, entry);
            return null;
        }
        return entry == null ? null : entry.value;
    }

    /**
     * 模糊查询缓存池
     *
     * @param pattern 扫描关键字
     * @return 缓存池
     */
    public Map<K, V> scanKey(String pattern) {
        Map<K, V> result = new HashMap<>();
        if (StringUtils.isNotBlank(pattern)) {
            String regex = pattern.replace("*", ".*");
            Pattern p = Pattern.compile(regex);
            dataMap.forEach((k, v) -> {
                if (p.matcher(k.toString()).matches()) {
                    V value = get(k);
                    if (value != null) {
                        result.put(k, value);
                    }
                }
            });
        }
        return result;
    }

    /**
     * 判断是否包含键。
     *
     * @param key 键
     * @return boolean，如果键存在则返回 true
     */
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    /**
     * 获取过期时间 TTL
     *
     * @param key 键
     * @return TTL
     */
    public Long getExpire(K key) {
        Entry<V> entry = dataMap.get(key);
        Instant now = Instant.now();
        if (entry == null || entry.expired(now)) {
            return -2L;
        }
        return entry.deadline == null ? -1L : Math.max(1L, Duration.between(now, entry.deadline).toMillis());
    }

    /**
     * 从映射中移除指定的键。
     *
     * @param key 键
     */
    public void remove(K key) {
        if (key != null) {
            dataMap.remove(key);
        }
    }

    /**
     * 清空缓存。
     */
    public void clear() {
        dataMap.clear();
    }

    /**
     * 启动一个定期检查过期项的任务。
     */
    private void startExpiredCheckThread(String name) {
        ThreadUtils.runThread(name, this::checkExpiredDateMap);
    }

    /**
     * 检查并删除过期的键值对。
     */
    @SuppressWarnings("all")
    private void checkExpiredDateMap() {
        while (true) {
            ThreadUtils.sleepMinute(5);
            Instant now = Instant.now();
            dataMap.forEach((key, entry) -> {
                if (entry.expired(now)) {
                    dataMap.remove(key, entry);
                }
            });
        }
    }

    /**
     * 查询遍历键。
     */
    public Iterator<K> keyIterator() {
        return dataMap.keySet().iterator();
    }
}
