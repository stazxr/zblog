package com.github.stazxr.zblog.version.api.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.core.base.PageParam;
import com.github.stazxr.zblog.core.base.PageResult;
import com.github.stazxr.zblog.version.api.VersionApi;
import com.github.stazxr.zblog.version.api.model.PublishedVersion;
import com.github.stazxr.zblog.version.mapper.VersionMapper;
import org.springframework.stereotype.Service;

/**
 * 对外提供只读的修订版本查询
 *
 * @author SunTao
 * @since 2026-12-31
 */
@Service
public class VersionApiImpl implements VersionApi {
    private final VersionMapper versionMapper;

    public VersionApiImpl(VersionMapper versionMapper) {
        this.versionMapper = versionMapper;
    }

    /**
     * 分页查询已发布的修订版本
     *
     * @param pageParam 分页参数
     * @return 已发布的修订版本
     */
    @Override
    public PageResult<PublishedVersion> queryPublishedVersions(PageParam pageParam) {
        // 参数检查
        pageParam.checkPage(30);
        // 分页查询
        IPage<PublishedVersion> page = versionMapper.selectPublishedVersions(
            new Page<>(pageParam.getPage(), pageParam.getPageSize())
        );
        return PageResult.from(page);
    }

    /**
     * 查询门户最新发布的版本名称
     *
     * @return 最新版本名称，无已发布版本时返回 null
     */
    @Override
    public String queryLatestPublishedVersionName() {
        return versionMapper.selectLatestPublishedVersionName();
    }
}
