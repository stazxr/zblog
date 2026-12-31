package com.github.stazxr.zblog.portal.controller;

import com.github.stazxr.zblog.barrage.api.BarrageApi;
import com.github.stazxr.zblog.barrage.api.model.BarrageActor;
import com.github.stazxr.zblog.barrage.api.model.BarrageMessageDto;
import com.github.stazxr.zblog.barrage.api.model.PublishedBarrage;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.context.Context;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.log.annotation.Log;
import com.github.stazxr.zblog.portal.domain.bo.UserBaseInfo;
import com.github.stazxr.zblog.portal.service.PortalService;
import com.github.stazxr.zblog.util.net.IpUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import javax.servlet.http.HttpServletRequest;

/** 门户弹幕接口 */
@RestController
@RequestMapping("/api/portal")
@Api(value = "PortalBarrageController", tags = {"门户弹幕"})
public class PortalBarrageController {
    private final BarrageApi barrageApi;
    private final PortalService portalService;

    public PortalBarrageController(BarrageApi barrageApi, PortalService portalService) {
        this.barrageApi = barrageApi;
        this.portalService = portalService;
    }

    /**
     * 查询最新弹幕列表
     *
     * @return List<PublishedBarrage>
     */
    @GetMapping(value = "/queryBarrageMessageList")
    @ApiOperation(value = "查询最新弹幕列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询最新弹幕列表", code = "PORTQ003", level = RouterLevel.OPEN)
    public List<PublishedBarrage> queryBarrageMessageList() {
        return barrageApi.queryBarrageMessageList();
    }

    /**
     * 新增弹幕
     *
     * @param request 请求信息
     * @param barrageMessageDto 弹幕信息
     */
    @Log
    @PostMapping(value = "/addBarrageMessage")
    @ApiOperation(value = "新增弹幕")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "新增弹幕", code = "PORTA003", level = RouterLevel.OPEN)
    @RateLimit(count = 5, time = 60, enableApi = false, enableIp = true, message = "{PORTAL_BARRAGE_MESSAGE_RATE_LIMIT}")
    public void addBarrageMessage(HttpServletRequest request, @RequestBody @Validated BarrageMessageDto barrageMessageDto) {
        BarrageActor actor = currentActor(request);
        UserBaseInfo user = portalService.currentWebUserDetail().getUser();
        if (user != null) {
            actor.setNickname(user.getNickname());
            actor.setAvatar(user.getAvatar());
        }
        barrageApi.addBarrageMessage(actor, barrageMessageDto.getContent());
    }

    /**
     * 点赞弹幕
     *
     * @param request 请求信息
     * @param barrageMessageId 弹幕id
     * @return boolean true:点赞成功 false:已点赞
     */
    @Log
    @PostMapping(value = "/likeBarrageMessage")
    @ApiOperation(value = "点赞弹幕")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "barrageMessageId", value = "弹幕id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "点赞弹幕", code = "PORTU001", level = RouterLevel.OPEN)
    @RateLimit(count = 60, time = 180, enableApi = false, enableIp = true)
    public boolean likeBarrageMessage(HttpServletRequest request, @RequestParam Long barrageMessageId) {
        return barrageApi.likeBarrageMessage(currentActor(request), barrageMessageId);
    }

    private BarrageActor currentActor(HttpServletRequest request) {
        BarrageActor actor = new BarrageActor();
        if (SecurityUtils.isAuthenticated()) {
            actor.setUserId(SecurityUtils.getLoginId());
        } else {
            actor.setVisitorId(Context.get("x-visitor-id"));
        }
        actor.setIp(IpUtils.getTrustedIp(request));
        actor.setUserAgent(IpUtils.getUserAgent(request));
        return actor;
    }
}
