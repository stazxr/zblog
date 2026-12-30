package com.github.stazxr.zblog.ops.guard;

import com.github.stazxr.zblog.ops.domain.vo.OpsVo.Rule;
import com.github.stazxr.zblog.ops.mapper.OpsMapper;
import com.github.stazxr.zblog.foundation.ratelimit.core.RateLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class VisitorGuard implements HandlerInterceptor, WebMvcConfigurer {
    private final OpsMapper mapper;
    private final RateLimitService limiter;
    private final LongAdder blocked = new LongAdder();
    private final LongAdder limited = new LongAdder();
    private final LongAdder fallback = new LongAdder();
    private volatile Set<String> denied = Collections.emptySet();
    private volatile Rule policy = new Rule();
    private volatile boolean stale;

    public long denied() { return blocked.sum(); }
    public long throttled() { return limited.sum(); }
    public long degraded() { return fallback.sum(); }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns("/api/portal/**", "/api/ai/chat", "/api/ai/ask", "/api/ai/article")
                .order(-100);
    }

    // 只接受数字地址，不对用户输入做域名查询；代理须在受信任的服务器边界还原客户端 IP。
    public static String normalize(String value) {
        if (value == null || value.length() > 45 ||
                !(value.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}") ||
                  (value.contains(":") && value.matches("[a-fA-F0-9:.]+")))) {
            throw new IllegalArgumentException("请输入有效的 IPv4 或 IPv6 地址");
        }
        try {
            return InetAddress.getByName(value).getHostAddress();
        } catch (UnknownHostException ex) {
            throw new IllegalArgumentException("IP 地址无效");
        }
    }

    @Scheduled(fixedDelay = 5000)
    public void refresh() {
        try {
            Rule next = mapper.rule();
            denied = mapper.blocks().stream().map(row -> row.getIp()).collect(Collectors.toSet());
            policy = next == null ? new Rule() : next;
            stale = false;
        } catch (RuntimeException e) {
            if (!stale) log.warn("访问策略刷新失败，保留上次配置，请检查运维表");
            stale = true;
            fallback.increment();
        }
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equals(request.getMethod())) return true;
        String ip = normalize(request.getRemoteAddr().split("%", 2)[0]);
        if (denied.contains(ip)) {
            blocked.increment();
            return reject(response, 403, "当前地址访问受限");
        }
        Rule rule = policy;
        if (rule.isEnabled()) {
            try {
                if (!limiter.tryAcquire("zblog:ops:visitor:" + rule.getRevision() + ":" + ip,
                        rule.getSeconds(), rule.getRequests())) {
                    limited.increment();
                    response.setHeader("Retry-After", String.valueOf(rule.getSeconds()));
                    return reject(response, 429, "访问过于频繁，请稍后再试");
                }
            } catch (RuntimeException e) {
                fallback.increment();
            }
        }
        return true;
    }

    private boolean reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + status + ",\"message\":\"" + message + "\"}");
        return false;
    }
}
