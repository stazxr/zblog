package com.github.stazxr.zblog.foundation.cache;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

/**
 * 单次管理查询的元数据样本，不持有缓存值
 *
 * @author SunTao
 * @since 2026-02-10
 */
public class CacheSample {
    /**
     * 缓存引擎名称，用于管理端展示。
     */
    private final String engine;

    /**
     * 按采集顺序保存缓存键和剩余有效期，不保存缓存值。
     */
    private final Map<String, Long> entries = new LinkedHashMap<>();

    /**
     * 已检查的键数，包含未通过筛选的键。
     */
    private int scanned;

    /**
     * 最近一次容量检查是否达到扫描或收集上限。
     */
    private boolean truncated;

    /**
     * 创建一次查询专用的空样本。
     *
     * @param engine 缓存引擎名称，例如 Memory 或 Redis
     */
    public CacheSample(String engine) {
        this.engine = engine;
    }

    /**
     * 在检查下一个键之前判断是否还能继续采集，同时更新截断标记。
     *
     * @return 已检查的键少于 5000 个且已收集的不同键少于 1000 个时返回 true
     */
    public boolean hasCapacity() {
        truncated = scanned >= 5000 || entries.size() >= 1000;
        return !truncated;
    }

    /**
     * 累计检查次数并筛选键。调用方负责将通过筛选的键及其剩余有效期写入 {@link #getEntries()}。
     *
     * @param key    待检查的缓存键
     * @param filter 业务筛选条件，仅对非 null 且长度不超过 256 的键执行
     * @return 键有效且满足筛选条件时返回 true
     */
    public boolean accept(String key, Predicate<String> filter) {
        scanned++;
        return key != null && key.length() <= 256 && filter.test(key);
    }

    /**
     * 获取可写的样本记录，供缓存实现填充或更新剩余有效期。
     *
     * @return 键与剩余毫秒数的映射，-1 表示永久有效，-2 表示查询时键已不存在
     */
    public Map<String, Long> getEntries() { return entries; }

    /**
     * 获取本次查询使用的缓存引擎。
     *
     * @return 缓存引擎名称
     */
    public String getEngine() { return engine; }

    /**
     * 获取本次查询检查过的键数。
     *
     * @return 调用 {@link #accept} 的次数，包含未匹配和重复的键
     */
    public int getScanned() { return scanned; }

    /**
     * 判断采集是否因容量限制而停止。
     *
     * @return 最近一次容量检查达到上限时返回 true，剩余键中不一定还有匹配项
     */
    public boolean isTruncated() { return truncated; }
}
