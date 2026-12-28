package com.github.stazxr.zblog.foundation.security.filter;

import com.github.stazxr.zblog.foundation.exception.code.CommonErrorCode;
import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;
import com.github.stazxr.zblog.foundation.rest.Result;
import com.github.stazxr.zblog.foundation.rest.util.ResponseUtils;
import com.github.stazxr.zblog.foundation.security.cache.BlackWhiteListCache;
import com.github.stazxr.zblog.util.net.IpUtils;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * IP 检查过滤器，用于拦截请求并根据 IP 黑白名单规则进行过滤。
 * <p>
 * 黑名单优先于白名单。被列入黑名单的 IP 请求将被拒绝；
 * 被列入白名单的 IP 请求将直接通过，其他请求将继续执行后续的过滤器链。
 * </p>
 *
 * @author SunTao
 * @since 2024-11-17
 */
@Component
public class IpCheckFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        // 获取请求IP
        String requestIp = IpUtils.getTrustedIp(request);

        // 黑名单优先。白名单不绕过后续认证和授权。
        if (BlackWhiteListCache.isBlacklisted(requestIp)) {
            handleBlacklistedIp(response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    /** 返回统一的 403 JSON 响应，避免混合 Writer 和 OutputStream。 */
    private void handleBlacklistedIp(HttpServletResponse response) throws IOException {
        ErrorCode errorCode = CommonErrorCode.EBASEA000;
        Result<?> result = Result.failure(errorCode.getCode(), errorCode.getMessage());
        ResponseUtils.responseJsonWriter(response, result, HttpStatus.FORBIDDEN);
    }
}
