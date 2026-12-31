package com.github.stazxr.zblog.permission.service.impl;

import com.github.stazxr.zblog.permission.mapper.ResourceMapper;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.router.Resource;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.router.RouterParser;
import com.github.stazxr.zblog.foundation.security.authz.metadata.ResourceCacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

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

        if (!Integer.valueOf(1).equals(resourceMapper.lockForSync())) {
            throw new IllegalStateException("资源同步锁未初始化，保留原有资源");
        }

        // 资源权限检查
        checkPermissions(resources);

        int batchSize = 50;
        resourceMapper.deleteAll();
        for (int i = 0; i < resources.size(); i += batchSize) {
            resourceMapper.insertBatch(resources.subList(i, Math.min(i + batchSize, resources.size())));
        }

        log.info("资源同步完成，接口 {} 个，批次 {}，耗时 {} ms", resources.size(),
                (resources.size() + batchSize - 1) / batchSize, System.currentTimeMillis() - start);
    }

    /**
     * 检查接口与权限编码的对应关系，仅记录告警，不修改权限数据。
     *
     * @param resources 启动时解析的接口资源
     */
    private void checkPermissions(List<Resource> resources) {
        Set<String> permissionCodes = new HashSet<>(resourceMapper.selectPermissionCodes());

        // 接口存在，但权限表中不存在对应权限
        List<Resource> missing = findMissingPermissions(resources, permissionCodes);
        if (!missing.isEmpty()) {
            log.warn("发现受控接口缺少对应权限，共 {} 个", missing.size());
            for (Resource resource : missing) {
                log.warn("[{}] {} {} {}", resource.getResourceCode(), resource.getResourceName(),
                        resource.getResourceMethod(), resource.getResourceUri());
            }
        }

        // 从权限表编码中排除所有已关联接口的编码，剩余项可能是前端独立权限。
        Set<String> unmatched = new TreeSet<>(permissionCodes);
        for (Resource resource : resources) {
            if (resource.getResourceCode() != null) {
                unmatched.remove(resource.getResourceCode());
            }
        }
        if (!unmatched.isEmpty()) {
            log.warn("未关联接口的权限 {} 个，可能含前端独立权限，示例 {}", unmatched.size(),
                    unmatched.stream().limit(10).collect(Collectors.toList()));
        }
    }

    /**
     * 按接口编码查找权限表中缺少对应记录的受控接口。
     *
     * @param resources 启动时解析的接口资源
     * @param permissionCodes 权限表中未删除的权限编码
     * @return 按接口编码升序排列的缺失权限接口列表
     */
    static List<Resource> findMissingPermissions(List<Resource> resources, Set<String> permissionCodes) {
        return resources.stream()
                .filter(resource -> resource.getResourceLevel() == RouterLevel.PERM)
                .filter(resource -> resource.getResourceCode() != null)
                .filter(resource -> !permissionCodes.contains(resource.getResourceCode()))
                .sorted(Comparator.comparing(Resource::getResourceCode))
                .collect(Collectors.toList());
    }
}
