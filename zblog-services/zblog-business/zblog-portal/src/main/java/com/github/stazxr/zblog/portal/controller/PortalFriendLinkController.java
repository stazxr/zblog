package com.github.stazxr.zblog.portal.controller;

import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.context.Context;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.friendlink.api.FriendLinkApi;
import com.github.stazxr.zblog.friendlink.api.model.ApplyFriendLinkDto;
import com.github.stazxr.zblog.friendlink.api.model.PublishedFriendLink;
import com.github.stazxr.zblog.log.annotation.Log;
import com.github.stazxr.zblog.util.net.IpUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/** 门户友链接口 */
@RestController
@RequestMapping("/api/portal")
@Api(value = "PortalFriendLinkController", tags = {"门户友链"})
public class PortalFriendLinkController {
    private final FriendLinkApi friendLinkApi;

    public PortalFriendLinkController(FriendLinkApi friendLinkApi) {
        this.friendLinkApi = friendLinkApi;
    }

    /**
     * 查询前台友链列表
     *
     * @return Map<String, List<PublishedFriendLink>>
     */
    @GetMapping(value = "/queryFriendLinkList")
    @ApiOperation(value = "查询前台友链列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询前台友链列表", code = "PORTQ004", level = RouterLevel.OPEN)
    public Map<String, List<PublishedFriendLink>> queryFriendLinkList() {
        return friendLinkApi.queryFriendLinkList();
    }

    /**
     * 友链申请
     *
     * @param friendLinkDto 友链信息
     */
    @Log
    @PostMapping(value = "/applyFriendLink")
    @ApiOperation(value = "友链申请")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "友链申请", code = "PORTA004", level = RouterLevel.OPEN)
    @RateLimit(count = 2, time = 60, enableApi = false, enableIp = true)
    public void applyFriendLink(@RequestBody @Validated ApplyFriendLinkDto friendLinkDto) {
        friendLinkApi.applyFriendLink(friendLinkDto);
    }

    /**
     * 记录友链点击日志
     *
     * @param request 请求信息
     * @param friendLinkId 友链id
     */
    @Log
    @PostMapping(value = "/recordFriendLinkClickLog")
    @ApiOperation(value = "记录友链点击日志")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "friendLinkId", value = "友链id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "记录友链点击日志", code = "PORTA005", level = RouterLevel.OPEN)
    @RateLimit(count = 1000, time = 86400, enableApi = false, enableIp = true)
    public void recordFriendLinkClickLog(HttpServletRequest request, @RequestParam Long friendLinkId) {
        friendLinkApi.recordFriendLinkClickLog(friendLinkId, Context.get("x-visitor-id"), IpUtils.getTrustedIp(request));
    }
}
