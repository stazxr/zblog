package com.github.stazxr.zblog.portal.controller;

import com.github.stazxr.zblog.appearance.api.AppearanceApi;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.context.Context;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.portal.domain.bo.WebInitInfo;
import com.github.stazxr.zblog.site.api.SiteApi;
import com.github.stazxr.zblog.site.api.model.CommentEmojiVo;
import com.github.stazxr.zblog.version.api.VersionApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 门户网站配置接口
 *
 * @author SunTao
 * @since 2026-08-22
 */
@RestController
@RequestMapping("/api/portal")
@Api(value = "PortalSiteController", tags = { "门户网站配置" })
public class PortalSiteController {
    private final SiteApi siteApi;

    private final AppearanceApi appearanceApi;

    private final VersionApi versionApi;

    public PortalSiteController(SiteApi siteApi, AppearanceApi appearanceApi, VersionApi versionApi) {
        this.siteApi = siteApi;
        this.appearanceApi = appearanceApi;
        this.versionApi = versionApi;
    }

    /**
     * 获取网站初始化信息
     *
     * @return WebInitInfo
     */
    @GetMapping("/init")
    @ApiOperation(value = "获取网站初始化信息")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "获取网站初始化信息", code = "PORTQ000", level = RouterLevel.OPEN)
    public WebInitInfo init() {
        WebInitInfo info = new WebInitInfo();
        info.setConfig(siteApi.getConfig());
        Long userId = SecurityUtils.isAuthenticated() ? SecurityUtils.getLoginId() : null;
        info.setCurrentVersion(versionApi.queryLatestPublishedVersionName());
        info.setPages(appearanceApi.queryPageInfo(userId, Context.get("x-client-type")));
        info.setLinks(siteApi.getLinks());
        return info;
    }

    /**
     * 查询评论表情包
     *
     * @return List<CommentEmojiVo>
     */
    @GetMapping(value = "/queryCommentImageList")
    @ApiOperation(value = "查询评论表情包")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询评论表情包", code = "PORTQ005", level = RouterLevel.OPEN)
    public List<CommentEmojiVo> queryCommentImageList() {
        return siteApi.getEmojis();
    }
}
