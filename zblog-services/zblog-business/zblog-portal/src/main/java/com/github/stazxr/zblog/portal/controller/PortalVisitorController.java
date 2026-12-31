package com.github.stazxr.zblog.portal.controller;

import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.context.Context;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.ratelimit.core.RateLimitFallback;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.util.net.IpUtils;
import com.github.stazxr.zblog.visitor.api.VisitorApi;
import com.github.stazxr.zblog.visitor.api.model.VisitorRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import javax.servlet.http.HttpServletRequest;

/** 门户访客接口 */
@RestController
@RequestMapping("/api/portal")
@Api(value = "PortalVisitorController", tags = {"门户访客"})
public class PortalVisitorController {
    private static final Logger log = LoggerFactory.getLogger(PortalVisitorController.class);
    private final VisitorApi visitorApi;

    public PortalVisitorController(VisitorApi visitorApi) {
        this.visitorApi = visitorApi;
    }

    /**
     * 记录访客信息
     *
     * @param request 请求信息
     */
    @PostMapping(value = "/recordVisitor")
    @ApiOperation(value = "记录访客信息")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "记录访客信息", code = "PORTA001", level = RouterLevel.OPEN)
    @RateLimit(count = 1, time = 3600, enableApi = false, enableIp = true, fallback = RateLimitFallback.SUCCESS)
    public void recordVisitor(HttpServletRequest request) {
        visitorApi.recordVisitor(currentVisit(request));
    }

    /**
     * 记录访客日志
     *
     * @param request 请求信息
     */
    @PostMapping(value = "/recordVisitorLog")
    @ApiOperation(value = "记录访客日志")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "记录访客日志", code = "PORTA002", level = RouterLevel.OPEN)
    public void recordVisitorLog(HttpServletRequest request) {
        try {
            VisitorRequest visit = currentVisit(request);
            visit.setPath(Context.get("x-page-path"));
            visit.setTitle(decodeTitle(Context.get("x-page-title")));
            visit.setType(Context.get("x-page-type"));
            visit.setReferer(request.getHeader("Referer"));
            visitorApi.recordVisitorLog(visit);
        } catch (RuntimeException ex) {
            log.error("记录访客日志失败", ex);
        }
    }

    private VisitorRequest currentVisit(HttpServletRequest request) {
        VisitorRequest visit = new VisitorRequest();
        visit.setVisitorId(Context.get("x-visitor-id"));
        visit.setUserId(SecurityUtils.isAuthenticated() ? SecurityUtils.getLoginId() : null);
        visit.setIp(IpUtils.getTrustedIp(request));
        visit.setUserAgent(IpUtils.getUserAgent(request));
        return visit;
    }

    private String decodeTitle(String title) {
        if (title == null) {
            return null;
        }
        try {
            return URLDecoder.decode(title, StandardCharsets.UTF_8.name());
        } catch (IllegalArgumentException | UnsupportedEncodingException ex) {
            return title;
        }
    }
}
