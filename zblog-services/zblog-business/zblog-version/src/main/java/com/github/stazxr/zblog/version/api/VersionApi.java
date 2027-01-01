package com.github.stazxr.zblog.version.api;

import com.github.stazxr.zblog.core.base.PageResult;
import com.github.stazxr.zblog.core.base.PageParam;
import com.github.stazxr.zblog.version.api.model.PublishedVersion;

/**
 * 修订版本对外服务接口
 *
 * @author SunTao
 * @since 2026-12-31
 */
public interface VersionApi {
    /**
     * 分页查询已发布的修订版本
     *
     * @param pageParam 分页参数
     * @return 已发布的修订版本
     */
    PageResult<PublishedVersion> queryPublishedVersions(PageParam pageParam);

    /**
     * 查询门户最新发布的版本名称
     *
     * @return 最新版本名称，无已发布版本时返回 null
     */
    String queryLatestPublishedVersionName();
}
