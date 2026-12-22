package com.github.stazxr.zblog.base.controller;

import com.github.stazxr.zblog.base.service.HomeService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.Map;
import org.springframework.web.bind.annotation.RestController;

/**
 * 面板管理
 *
 * @author SunTao
 * @since 2026-12-22
 */
@RestController
@RequestMapping("/api/home")
@Api(value = "HomeController", tags = { "面板管理" })
public class HomeController {
    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/myArticles")
    @ApiOperation("首页我的文章")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "首页我的文章", code = "HOMEQ001", level = RouterLevel.PUBLIC)
    public Map<String, Object> myArticles() {
        checkPermission("ARTIQ001");
        return homeService.myArticles();
    }

    @GetMapping("/articleReview")
    @ApiOperation("首页待审核文章")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "首页待审核文章", code = "HOMEQ002", level = RouterLevel.PUBLIC)
    public Map<String, Object> articleReview() {
        checkPermission("ARTIQ011");
        return homeService.articleReview();
    }

    @GetMapping("/comments")
    @ApiOperation("首页评论总数")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "首页评论总数", code = "HOMEQ003", level = RouterLevel.PUBLIC)
    public Map<String, Object> comments() {
        checkPermission("COMNQ001");
        return homeService.comments();
    }

    @GetMapping("/pendingComments")
    @ApiOperation("首页待审核评论")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "首页待审核评论", code = "HOMEQ004", level = RouterLevel.PUBLIC)
    public Map<String, Object> pendingComments() {
        checkPermission("COMNQ001");
        return homeService.pendingComments();
    }

    @GetMapping("/visits")
    @ApiOperation("首页访问趋势")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "首页访问趋势", code = "HOMEQ005", level = RouterLevel.PUBLIC)
    public Map<String, Object> visits() {
        checkPermission("VISLQ001");
        return homeService.visits();
    }

    @GetMapping("/users")
    @ApiOperation("首页用户总数")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "首页用户总数", code = "HOMEQ006", level = RouterLevel.PUBLIC)
    public Map<String, Object> users() {
        checkPermission("USERQ001");
        return homeService.users();
    }

    private void checkPermission(String code) {
        SecurityUtils.getLoginId();
        if (!SecurityUtils.hasPermission(code)) {
            throw new AccessDeniedException("没有查看该首页数据的权限");
        }
    }
}
