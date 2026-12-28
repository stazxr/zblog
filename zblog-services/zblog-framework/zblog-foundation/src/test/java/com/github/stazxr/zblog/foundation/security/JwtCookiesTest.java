package com.github.stazxr.zblog.foundation.security;

import com.github.stazxr.zblog.foundation.security.jwt.JwtCookies;
import com.github.stazxr.zblog.foundation.security.jwt.autoconfigure.properties.JwtCookieProperties;
import com.github.stazxr.zblog.foundation.security.authn.handler.LogoutHandlerImpl;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class JwtCookiesTest {
    @Test
    public void defaultAndBlankDomainAreHostOnly() {
        JwtCookieProperties properties = new JwtCookieProperties();
        assertFalse(JwtCookies.build(properties, "token", "value", "/", Duration.ofSeconds(60)).toString().contains("Domain="));
        properties.setDomain("  ");
        assertFalse(JwtCookies.build(properties, "token", "value", "/", Duration.ZERO).toString().contains("Domain="));
    }

    @Test
    public void explicitDomainAndPathArePreserved() {
        JwtCookieProperties properties = new JwtCookieProperties();
        properties.setDomain("example.com");
        properties.setSecure(true);
        ResponseCookie cookie = JwtCookies.build(properties, "token", "", "/refresh", Duration.ZERO);
        assertEquals("example.com", cookie.getDomain());
        assertEquals("/refresh", cookie.getPath());
        assertEquals(Duration.ZERO, cookie.getMaxAge());
        assertTrue(cookie.isSecure());
        assertTrue(cookie.isHttpOnly());
    }

    @Test
    public void logoutWithoutAuthenticationClearsBothCookies() {
        JwtCookieProperties properties = new JwtCookieProperties();
        properties.setRefreshPath("/refresh");
        LogoutHandlerImpl handler = new LogoutHandlerImpl();
        handler.setJwtCookieProperties(properties);
        List<String> headers = new ArrayList<>();
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
            HttpServletResponse.class.getClassLoader(), new Class<?>[]{HttpServletResponse.class},
            (proxy, method, args) -> {
                if ("addHeader".equals(method.getName())) {
                    headers.add((String) args[1]);
                }
                return null;
            });
        handler.logout(null, response, null);
        assertEquals(2, headers.size());
        assertTrue(headers.get(0).contains("Max-Age=0"));
        assertTrue(headers.get(1).contains("Max-Age=0"));
        assertTrue(headers.get(1).contains("Path=/refresh"));
    }
}
