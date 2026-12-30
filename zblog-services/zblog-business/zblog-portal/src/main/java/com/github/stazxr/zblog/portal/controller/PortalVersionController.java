package com.github.stazxr.zblog.portal.controller;

import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.core.base.PageResult;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.portal.domain.dto.query.VersionQueryDto;
import com.github.stazxr.zblog.version.api.VersionApi;
import com.github.stazxr.zblog.version.api.model.PublishedVersion;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import org.springframework.web.bind.annotation.*;

/**
 * 门户版本接口
 *
 * @author SunTao
 * @since 2026-12-31
 */
@RestController
@RequestMapping("/api/portal")
@Api(value = "PortalVersionController", tags = { "门户版本接口" })
public class PortalVersionController {
    private final VersionApi versionApi;

    public PortalVersionController(VersionApi versionApi) {
        this.versionApi = versionApi;
    }

    /**
     * 查询版本更新日志
     *
     * @param queryDto 查询参数
     * @return 版本更新日志分页结果
     */
    @GetMapping("/releases")
    @ApiOperation("查询版本更新日志")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询版本更新日志", code = "PORTQ015", level = RouterLevel.OPEN)
    public PageResult<PublishedVersion> queryReleases(VersionQueryDto queryDto) {
        return versionApi.queryPublishedVersions(queryDto);
    }
}
