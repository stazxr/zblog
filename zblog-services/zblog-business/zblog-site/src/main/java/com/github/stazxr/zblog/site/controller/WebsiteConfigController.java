package com.github.stazxr.zblog.site.controller;

import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.log.annotation.Log;
import com.github.stazxr.zblog.site.domain.dto.WebsiteConfigDto;
import com.github.stazxr.zblog.site.domain.vo.WebsiteConfigVo;
import com.github.stazxr.zblog.site.service.WebsiteConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 网站配置
 *
 * @author SunTao
 * @since 2026-08-20
 */
@RestController
@RequestMapping("/api/websiteConfig")
@Api(value = "WebsiteConfigController", tags = { "网站配置" })
public class WebsiteConfigController {
    private final WebsiteConfigService websiteConfigService;

    public WebsiteConfigController(WebsiteConfigService websiteConfigService) {
        this.websiteConfigService = websiteConfigService;
    }

    /**
     * 查询网站配置详情
     *
     * @return WebsiteConfigVo
     */
    @GetMapping(value = "/detail")
    @ApiOperation(value = "查询网站配置详情")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询网站配置详情", code = "WEBCQ001")
    public WebsiteConfigVo queryWebsiteConfigDetail() {
        return websiteConfigService.queryWebsiteConfigDetail();
    }

    /**
     * 编辑网站配置
     *
     * @param websiteConfigDto 网站配置信息
     * @return 保存后的版本号
     */
    @Log
    @PostMapping(value = "/edit")
    @ApiOperation(value = "编辑网站配置")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "编辑网站配置", code = "WEBCU001")
    public Integer editWebsiteConfig(@RequestBody @Validated WebsiteConfigDto websiteConfigDto) {
        return websiteConfigService.editWebsiteConfig(websiteConfigDto);
    }
}
