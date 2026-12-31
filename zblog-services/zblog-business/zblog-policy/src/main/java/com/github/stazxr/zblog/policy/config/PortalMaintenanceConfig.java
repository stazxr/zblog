package com.github.stazxr.zblog.policy.config;

import com.github.stazxr.zblog.policy.service.PolicyService;

import com.github.stazxr.zblog.policy.api.PolicyValues;

import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Configuration
public class PortalMaintenanceConfig implements WebMvcConfigurer {
    private final PolicyService policies;

    public PortalMaintenanceConfig(PolicyService policies) {
        this.policies = policies;
    }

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
                response.getWriter().write(PolicyValues.object().put("code",503)
                    .put("message",policy.path("notice").asText()).toString());
                return false;
            }
        }).addPathPatterns("/api/portal/**").excludePathPatterns("/api/portal/policy");
    }
}
