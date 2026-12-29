package com.github.stazxr.zblog.foundation.cache.redis;

import com.github.stazxr.zblog.foundation.cache.BaseCache;
import com.github.stazxr.zblog.foundation.cache.Cache;
import com.github.stazxr.zblog.foundation.cache.CacheSample;
import com.github.stazxr.zblog.foundation.exception.SystemException;
import com.github.stazxr.zblog.util.StringUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.connection.RedisServerCommands;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 基于 Redis 的缓存实现，使用 {@link RedisTemplate} 进行缓存存储和管理。
 *
 * @param <K> 键类型
 * @param <V> 值类型
 *
 * @author SunTao
 * @since 2024-08-22
 */
public class RedisCache<K, V> extends BaseCache<K, V> {
    /** 防击穿锁前缀 */
    private static final String LOCK_PREFIX = "redisCacheLock:";

    /** 空值占位符（防穿透） */
    private static final String NULL_VALUE = "__NULL__";

    /** 默认锁超时时间（秒） */
    private static final Duration LOCK_TTL = Duration.ofSeconds(10);

    /** 原子读取并删除缓存。 */
    private static final DefaultRedisScript<Object> CONSUME_SCRIPT =
            loadScript("lua/cache_consume.lua", Object.class);

    /** 匹配缓存值后删除，也用于释放当前持有者的锁。 */
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT =
            loadScript("lua/cache_remove_if_equals.lua", Long.class);

    /** 原子比较并写入较大的长整数。 */
    private static final DefaultRedisScript<String> PUT_IF_GREATER =
            loadScript("lua/cache_put_if_greater.lua", String.class);

