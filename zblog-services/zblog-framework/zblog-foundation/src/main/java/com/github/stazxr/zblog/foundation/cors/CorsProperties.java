package com.github.stazxr.zblog.foundation.cors;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.io.Serializable;

/**
 * CORS 配置属性。
 *
 * @author Sun Tao
 * @since 2026-09-28
 */
@ConfigurationProperties(prefix = CorsProperties.CONFIG_PREFIX)
public class CorsProperties implements Serializable {
    private static final long serialVersionUID = -6791959558295388176L;

    static final String CONFIG_PREFIX = "zblog.base.cors";

    /**
     * 转换后的允许跨域来源数组。
     */
    private String[] allowedOriginPatternArray = new String[0];

    /**
     * 仅在限定了来源的情况下允许跨域携带凭据。
     */
    private boolean allowCredentials = true;

    /**
     * 设置跨域来源
     *
     * @param allowedOriginPatterns 允许的跨域来源，多个逗号分割
     */
    public void setAllowedOriginPatterns(String allowedOriginPatterns) {
        if (allowedOriginPatterns == null || allowedOriginPatterns.trim().isEmpty()) {
            this.allowedOriginPatternArray = new String[0];
            return;
        }

        // 端口列表内的逗号属于同一个 Spring OriginPattern。
        this.allowedOriginPatternArray = java.util.Arrays.stream(allowedOriginPatterns.split(",(?![^\\[\\]]*\\])"))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(CorsProperties::validateOrigin)
                .distinct()
                .toArray(String[]::new);
    }

    public String[] getAllowedOriginPatternArray() {
        return allowedOriginPatternArray.clone();
    }

    public boolean isAllowCredentials() {
        return allowCredentials;
    }

    public void setAllowCredentials(boolean allowCredentials) {
        this.allowCredentials = allowCredentials;
    }

    private static String validateOrigin(String value) {
        if ("*".equals(value)) {
            return value;
        }

        String origin = value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
        String host = origin.replaceFirst("^(https?://)\\*\\.", "$1sub.");
        int list = host.lastIndexOf(":[");
        if (list > host.indexOf("://")) {
            String ports = host.substring(list + 1);
            if (!ports.matches("\\[(?:\\*|\\d{1,5}(?:,\\d{1,5})*)\\]")) {
                throw new IllegalArgumentException("跨域端口列表格式错误");
            }
            if (!"[*]".equals(ports)) {
                for (String port : ports.substring(1, ports.length() - 1).split(",")) {
                    validatePort(Integer.parseInt(port));
                }
            }
            host = host.substring(0, list);
        }
        java.net.URI uri = java.net.URI.create(host);
        if (!("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))
                || uri.getHost() == null || uri.getUserInfo() != null || host.endsWith(":")
                || !uri.getRawPath().isEmpty() || uri.getQuery() != null || uri.getFragment() != null
                || (list >= 0 && uri.getPort() != -1)) {
            throw new IllegalArgumentException("跨域来源仅允许 HTTP(S) 协议、主机和端口");
        }
        if (uri.getPort() != -1) {
            validatePort(uri.getPort());
        }
        return origin;
    }

    private static void validatePort(int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("跨域端口超出有效范围");
        }
    }
}
