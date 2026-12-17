package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Configuration
@RequiredArgsConstructor
public class PortalMaintenanceConfig implements WebMvcConfigurer {
    private final PolicyService policies;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
                if ("OPTIONS".equals(request.getMethod())) return true;
                ObjectNode policy = policies.system();
                if (!policy.path("maintenance").asBoolean()) return true;
                response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(Values.object().put("code",503)
                    .put("message",policy.path("notice").asText()).toString());
                return false;
            }
        }).addPathPatterns("/api/portal/**").excludePathPatterns("/api/portal/policy");
    }
}
