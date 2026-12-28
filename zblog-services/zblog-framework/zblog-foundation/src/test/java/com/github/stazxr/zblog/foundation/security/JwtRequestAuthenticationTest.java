package com.github.stazxr.zblog.foundation.security;

import com.github.stazxr.zblog.foundation.cache.memory.MemoryCache;
import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.context.CoreContext;
import com.github.stazxr.zblog.foundation.context.autoconfigure.properties.ContextProperties;
import com.github.stazxr.zblog.foundation.context.constant.TagConstants;
import com.github.stazxr.zblog.foundation.context.entity.ContextTag;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.security.authz.metadata.SecurityResourceService;
import com.github.stazxr.zblog.foundation.security.cache.SecurityUserCache;
import com.github.stazxr.zblog.foundation.security.authn.handler.LogoutHandlerImpl;
import com.github.stazxr.zblog.foundation.security.jwt.autoconfigure.properties.JwtCookieProperties;
import com.github.stazxr.zblog.foundation.security.service.SecurityLogoutService;
import com.github.stazxr.zblog.foundation.security.core.SecurityUser;
import com.github.stazxr.zblog.foundation.security.core.TokenError;
import com.github.stazxr.zblog.foundation.security.core.UserStatus;
import com.github.stazxr.zblog.foundation.security.jwt.JwtConstants;
import com.github.stazxr.zblog.foundation.security.jwt.autoconfigure.properties.JwtProperties;
import com.github.stazxr.zblog.foundation.security.jwt.decoder.JwtDecodingException;
import com.github.stazxr.zblog.foundation.security.jwt.exception.JwtAuthenticationException;
import com.github.stazxr.zblog.foundation.security.jwt.filter.JwtAuthenticationFilter;
import com.github.stazxr.zblog.foundation.security.jwt.storage.JwtTokenStorage;
import com.github.stazxr.zblog.foundation.security.jwt.storage.TokenPayload;
import com.github.stazxr.zblog.foundation.security.service.SecurityUserService;
import com.nimbusds.jwt.JWTClaimsSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import javax.servlet.http.Cookie;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class JwtRequestAuthenticationTest {
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter();
    private final JwtTokenStorage storage = mock(JwtTokenStorage.class);
    private final SecurityUserService users = mock(SecurityUserService.class);
    private final SecurityResourceService resources = mock(SecurityResourceService.class);
    private final AtomicReference<TokenError> error = new AtomicReference<>();
    private final String uid = Long.toString(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
    private final String path = "/api/test";
    private ThreadLocal<CoreContext> contextHolder;
    private CoreContext previousContext;
    private Map<String, String> previousMdc;

    @BeforeAll
    public static void initializeCache() {
        GlobalCache.init(new MemoryCache<>());
    }

    @BeforeEach
    @SuppressWarnings("unchecked")
    public void setup() throws Exception {
        SecurityContextHolder.clearContext();
        previousMdc = MDC.getCopyOfContextMap();
        // 只安装本测试线程的上下文，不改变全局 SpringContextHolder 初始化状态。
        Class<?> holderType = Class.forName("com.github.stazxr.zblog.foundation.context.CoreContextHolder");
        contextHolder = (ThreadLocal<CoreContext>) ReflectionTestUtils.getField(holderType, "CONTEXT");
        previousContext = contextHolder.get();
        ContextProperties context = new ContextProperties();
        context.setTags(Collections.singletonList(new ContextTag(TagConstants.LOGIN_ID_TAG, null)));
        contextHolder.set(new CoreContext(context));

        JwtProperties properties = new JwtProperties();
        properties.setCheckIpChange(false);
        filter.setJwtProperties(properties);
        filter.setJwtTokenStorage(storage);
        filter.setSecurityUserService(users);
        filter.setSecurityResourceService(resources);
        filter.setLoginPath("/api/login");
        filter.setErrorPath("/error");
        filter.setJwtDecoder(token -> claims(new Date(System.currentTimeMillis() + 60000)));
        filter.setAuthenticationEntryPoint((req, res, ex) -> {
            error.set(((JwtAuthenticationException) ex).getTokenError());
            res.setStatus(401);
        });
        when(resources.getResourceLevel(path, "GET")).thenReturn(RouterLevel.PUBLIC);
        when(storage.get(uid)).thenReturn(new TokenPayload(uid, "test", new Date(), "ATK_test", "RTK_test"));
        SecurityUser user = new SecurityUser();
        user.setId(Long.valueOf(uid));
        user.setUsername("test");
        user.setUserStatus(UserStatus.NORMAL.getStatus());
        when(users.loadUserInfo(uid)).thenReturn(user);
    }

    @AfterEach
    public void cleanup() {
        SecurityContextHolder.clearContext();
        if (contextHolder != null) {
            if (previousContext == null) {
                contextHolder.remove();
            } else {
                contextHolder.set(previousContext);
            }
        }
        if (previousMdc == null) {
            MDC.clear();
        } else {
            MDC.setContextMap(previousMdc);
        }
        SecurityUserCache.remove(uid);
    }

    @Test
    public void validCookieBuildsPrincipalAndClearsContext() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        filter.doFilter(request(true), new MockHttpServletResponse(), (req, res) -> {
            calls.incrementAndGet();
            assertTrue(SecurityUtils.isAuthenticated());
            assertEquals(Long.valueOf(uid), SecurityUtils.getLoginId());
        });
        assertEquals(1, calls.get());
        assertNull(error.get());
        assertNull(SecurityUtils.getAuthentication());
    }

    @Test
    public void downstreamAuthenticationExceptionDoesNotRetryOpenRequest() throws Exception {
        when(resources.getResourceLevel(path, "GET")).thenReturn(RouterLevel.OPEN);
        AtomicInteger calls = new AtomicInteger();
        InsufficientAuthenticationException downstream = new InsufficientAuthenticationException("business");
        try {
            filter.doFilter(request(true), new MockHttpServletResponse(), (req, res) -> {
                calls.incrementAndGet();
                assertTrue(SecurityUtils.isAuthenticated());
                throw downstream;
            });
            fail("downstream exception must propagate");
        } catch (InsufficientAuthenticationException actual) {
            assertSame(downstream, actual);
        }
        assertEquals(1, calls.get());
        assertNull(error.get());
        assertNull(SecurityUtils.getAuthentication());
    }

    @Test
    public void invalidCookieOnOpenRequestContinuesAnonymouslyOnce() throws Exception {
        when(resources.getResourceLevel(path, "GET")).thenReturn(RouterLevel.OPEN);
        filter.setJwtDecoder(token -> { throw new JwtDecodingException("invalid"); });
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicInteger calls = new AtomicInteger();
        filter.doFilter(request(true), response, (req, res) -> {
            calls.incrementAndGet();
            assertFalse(SecurityUtils.isAuthenticated());
        });
        assertEquals(1, calls.get());
        assertEquals(TokenError.TE002.getLabel(), response.getHeader(JwtConstants.X_TOKEN_STATUS));
        assertNull(error.get());
    }

    @Test
    public void noCookieOnOpenRequestDoesNotSignalExpiredToken() throws Exception {
        when(resources.getResourceLevel(path, "GET")).thenReturn(RouterLevel.OPEN);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicInteger calls = new AtomicInteger();
        filter.doFilter(request(false), response, (req, res) -> calls.incrementAndGet());
        assertEquals(1, calls.get());
        assertNull(response.getHeader(JwtConstants.X_TOKEN_STATUS));
    }

    @Test
    public void missingCookieOnProtectedRequestReturnsTE001() throws Exception {
        assertRejected(request(false), TokenError.TE001);
    }

    @Test
    public void missingExpirationIsRejectedBeforeCacheAccess() throws Exception {
        filter.setJwtDecoder(token -> claims(null));
        assertRejected(request(true), TokenError.TE002);
        verifyNoInteractions(storage);
    }

    @Test
    public void mismatchedCachedUserIsRejected() throws Exception {
        when(storage.get(uid)).thenReturn(new TokenPayload("other", "test", new Date(), "ATK_test", "RTK_test"));
        assertRejected(request(true), TokenError.TE006);
    }

    @Test
    public void expiredAccessTokenKeepsRefreshableErrorCode() throws Exception {
        filter.setJwtDecoder(token -> claims(new Date(0)));
        assertRejected(request(true), TokenError.TE010);
    }

    @Test
    public void mismatchedAccessIdIsRejected() throws Exception {
        when(storage.get(uid)).thenReturn(new TokenPayload(uid, "test", new Date(), "ATK_other", "RTK_test"));
        assertRejected(request(true), TokenError.TE006);
    }

    @Test
    public void kickedOutSessionIsRejected() throws Exception {
        TokenPayload payload = new TokenPayload(uid, "test", new Date(), "ATK_test", "RTK_test");
        payload.setKickOut(true);
        when(storage.get(uid)).thenReturn(payload);
        assertRejected(request(true), TokenError.TE007);
    }

    @Test
    public void missingSessionReturnsTE009() throws Exception {
        when(storage.get(uid)).thenReturn(null);
        assertRejected(request(true), TokenError.TE009);
    }

    @Test
    public void resourceLookupFailureDoesNotAllowAnonymousRequest() throws Exception {
        when(resources.getResourceLevel(path, "GET")).thenThrow(new IllegalStateException("unavailable"));
        assertRejected(request(false), TokenError.TE099);
    }

    @Test
    public void unknownUserStatusIsRejected() throws Exception {
        SecurityUser user = new SecurityUser();
        user.setId(Long.valueOf(uid));
        user.setUsername("test");
        when(users.loadUserInfo(uid)).thenReturn(user);
        assertRejected(request(true), TokenError.TE005);
    }

    @Test
    public void expiredAccountIsRejected() throws Exception {
        SecurityUser user = spy(new SecurityUser());
        user.setId(Long.valueOf(uid));
        user.setUsername("test");
        user.setUserStatus(UserStatus.NORMAL.getStatus());
        doReturn(false).when(user).isAccountNonExpired();
        when(users.loadUserInfo(uid)).thenReturn(user);
        assertRejected(request(true), TokenError.TE005);
    }

    @Test
    public void detachedEmptyCacheMarkerIsStillEmpty() {
        String version = GlobalCache.getOrLoad("SECURITY:USER_VERSION", () -> "test-version", 1, TimeUnit.DAYS);
        GlobalCache.put("USER:" + version + ":" + uid, new SecurityUser(), 1, TimeUnit.MINUTES);
        assertNull(SecurityUserCache.get(uid));
        assertNull(SecurityUserCache.getOrLoad(uid, key -> {
            throw new AssertionError("cached empty user should not reload");
        }));
    }

    private JWTClaimsSet claims(Date expiration) {
        JWTClaimsSet.Builder builder = new JWTClaimsSet.Builder().subject(uid).jwtID("ATK_test");
        if (expiration != null) {
            builder.expirationTime(expiration);
        }
        return builder.build();
    }

    private MockHttpServletRequest request(boolean cookie) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        if (cookie) {
            request.setCookies(new Cookie(JwtConstants.ACCESS_TOKEN, "test-token"));
        }
        return request;
    }

    private void assertRejected(MockHttpServletRequest request, TokenError expected) throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, (req, res) -> fail("protected request must not execute"));
        assertEquals(401, response.getStatus());
        assertEquals(expected, error.get());
        assertNull(SecurityUtils.getAuthentication());
    }

    @Test
    void logoutUsesAuthenticatedSession() throws Exception {
        SecurityLogoutService service = org.mockito.Mockito.mock(SecurityLogoutService.class);
        LogoutHandlerImpl handler = new LogoutHandlerImpl();
        handler.setJwtCookieProperties(new JwtCookieProperties());
        handler.setClearUserLoginManager(service);
        MockHttpServletRequest request = request(true);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, (req, res) ->
                handler.logout(request, response, SecurityContextHolder.getContext().getAuthentication()));
        org.mockito.Mockito.verify(service).clearUserLoginInfo(uid, "RTK_test");
    }
}
