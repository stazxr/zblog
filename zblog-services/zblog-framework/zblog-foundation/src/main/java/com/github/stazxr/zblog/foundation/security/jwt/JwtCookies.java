package com.github.stazxr.zblog.foundation.security.jwt;

import com.github.stazxr.zblog.foundation.security.jwt.autoconfigure.properties.JwtCookieProperties;
import org.springframework.http.ResponseCookie;
import org.springframework.util.StringUtils;

import java.time.Duration;

/**
 * 统一构建 JWT Cookie，保证签发和清理使用相同的作用域。
 *
 * @author SunTao
 * @since 2026-12-26
 */
public final class JwtCookies {
    private JwtCookies() {
    }

    public static ResponseCookie build(JwtCookieProperties properties, String name, String value, String path, Duration maxAge) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, value)
            .httpOnly(properties.isHttpOnly())
            .secure(properties.isSecure())
            .path(path)
            .sameSite(properties.getSameSite())
            .maxAge(maxAge);
        if (StringUtils.hasText(properties.getDomain())) {
            builder.domain(properties.getDomain().trim());
        }
        return builder.build();
    }
}
