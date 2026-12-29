package com.github.stazxr.zblog.foundation.cache;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 缓存接口
 *
 * @param <K> 键类型
 * @param <V> 值类型
 *
 * @author SunTao
 * @since 2024-08-21
 */
public interface Cache<K, V> {
	/**
	 * 获取缓存值
	 *
	 * @param key 缓存键
	 * @return 缓存值，不存在返回 null
	 */
	V get(K key);

	/**
	 * 模糊查询缓存池数据
	 *
	 * @param pattern 查询参数
	 * @return 缓存池
	 */
	Map<K, V> scan(String pattern);

	/**
	 * 放入缓存
	 *
	 * @param key 缓存键
	 * @param value 缓存值
	 * @param timeout 过期时间
	 * @param unit 时间单位
	 */
	void put(K key, V value, long timeout, TimeUnit unit);

	/**
	 * 删除缓存
	 *
	 * @param key 缓存键
	 */
	void remove(K key);

	/**
	 * 仅当缓存中不存在指定 key 时，才写入缓存值（原子语义）。
	 *
	 * <p><b>语义说明：</b></p>
	 * <ul>
	 * <li>当 key 不存在或已过期时，写入缓存并返回 true</li>
	 * <li>当 key 已存在时，不进行覆盖并返回 false</li>
	 * </ul>
	 *
	 * <p><b>并发语义：</b></p>
	 * <ul>
	 * <li>该操作必须保证原子性，避免并发情况下重复写入</li>
	 * <li>分布式缓存通常通过 Redis SET NX 等原子指令实现</li>
	 * <li>本地缓存通常通过 key 级锁或 CAS 机制实现</li>
	 * </ul>
	 *
	 * <p><b>典型使用场景：</b></p>
	 * <ul>
	 * <li>接口幂等控制</li>
	 * <li>分布式锁实现</li>
	 * <li>防止缓存击穿</li>
	 * <li>任务或消息去重处理</li>
	 * </ul>
	 *
	 * <p><b>过期策略：</b></p>
	 * <ul>
	 * <li>timeout &gt; 0 时设置过期时间</li>
	 * <li>timeout &lt;= 0 时表示不过期（具体行为由实现决定）</li>
	 * </ul>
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
	 */
	Boolean setIfAbsent(K key, V value, long timeout, TimeUnit unit);

	/**
	 * 获取缓存中的值；当缓存不存在或已过期时，通过加载器加载数据并写入缓存。
	 *
	 * <p><b>语义说明：</b></p>
	 * <ul>
	 *   <li>优先从缓存中读取数据</li>
	 *   <li>若缓存未命中，则调用 {@code loader} 加载数据</li>
	 *   <li>加载成功后，将结果写入缓存，并设置指定的过期时间</li>
	 * </ul>
	 *
	 * <p><b>并发语义：</b></p>
	 * <ul>
	 *   <li>在高并发场景下，缓存实现应尽量避免多个线程同时触发 {@code loader}</li>
	 *   <li>推荐通过本地锁、分布式锁或原子操作等方式防止缓存击穿</li>
	 * </ul>
	 *
	 * <p><b>空值处理：</b></p>
	 * <ul>
	 *   <li>当 {@code loader} 返回 {@code null} 时，具体行为由实现决定：</li>
	 *   <li>可选择不写入缓存，或进行空值缓存（以防缓存穿透）</li>
	 * </ul>
	 *
	 * <p><b>异常处理：</b></p>
	 * <ul>
	 *   <li>{@code loader} 抛出的异常应直接向上抛出</li>
	 *   <li>异常情况下不应写入缓存</li>
	 * </ul>
	 *
	 * <p><b>典型使用场景：</b></p>
	 * <pre>{@code
	 * User user = cache.getOrLoad(
	 *     userId,
	 *     () -> userService.findById(userId),
	 *     10,
	 *     TimeUnit.MINUTES
	 * );
	 * }</pre>
	 *
	 * @param key 缓存键
	 * @param loader 数据加载器，用于在缓存未命中时获取数据
	 * @param timeout 缓存过期时间
	 * @param unit 过期时间单位
	 * @return 缓存中的值或加载得到的值；若加载结果为空则返回 {@code null}
	 */
	V getOrLoad(K key, Supplier<V> loader, long timeout, TimeUnit unit);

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
	Long getTtl(K key);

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
    long putIfGreater(K key, long value, long timeout, TimeUnit unit);

    /**
     * 将有效期换算为毫秒，避免不足一毫秒的值被当作永久有效。
     *
     * @param timeout 缓存有效期
     * @param unit    有效期的时间单位
     * @return 换算后的有效期（毫秒）
     * @throws IllegalArgumentException 时间单位为空或换算结果小于 1 毫秒
     */
    static long toPositiveMillis(long timeout, TimeUnit unit) {
        if (unit == null || unit.toMillis(timeout) <= 0) {
            throw new IllegalArgumentException("缓存有效期至少为 1 毫秒，请指定时间单位");
        }
        return unit.toMillis(timeout);
    }

    /**
     * 按条件采集缓存键及剩余有效期，不读取缓存值。扫描和收集上限见 {@link CacheSample#hasCapacity()}。
     *
     * @param filter 缓存键筛选条件
     * @return 包含引擎名称、扫描数量、截断标记和匹配键剩余有效期的样本
     */
    CacheSample sample(java.util.function.Predicate<String> filter);

    /**
     * 删除指定缓存并返回操作结果，适用于需要反馈删除状态的管理操作。
     *
     * @param key 缓存键
     * @return 删除成功返回 true，键不存在时返回 false
     */
    boolean evict(K key);

    /**
     * 获取缓存引擎运行指标，默认实现不提供统计数据。
     *
     * @return 可用的运行指标，未提供指标时返回空映射
     */
    default Map<String, Object> metrics() {
        return java.util.Collections.emptyMap();
    }

    /**
     * 原子取出并删除，未命中返回 null。
     *
     * @param key 缓存键
     * @return 缓存值
     */
    V getAndRemove(K key);

    /**
     * 仅当当前值与给定的非空值一致时删除。
     *
     * @param key 缓存键
     * @param expected 期望值
     * @return 是否删除成功
     */
    boolean removeIfEquals(K key, V expected);

    /**
     * 仅当旧值匹配且尚未过期时原子替换，保留原到期时间。
     *
     * @param key 缓存键
     * @param expected 读取的旧值
     * @param replacement 新值
     * @return 是否替换成功，永久键或已失效的键返回 false
     */
    boolean replaceIfEquals(K key, V expected, V replacement);
}
