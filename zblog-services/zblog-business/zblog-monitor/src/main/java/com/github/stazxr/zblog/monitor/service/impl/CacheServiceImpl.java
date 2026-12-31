package com.github.stazxr.zblog.monitor.service.impl;

import com.github.stazxr.zblog.monitor.domain.dto.query.CacheQueryDto;
import com.github.stazxr.zblog.monitor.domain.enums.CacheCategory;
import com.github.stazxr.zblog.monitor.service.CacheService;
import com.github.stazxr.zblog.monitor.util.CacheValueFormatter;
import com.github.stazxr.zblog.foundation.cache.CacheSample;
import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 缓存管理服务实现
 *
 * @author SunTao
 * @since 2026-12-24
 */
@Service
public class CacheServiceImpl implements CacheService {
    /**
     * 查询缓存元数据，先统计匹配样本，再排序分页。列表不读取缓存内容。
     *
     * @param queryDto 缓存查询参数
     * @return 分页记录、分类统计和扫描范围
     */
    @Override
    public Map<String, Object> scan(CacheQueryDto queryDto) {
        String prefix = queryDto.getPrefix();
        String key = queryDto.getKey();
        String match = queryDto.getMatch();
        String order = queryDto.getOrder();
        int page = queryDto.getPage() == null ? 1 : queryDto.getPage();
        int pageSize = queryDto.getPageSize() == null ? 10 : queryDto.getPageSize();
        boolean overview = Boolean.TRUE.equals(queryDto.getOverview());
        queryDto.setPage(page);
        queryDto.setPageSize(pageSize);
        queryDto.checkPage(50);
        if (key.length() > 256
                || (!prefix.isEmpty() && !CacheCategory.getLabels().containsKey(prefix))) {
            throw new IllegalArgumentException("缓存查询条件无效");
        }

        // 精确查询直接读取 TTL，不受抽样上限影响。
        CacheSample sample;
        if ("exact".equals(match) && !key.isEmpty()) {
            sample = GlobalCache.sampleKey(key, matchesCategory(key, prefix));
        } else {
            sample = GlobalCache.sample(name -> matchesCategory(name, prefix)
                    && ("prefix".equals(match) ? name.startsWith(key) : name.contains(key)));
        }
        List<Map.Entry<String, Long>> entries = new ArrayList<>(sample.getEntries().entrySet());
        entries.removeIf(entry -> entry.getValue() == -2L);
        Comparator<Map.Entry<String, Long>> comparator = Map.Entry.comparingByKey();
        if ("ascending".equals(order) || "descending".equals(order)) {
            Comparator<Map.Entry<String, Long>> ttl = Comparator.comparingLong(e -> e.getValue() == -1 ? Long.MAX_VALUE : e.getValue());
            comparator = ("ascending".equals(order) ? ttl : ttl.reversed()).thenComparing(comparator);
        }
        entries.sort(comparator);
        Map<String, Integer> counts = new LinkedHashMap<>();
        int[] distribution = new int[5];
        int permanent = 0;
        int expiring = 0;
        for (Map.Entry<String, Long> entry : entries) {
            counts.merge(CacheCategory.fromKey(entry.getKey()).getPrefix(), 1, Integer::sum);
            long ttl = entry.getValue();
            distribution[ttl < 0 ? 4 : ttl <= 60000 ? 0 : ttl <= 3600000 ? 1 : ttl <= 86400000 ? 2 : 3]++;
            if (entry.getValue() == -1) {
                permanent++;
            } else if (entry.getValue() <= 60000) {
                expiring++;
            }
        }
        List<Map<String, Object>> records = new ArrayList<>();
        int start = (int) Math.min(entries.size(), (page - 1L) * pageSize);
        for (Map.Entry<String, Long> entry : entries.subList(start, Math.min(entries.size(), start + pageSize))) {
            CacheCategory category = CacheCategory.fromKey(entry.getKey());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("key", entry.getKey());
            row.put("type", category.getLabel());
            row.put("ttl", entry.getValue());
            row.put("readable", category.isReadable());
            row.put("removable", category.isRemovable());
            row.put("reason", category.getReason());
            records.add(row);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        if (overview) {
            result.putAll(GlobalCache.metrics());
            result.put("distribution", distribution);
        }
        result.put("records", records);
        result.put("total", entries.size());
        result.put("engine", sample.getEngine());
        result.put("scanned", sample.getScanned());
        result.put("truncated", sample.isTruncated());
        result.put("categories", CacheCategory.getLabels());
        result.put("counts", counts);
        result.put("permanent", permanent);
        result.put("expiring", expiring);
        return result;
    }

    /**
     * 按分类标识筛选，其他缓存使用独立标识，避免与全部分类混淆。
     *
     * @param key    完整缓存键
     * @param prefix 分类标识，空字符串表示全部
     * @return 是否符合分类筛选条件
     */
    private boolean matchesCategory(String key, String prefix) {
        return prefix.isEmpty() || CacheCategory.fromKey(key).getPrefix().equals(prefix);
    }

    /**
     * 校验分类后返回缓存值的运行时类型和脱敏内容。
     *
     * @param key 完整缓存键
     * @return 可展示的字段或缓存状态提示
     */
    @Override
    public Map<String, Object> detail(String key) {
        CacheCategory category = CacheCategory.fromKey(key);
        if (!category.isReadable()) {
            throw new IllegalArgumentException("该缓存仅允许查看元数据");
        }
        return CacheValueFormatter.format(GlobalCache.get(key));
    }

    /**
     * 删除前重新校验分类，避免绕过页面直接删除受保护的会话缓存。
     *
     * @param key 完整缓存键
     * @return 是否成功移除缓存
     */
    @Override
    public boolean delete(String key) {
        CacheCategory category = CacheCategory.fromKey(key);
        if (!category.isRemovable()) {
            throw new IllegalArgumentException("禁止直接删除该缓存");
        }
        return GlobalCache.evict(key);
    }
}
