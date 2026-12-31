package com.github.stazxr.zblog.monitor.service;

import com.github.stazxr.zblog.monitor.domain.dto.query.CacheQueryDto;

import java.util.Map;

/**
 * 缓存管理服务层
 *
 * @author SunTao
 * @since 2026-12-24
 */
public interface CacheService {
    /**
     * 查询缓存元数据，先统计匹配样本，再排序分页。列表不读取缓存内容。
     *
     * @param queryDto 缓存查询参数
     * @return 分页记录、分类统计和扫描范围
     */
    Map<String, Object> scan(CacheQueryDto queryDto);

    /**
     * 校验分类后返回缓存值的运行时类型和脱敏内容。
     *
     * @param key 完整缓存键
     * @return 可展示的字段或缓存状态提示
     */
    Map<String, Object> detail(String key);

    /**
     * 删除前重新校验分类，避免绕过页面直接删除受保护的会话缓存。
     *
     * @param key 完整缓存键
     * @return 是否成功移除缓存
     */
    boolean delete(String key);
}
