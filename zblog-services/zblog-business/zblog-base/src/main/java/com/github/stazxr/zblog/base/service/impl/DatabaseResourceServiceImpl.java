package com.github.stazxr.zblog.base.service.impl;

import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.router.Resource;
import com.github.stazxr.zblog.foundation.router.RouterParser;
import com.github.stazxr.zblog.foundation.security.authz.metadata.ResourceCacheService;
import com.github.stazxr.zblog.base.mapper.ResourceMapper;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 资源缓存服务的数据库实现。
 *
 * @author SunTao
 * @since 2025-07-07
 * @version 5.0
 */
@Service
public class DatabaseResourceServiceImpl implements ResourceCacheService, CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DatabaseResourceServiceImpl.class);

    private final ResourceMapper resourceMapper;

    public DatabaseResourceServiceImpl(ResourceMapper resourceMapper) {
        this.resourceMapper = resourceMapper;
    }

    /**
     * 根据请求的 URI 和请求方法查找匹配的资源信息。
     *
     * @param requestUri    请求路径
     * @param requestMethod 请求方法
     * @return 匹配到的 {@link Resource} 资源对象；若未找到匹配资源则返回 {@code null}
     */
    @Override
    public Resource findResource(String requestUri, String requestMethod) {
        BaseConst.GlobalCacheKey resourceKey = BaseConst.GlobalCacheKey.resource;
        String cacheKey = String.format(resourceKey.getKey(), requestUri, requestMethod);
        return GlobalCache.getOrLoad(
                cacheKey,
                () -> resourceMapper.selectByUriAndMethod(requestUri, requestMethod),
                GlobalCache.jitter(resourceKey.duration() * 1000L),
                TimeUnit.MILLISECONDS
        );
    }

    /**
     * 清除资源缓存
     *
     * @param requestUri 请求路径
     * @param requestMethod 请求方法
     */
    @Override
    public void clearCache(String requestUri, String requestMethod) {
        BaseConst.GlobalCacheKey resourceKey = BaseConst.GlobalCacheKey.resource;
        String cacheKey = String.format(resourceKey.getKey(), requestUri, requestMethod);
        GlobalCache.remove(cacheKey);
    }

    /**
     * 清除全部缓存
     */
    @Override
    public void clearCache() {
        log.warn("不支持清理资源缓存池...");
    }

    /**
     * Callback used to run the bean.
     *
     * @param args incoming main method arguments
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) {
        long start = System.currentTimeMillis();
        List<Resource> resources = RouterParser.execute();
        if (resources.isEmpty()) {
            throw new IllegalStateException("未解析到任何接口，保留原有资源");
        }

        checkPermissions(resources);

        int batchSize = 50;
        resourceMapper.deleteAll();
        for (int i = 0; i < resources.size(); i += batchSize) {
            resourceMapper.insertBatch(resources.subList(i, Math.min(i + batchSize, resources.size())));
        }

        log.info("资源同步完成，接口 {} 个，批次 {}，耗时 {} ms", resources.size(),
                (resources.size() + batchSize - 1) / batchSize, System.currentTimeMillis() - start);
    }

    // 只报告编码差异，保留管理员配置及前端独立权限。
    private void checkPermissions(List<Resource> resources) {
        Set<String> unmatched = new TreeSet<>(resourceMapper.selectPermissionCodes());
        Set<String> missing = new TreeSet<>();
        for (Resource resource : resources) {
            String code = resource.getResourceCode();
            if (code != null && !unmatched.remove(code) && resource.getResourceLevel() == RouterLevel.PERM) {
                missing.add(code);
            }
        }

        if (!missing.isEmpty()) {
            log.warn("受控接口缺少对应权限 {} 个，示例 {}", missing.size(),
                    missing.stream().limit(10).collect(Collectors.toList()));
        }
        if (!unmatched.isEmpty()) {
            log.warn("未关联接口的权限 {} 个，可能含前端独立权限，示例 {}", unmatched.size(),
                    unmatched.stream().limit(10).collect(Collectors.toList()));
        }
    }
}
