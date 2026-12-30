package com.github.stazxr.zblog.ops.guard;

import com.github.stazxr.zblog.foundation.file.autoconfigure.properties.FileProperties;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.ops.mapper.CenterMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.ResourceHttpRequestHandler;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@RequiredArgsConstructor
public class LocalResourceGuard implements WebMvcConfigurer, HandlerInterceptor {
    private final CenterMapper db;
    private final FileProperties properties;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        String prefix = properties.getLocal().getFileAccessUrl().replaceFirst("^.+?://[^/]+", "");
        registry.addInterceptor(this).addPathPatterns(prefix + (prefix.endsWith("/") ? "**" : "/**"));
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof ResourceHttpRequestHandler) || "OPTIONS".equals(request.getMethod())) return true;
        response.setHeader("Cache-Control", "private, no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");
        String path = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        Long uid = SecurityUtils.isAuthenticated() ? SecurityUtils.getLoginId() : null;
        if (path != null && db.visible(path.replaceFirst("^/+", ""), uid) == 1) return true;
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        return false;
    }
}
