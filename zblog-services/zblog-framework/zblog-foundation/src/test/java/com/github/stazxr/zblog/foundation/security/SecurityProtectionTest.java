package com.github.stazxr.zblog.foundation.security;

import com.github.stazxr.zblog.foundation.cors.CorsFilterAutoConfiguration;
import com.github.stazxr.zblog.foundation.cors.CorsProperties;
import com.github.stazxr.zblog.foundation.security.cache.BlackWhiteListCache;
import com.github.stazxr.zblog.foundation.security.filter.IpCheckFilter;
import com.github.stazxr.zblog.util.net.IpUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.web.filter.CorsFilter;

import javax.servlet.http.Cookie;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class SecurityProtectionTest {
    private final BlackWhiteListCache lists = new BlackWhiteListCache();

    @AfterEach
    public void clearLists() {
        lists.updateBlacklist(null);
        lists.updateWhitelist(null);
    }

    @Test
    public void forwardedHeadersDoNotOverrideContainerAddress() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("192.0.2.10");
        request.addHeader("X-Real-IP", "192.0.2.20");
        request.addHeader("X-Forwarded-For", "192.0.2.30");
        assertEquals("192.0.2.10", IpUtils.getTrustedIp(request));
    }

    @Test
    public void listUpdatesPublishIndependentSnapshots() {
        Set<String> source = new HashSet<>(Collections.singleton("192.0.2.10"));
        lists.updateBlacklist(source);
        source.clear();
        assertTrue(BlackWhiteListCache.isBlacklisted("192.0.2.10"));
        assertFalse(BlackWhiteListCache.isBlacklisted(null));
        lists.updateBlacklist(null);
        assertFalse(BlackWhiteListCache.isBlacklisted("192.0.2.10"));
    }

    @Test
    public void blacklistWinsAndWritesSingleJsonResponse() throws Exception {
        lists.updateBlacklist(Collections.singleton("192.0.2.10"));
        lists.updateWhitelist(Collections.singleton("192.0.2.10"));
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/test");
        request.setRemoteAddr("192.0.2.10");
        MockHttpServletResponse response = new MockHttpServletResponse();
        new IpCheckFilter().doFilter(request, response, (req, res) -> fail("blocked request reached downstream"));
        assertEquals(403, response.getStatus());
        assertTrue(response.getContentType().startsWith("application/json"));
        assertTrue(response.getContentAsString().contains("EBASEA000"));
    }

    @Test
    public void unlistedRequestContinuesExactlyOnce() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/test");
        request.setRemoteAddr("192.0.2.10");
        AtomicInteger calls = new AtomicInteger();
        new IpCheckFilter().doFilter(request, new MockHttpServletResponse(), (req, res) -> calls.incrementAndGet());
        assertEquals(1, calls.get());
    }

    @Test
    public void wildcardCorsDoesNotAllowCredentials() throws Exception {
        MockHttpServletResponse response = corsResponse("*", "https://example.test", true);
        assertEquals("https://example.test", response.getHeader("Access-Control-Allow-Origin"));
        assertNull(response.getHeader("Access-Control-Allow-Credentials"));
    }

    @Test
    public void explicitCorsOriginAllowsCredentials() throws Exception {
        MockHttpServletResponse response = corsResponse("https://example.test", "https://example.test", true);
        assertEquals("true", response.getHeader("Access-Control-Allow-Credentials"));
    }

    @Test
    public void untrustedOriginIsRejected() throws Exception {
        assertEquals(403, corsResponse("https://example.test", "https://other.test", true).getStatus());
    }

    @Test
    public void credentialsCanBeDisabledForExplicitOrigin() throws Exception {
        assertNull(corsResponse("https://example.test", "https://example.test", false)
                .getHeader("Access-Control-Allow-Credentials"));
    }

    @Test
    public void csrfCookieRequiresMatchingHeaderOnPost() throws Exception {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookiePath("/");
        CsrfFilter filter = new CsrfFilter(repository);
        MockHttpServletResponse initial = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest("GET", "/api/test"), initial, (req, res) -> {});
        Cookie token = initial.getCookie("XSRF-TOKEN");
        assertNotNull(token);
        assertFalse(token.isHttpOnly());
        assertEquals("/", token.getPath());

        MockHttpServletRequest missing = new MockHttpServletRequest("POST", "/api/test");
        missing.setCookies(token);
        MockHttpServletResponse rejected = new MockHttpServletResponse();
        filter.doFilter(missing, rejected, (req, res) -> fail("missing CSRF header accepted"));
        assertEquals(403, rejected.getStatus());

        MockHttpServletRequest valid = new MockHttpServletRequest("POST", "/api/test");
        valid.setCookies(token);
        valid.addHeader("X-XSRF-TOKEN", token.getValue());
        AtomicInteger calls = new AtomicInteger();
        filter.doFilter(valid, new MockHttpServletResponse(), (req, res) -> calls.incrementAndGet());
        assertEquals(1, calls.get());
    }

    private MockHttpServletResponse corsResponse(String origins, String origin, boolean credentials) throws Exception {
        CorsProperties properties = new CorsProperties();
        properties.setAllowedOriginPatterns(origins);
        properties.setAllowCredentials(credentials);
        CorsFilter filter = new CorsFilterAutoConfiguration(properties).corsFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/test");
        request.addHeader("Origin", origin);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, (req, res) -> {});
        return response;
    }

    @Test
    void wildcardInMixedListAlsoDisablesCredentials() throws Exception {
        assertNull(corsResponse("https://example.test, *", "https://other.test", true)
                .getHeader("Access-Control-Allow-Credentials"));
    }
}