    /** 仅当旧值匹配且尚未过期时原子替换，保留原到期时间。 */
    private static final DefaultRedisScript<Long> REPLACE_SCRIPT =
            loadScript("lua/cache_replace_if_equals.lua", Long.class);

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 从类路径加载 Redis 脚本，供同类缓存操作复用。
     *
     * @param path 脚本在类路径下的资源路径
     * @param resultType 脚本返回值类型
     * @param <T> 脚本返回值的 Java 类型
     * @return 指定资源和返回值类型的 Redis 脚本
     */
    private static <T> DefaultRedisScript<T> loadScript(String path, Class<T> resultType) {
        DefaultRedisScript<T> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource(path));
        script.setResultType(resultType);
        return script;
    }

    public RedisCache(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取缓存值
     *
     * @param key 键
     * @return 当缓存中存储的是空值占位符时，返回 null
     */
    @Override
    @SuppressWarnings("unchecked")
    public V get(K key) {
        Object value = redisTemplate.opsForValue().get(buildKey(key));
        return NULL_VALUE.equals(value) ? null : (V) value;
    }

    /**
     * 模糊查询缓存池数据
     *
     * @param pattern 查询参数，如 rl:*
     * @return 缓存池数据
     */
    @Override
    @SuppressWarnings("all")
    public Map<K, V> scan(String pattern) {
        Map<K, V> result = new HashMap<>();
        if (StringUtils.isBlank(pattern)) {
            return result;
        }

        ScanOptions options = ScanOptions.scanOptions().match(pattern).count(1000).build();
        redisTemplate.execute((RedisCallback<Void>) connection -> {
            try (Cursor<byte[]> cursor = connection.scan(options)) {
                while (cursor.hasNext()) {
                    List<byte[]> keys = new ArrayList<>(200);
                    while (keys.size() < 200 && cursor.hasNext()) {
                        keys.add(cursor.next());
                    }
                    List<byte[]> values = connection.mGet(keys.toArray(new byte[0][]));
                    for (int i = 0; i < keys.size(); i++) {
                        if (values.get(i) != null) {
                            Object value = redisTemplate.getValueSerializer().deserialize(values.get(i));
                            if (value != null && !NULL_VALUE.equals(value)) {
                                K key = (K) redisTemplate.getStringSerializer().deserialize(keys.get(i));
                                result.put(key, (V) value);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                throw new SystemException("Redis scan error", e);
            }
            return null;
        });

        return result;
    }

    /**
     * 写入缓存
     *
     * @param key     缓存键
     * @param value   缓存值
     * @param timeout 过期时间
     * @param unit    时间单位
     */
    @Override
    public void put(K key, V value, long timeout, TimeUnit unit) {
        String redisKey = buildKey(key);
        if (value == null) {
            remove(key);
            return;
        }
        if (timeout > 0) {
            redisTemplate.opsForValue().set(redisKey, value, Cache.toPositiveMillis(timeout, unit), TimeUnit.MILLISECONDS);
        } else {
            redisTemplate.opsForValue().set(redisKey, value);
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
            redisTemplate.delete(buildKey(key));
        }
    }

    /**
     * 仅当 key 不存在时写入缓存（原子语义）。
     *
     * @param key 缓存键
     * @param value 要写入的缓存值
     * @param timeout 过期时间
     * @param unit 时间单位
     * @return
     * <ul>
     * <li>true：写入成功</li>
     * <li>false：key 已存在，写入失败</li>
     * </ul>
     * @throws IllegalArgumentException if value = null
     */
    @Override
    public Boolean setIfAbsent(K key, V value, long timeout, TimeUnit unit) {
        if (value == null) {
            throw new IllegalArgumentException("cache value must not be null");
        }

        String redisKey = buildKey(key);
        if (timeout > 0) {
            return redisTemplate.opsForValue().setIfAbsent(redisKey, value, Cache.toPositiveMillis(timeout, unit), TimeUnit.MILLISECONDS);
        } else {
            return redisTemplate.opsForValue().setIfAbsent(redisKey, value);
        }
    }

    /**
     * 获取缓存；若不存在则加载数据并写入缓存。
     *
     * <p>流程：</p>
     * <ol>
     *     <li>先读缓存</li>
     *     <li>未命中尝试获取分布式锁</li>
     *     <li>双重检查缓存</li>
     *     <li>调用 loader 加载数据</li>
     *     <li>写入缓存</li>
     * </ol>
     *
     * @param key     缓存键
     * @param loader  数据加载器，用于在缓存未命中时获取数据
     * @param timeout 缓存过期时间
     * @param unit    过期时间单位
     * @return 缓存中的值或加载得到的值；若加载结果为空则返回 {@code null}
     */
    @Override
    @SuppressWarnings("unchecked")
    public V getOrLoad(K key, Supplier<V> loader, long timeout, TimeUnit unit) {
        String redisKey = buildKey(key);

        String lockKey = LOCK_PREFIX + redisKey;
        String owner = UUID.randomUUID().toString();
        long start = System.nanoTime();
        while (true) {
            Object value = redisTemplate.opsForValue().get(redisKey);
            if (value != null) {
                return NULL_VALUE.equals(value) ? null : (V) value;
            }
            if (Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(lockKey, owner, LOCK_TTL))) {
                try {
                    value = redisTemplate.opsForValue().get(redisKey);
                    if (value != null) {
                        return NULL_VALUE.equals(value) ? null : (V) value;
                    }
                    V loaded = loader.get();
                    // 慢加载期间可能已有其他请求写入，不能覆盖新值。
                    V stored = loaded == null ? (V) NULL_VALUE : loaded;
                    return Boolean.TRUE.equals(setIfAbsent(key, stored, timeout, unit)) ? loaded : get(key);
                } finally {
                    redisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(lockKey), owner);
                }
            }
            if (System.nanoTime() - start >= LOCK_TTL.toNanos()) {
                throw new SystemException("等待缓存加载超时");
            }
            sleep50();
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
        return redisTemplate.getExpire(buildKey(key), TimeUnit.MILLISECONDS);
    }

    /**
     * 构建 Redis Key
     */
    protected String buildKey(K key) {
        return String.valueOf(key);
    }

    /**
     * 通过 Lua 脚本原子比较并写入较大值。按十进制字符串比较，避免大整数转换为浮点数时丢失精度。
     *
     * @param key     缓存键
     * @param value   待比较的有符号长整数
     * @param timeout 写入成功后的有效期，换算后至少为 1 毫秒
     * @param unit    有效期的时间单位
     * @return 比较后实际保留的数值
     * @throws IllegalArgumentException 时间单位为空或有效期不足 1 毫秒
     */
    @Override
    public long putIfGreater(K key, long value, long timeout, TimeUnit unit) {
        long ttlMillis = Cache.toPositiveMillis(timeout, unit);
        RedisSerializer<String> serializer = RedisSerializer.string();
        String result = redisTemplate.execute(PUT_IF_GREATER, serializer, serializer,
                Collections.singletonList(buildKey(key)), Long.toString(value), Long.toString(ttlMillis));
        return Long.parseLong(Objects.requireNonNull(result, "缓存数值更新失败"));
    }

    /**
     * 使用 SCAN 筛选键，再按每批最多 200 个键批量查询 PTTL。两次操作之间已过期的键记为 -2。
     *
     * @param filter 缓存键筛选条件
     * @return 包含引擎名称、扫描数量、截断标记和匹配键剩余有效期的样本
     */
    @Override
    public CacheSample sample(java.util.function.Predicate<String> filter) {
        CacheSample sample = new CacheSample("Redis");
        ScanOptions options = ScanOptions.scanOptions().count(256).build();
        redisTemplate.execute((RedisCallback<Void>) connection -> {
            try (Cursor<byte[]> cursor = connection.scan(options)) {
                while (cursor.hasNext() && sample.hasCapacity()) {
                    byte[] raw = cursor.next();
                    String key = redisTemplate.getStringSerializer().deserialize(raw);
                    if (sample.accept(key, filter)) {
                        sample.getEntries().put(key, -2L);
                    }
                }
            }
            return null;
        });
        // 分批读取 PTTL，不对缓存内容执行 GET 或反序列化。
        List<String> keys = new ArrayList<>(sample.getEntries().keySet());
        for (int offset = 0; offset < keys.size(); offset += 200) {
            List<String> batch = keys.subList(offset, Math.min(offset + 200, keys.size()));
            List<Object> values = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                for (String key : batch) {
                    connection.pTtl(Objects.requireNonNull(redisTemplate.getStringSerializer().serialize(key)));
                }
                return null;
            });
            for (int i = 0; i < batch.size(); i++) {
                sample.getEntries().put(batch.get(i), ((Number) values.get(i)).longValue());
            }
        }
        return sample;
    }

    /**
     * 根据 Redis 删除命令的执行结果判断是否移除了指定键。
     *
     * @param key 缓存键
     * @return 删除成功返回 true，键不存在时返回 false
     */
    @Override
    public boolean evict(K key) {
        return redisTemplate.delete(buildKey(key));
    }

    /**
     * 通过 DBSIZE 查询当前数据库的键数，通过 INFO 查询整个实例的已用内存和命中率。命令受限时保留已获取的指标。
     *
     * @return 可用的运行指标，未提供指标时返回空映射
     */
    @Override
    public Map<String, Object> metrics() {
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            Long count = redisTemplate.execute(RedisServerCommands::dbSize);
            result.put("databaseSize", count);
        } catch (org.springframework.dao.DataAccessException ignored) {
            // 受管 Redis 可能限制 DBSIZE，继续尝试读取 INFO。
        }
        try {
            Properties memory = redisTemplate.execute((RedisCallback<Properties>) connection -> connection.info("memory"));
            if (memory != null) {
                result.put("usedMemory", memory.getProperty("used_memory_human"));
            }
            Properties stats = redisTemplate.execute((RedisCallback<Properties>) connection -> connection.info("stats"));
            if (stats != null) {
                double hits = Double.parseDouble(stats.getProperty("keyspace_hits", "0"));
                double misses = Double.parseDouble(stats.getProperty("keyspace_misses", "0"));
                if (hits + misses > 0) {
                    result.put("hitRate", 100 * hits / (hits + misses));
                }
            }
        } catch (org.springframework.dao.DataAccessException | NumberFormatException ignored) {
            // INFO 不可用时保留已读取的指标，不影响管理查询。
        }
        return result;
    }

    /**
     * 原子取出并删除，未命中返回 null。
     *
     * @param key 缓存键
     * @return 缓存值
     */
    @Override
    @SuppressWarnings("unchecked")
    public V getAndRemove(K key) {
        Object value = redisTemplate.execute(CONSUME_SCRIPT, Collections.singletonList(buildKey(key)));
        return NULL_VALUE.equals(value) ? null : (V) value;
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
        Objects.requireNonNull(expected);
        Long result = redisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(buildKey(key)), expected);
        return Long.valueOf(1L).equals(result);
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
        Long result = redisTemplate.execute(
            REPLACE_SCRIPT,
            Collections.singletonList(buildKey(key)),
            Objects.requireNonNull(expected),
            Objects.requireNonNull(replacement)
        );
        return Long.valueOf(1L).equals(result);
    }

    private void sleep50() {
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SystemException("等待缓存加载被中断", e);
        }
    }
}
