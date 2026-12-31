package com.github.stazxr.zblog.portal.controller;

import com.github.stazxr.zblog.appearance.api.AppearanceApi;
import com.github.stazxr.zblog.appearance.api.model.PortalPage;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.context.Context;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** 门户外观接口 */
@RestController
@RequestMapping("/api/portal")
@Api(value = "PortalAppearanceController", tags = {"门户外观"})
public class PortalAppearanceController {
    private final AppearanceApi appearanceApi;

    public PortalAppearanceController(AppearanceApi appearanceApi) {
        this.appearanceApi = appearanceApi;
    }

    /**
     * 查询博客页面信息
     *
     * @return Map<String, List<PortalPage>>
     *     K: pageLabel
     *     V: List<PortalPage>
     */
    @GetMapping("/queryPageInfo")
    @ApiOperation(value = "查询博客页面信息")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询博客页面信息", code = "PORTQ002", level = RouterLevel.OPEN)
    public Map<String, List<PortalPage>> queryPageInfo() {
        Long userId = SecurityUtils.isAuthenticated() ? SecurityUtils.getLoginId() : null;
        return appearanceApi.queryPageInfo(userId, Context.get("x-client-type"));
    }
}
