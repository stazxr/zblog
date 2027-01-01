package com.github.stazxr.zblog.version.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.log.annotation.Log;
import com.github.stazxr.zblog.version.domain.dto.VersionDto;
import com.github.stazxr.zblog.version.domain.dto.VersionQueryDto;
import com.github.stazxr.zblog.version.domain.vo.VersionVo;
import com.github.stazxr.zblog.version.service.VersionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 修订版本管理
 *
 * @author SunTao
 * @since 2022-10-14
 */
@RestController
@RequestMapping("/api/version")
@Api(value = "VersionController", tags = { "修订版本管理" })
public class VersionController {
    private final VersionService versionService;

    public VersionController(VersionService versionService) {
        this.versionService = versionService;
    }

    /**
     * 分页查询版本列表
     *
     * @param queryDto 查询参数
     * @return IPage<VersionVo>
     */
    @GetMapping(value = "/pageList")
    @ApiOperation("分页查询版本列表")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "分页查询版本列表", code = "VERSQ001")
    public IPage<VersionVo> pageList(VersionQueryDto queryDto) {
        return versionService.queryVersionListByPage(queryDto);
    }

    /**
     * 查询版本详情
     *
     * @param versionId 版本id
     * @return VersionVo
     */
    @GetMapping(value = "/queryVersionDetail")
    @ApiOperation("查询版本详情")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "versionId", value = "版本id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "查询版本详情", code = "VERSQ002")
    public VersionVo queryVersionDetail(@RequestParam Long versionId) {
        return versionService.queryVersionDetail(versionId);
    }

    /**
     * 新增版本
     *
     * @param versionDto 版本
     */
    @Log
    @PostMapping(value = "/addVersion")
    @ApiOperation("新增版本")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "新增版本", code = "VERSA001")
    public void addVersion(@RequestBody @Validated(Create.class) VersionDto versionDto) {
        versionService.addVersion(versionDto);
    }

    /**
     * 编辑版本
     *
     * @param versionDto 版本
     */
    @Log
    @PostMapping(value = "/editVersion")
    @ApiOperation("编辑版本")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "编辑版本", code = "VERSU001")
    public void editVersion(@RequestBody @Validated(Update.class) VersionDto versionDto) {
        versionService.editVersion(versionDto);
    }

    /**
     * 删除版本
     *
     * @param versionId 版本id
     * @param version 乐观锁版本
     */
    @Log
    @PostMapping(value = "/deleteVersion")
    @ApiOperation("删除版本")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "versionId", value = "版本id", required = true, dataTypeClass = Long.class),
        @ApiImplicitParam(name = "version", value = "乐观锁版本", required = true, dataTypeClass = Integer.class)
    })
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "删除版本", code = "VERSD001")
    public void deleteVersion(@RequestParam Long versionId, @RequestParam Integer version) {
        versionService.deleteVersion(versionId, version);
    }

    /**
     * 查询最新发布的版本名称
     *
     * @return 最新版本名称，无已发布版本时返回 null
     */
    @GetMapping(value = "/queryLatestVersionName")
    @ApiOperation("查询最新发布的版本名称")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询最新发布的版本名称", code = "VERSQ003", level = RouterLevel.PUBLIC)
    public String queryLatestVersionName() {
        return versionService.queryLatestVersionName();
    }
}
