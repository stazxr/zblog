package com.github.stazxr.zblog.foundation.cache.redis;

import com.github.stazxr.zblog.foundation.cache.BaseCache;
import com.github.stazxr.zblog.foundation.cache.Cache;
import com.github.stazxr.zblog.foundation.cache.CacheSample;
import com.github.stazxr.zblog.foundation.exception.SystemException;
import com.github.stazxr.zblog.util.StringUtils;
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

    /** Lua 脚本：仅当值匹配时才删除锁 */
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT;

    static {
        UNLOCK_SCRIPT = new DefaultRedisScript<>();
        UNLOCK_SCRIPT.setScriptText(
                "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                        " return redis.call('del', KEYS[1]) " +
                        "else return 0 end"
        );
        UNLOCK_SCRIPT.setResultType(Long.class);
    }

    private final RedisTemplate<String, Object> redisTemplate;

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
                    byte[] keyBytes = cursor.next();
                    K key = (K) redisTemplate.getStringSerializer().deserialize(keyBytes);
                    V value = (V) redisTemplate.opsForValue().get(key);
                    result.put(key, value);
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
        Object storeValue = value == null ? NULL_VALUE : value;
        if (timeout > 0) {
            redisTemplate.opsForValue().set(redisKey, storeValue, timeout, unit);
        } else {
            redisTemplate.opsForValue().set(redisKey, storeValue);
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
            return redisTemplate.opsForValue().setIfAbsent(redisKey, value, timeout, unit);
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

        // 1, 先读缓存
        V value = (V) redisTemplate.opsForValue().get(redisKey);
        if (value != null) {
            return NULL_VALUE.equals(value) ? null : value;
        }

        // 2, 尝试获取分布式锁（防缓存击穿）
        String lockKey = LOCK_PREFIX + redisKey;
        String lockValue = UUID.randomUUID().toString();
        boolean locked = Boolean.TRUE.equals(
            redisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, LOCK_TTL)
        );

        try {
            if (locked) {
                // 3, 双重检查
                value = (V) redisTemplate.opsForValue().get(redisKey);
                if (value != null) {
                    return NULL_VALUE.equals(value) ? null : value;
                }

                // 4, 加载数据
                V newValue = loader.get();
                put(key, newValue, timeout, unit);
                return newValue;
            } else {
                // 5, 未拿到锁，短暂等待后重试一次
                sleep50();
                value = (V) redisTemplate.opsForValue().get(redisKey);
                return NULL_VALUE.equals(value) ? null : value;
            }
        } finally {
            if (locked) {
                redisTemplate.execute(UNLOCK_SCRIPT, Collections.singletonList(lockKey), lockValue);
            }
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
     * 单键 Lua 脚本保证多实例并发更新时比较与写入不可分割。
     * 按符号、长度和字典序比较，负数反向排序，避免 Lua 浮点数丢失 long 精度。
     * 缓存保存 JSON 字符串以兼容 Jackson，脚本返回原始十进制字符串。
     */
    private static final DefaultRedisScript<String> PUT_IF_GREATER = new DefaultRedisScript<>(
            "local raw = redis.call('GET', KEYS[1]); "
            + "local value = ARGV[1]; "
            + "if raw then "
            + "  local old = cjson.decode(raw); "
            + "  local neg = string.sub(old, 1, 1) == '-'; "
            + "  if neg ~= (string.sub(value, 1, 1) == '-') then "
            + "    if not neg then return old end; "
            + "  elseif #old ~= #value then "
            + "    if (#old > #value) ~= neg then return old end; "
            + "  elseif old == value or (old > value) ~= neg then return old end; "
            + "end; "
            + "redis.call('PSETEX', KEYS[1], ARGV[2], cjson.encode(value)); return value;", String.class);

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

    private void sleep50() {
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
