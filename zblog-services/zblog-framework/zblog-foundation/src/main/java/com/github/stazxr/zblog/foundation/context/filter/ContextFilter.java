package com.github.stazxr.zblog.foundation.context.filter;

import com.github.stazxr.zblog.foundation.context.Context;
import com.github.stazxr.zblog.foundation.context.ContextHelper;
import com.github.stazxr.zblog.foundation.context.autoconfigure.properties.ContextProperties;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
 * Servlet filter that manages application-specific context.
 *
 * <p>
 * 1. 创建线程上下文 CoreContext 并根据请求 header 填充上下文变量。
 * 2. 请求处理完成后自动清理上下文。
 * </p>
 *
 * @author SunTao
 * @since 2024-07-02
 */
public class ContextFilter extends OncePerRequestFilter {
    private final Set<String> allowedHeaderSet;

    /**
     * 复用配置初始化时生成的请求头白名单。
     *
     * @param contextProperties 上下文配置
     */
    public ContextFilter(ContextProperties contextProperties) {
        this.allowedHeaderSet = contextProperties.getAllowedHeaders();
    }

    /**
     * 核心过滤方法。
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param filterChain FilterChain
     * @throws ServletException Servlet 异常
     * @throws IOException IO 异常
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        try {
            ContextHelper.createContext(request, allowedHeaderSet);
            Context.print();
            filterChain.doFilter(request, response);
        } finally {
            ContextHelper.clearContext();
        }
    }
}
