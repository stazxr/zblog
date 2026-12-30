package com.github.stazxr.zblog.config;

import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Tomcat 可信代理配置校验器
 *
 * @author SunTao
 * @since 2026-12-30
 */
@Component
public class RemoteIpProxyValidator implements WebServerFactoryCustomizer<TomcatServletWebServerFactory> {
    private static final String KEY = "zblog.server.remoteIp.internalProxies";

    /**
     * 匹配独立或由竖线分隔的常见通配分支，允许分支使用首尾锚点
     */
    private static final Pattern UNRESTRICTED_BRANCH = Pattern.compile(
        "(?:^|\\|)\\^?(?:\\.|\\[0-9\\.\\]|\\[0-9a-f:\\])[+*]\\$?(?:\\||$)", Pattern.CASE_INSENSITIVE
    );

    private final ServerProperties serverProperties;

    public RemoteIpProxyValidator(ServerProperties serverProperties) {
        this.serverProperties = serverProperties;
    }

    /**
     * 拒绝空值、非法正则和常见的全地址匹配规则
     *
     * @param factory Tomcat 容器工厂
     * @throws IllegalStateException 可信代理配置无效
     */
    @Override
    public void customize(TomcatServletWebServerFactory factory) {
        String value = serverProperties.getTomcat().getRemoteip().getInternalProxies();
        if (!StringUtils.hasText(value)) {
            throw new IllegalStateException(KEY + " 不能为空，请明确指定可信代理地址");
        }

        Pattern pattern;
        try {
            pattern = Pattern.compile(value);
        } catch (PatternSyntaxException ex) {
            throw new IllegalStateException(KEY + " 正则表达式无效", ex);
        }

        if (pattern.matcher("").matches() || UNRESTRICTED_BRANCH.matcher(value).find()) {
            throw new IllegalStateException(KEY + " 匹配范围过宽，请限定可信代理地址");
        }
    }
}
