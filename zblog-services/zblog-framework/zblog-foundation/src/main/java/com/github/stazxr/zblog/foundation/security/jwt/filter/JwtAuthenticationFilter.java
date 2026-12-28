package com.github.stazxr.zblog.foundation.security.jwt.filter;

import com.github.stazxr.zblog.foundation.context.Context;
import com.github.stazxr.zblog.foundation.context.constant.TagConstants;
import com.github.stazxr.zblog.foundation.context.entity.ContextTag;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.security.authz.metadata.SecurityResourceService;
import com.github.stazxr.zblog.foundation.security.cache.SecurityUserCache;
import com.github.stazxr.zblog.foundation.security.core.SecurityUser;
import com.github.stazxr.zblog.foundation.security.core.TokenError;
import com.github.stazxr.zblog.foundation.security.core.UserStatus;
import com.github.stazxr.zblog.foundation.security.jwt.JwtConstants;
import com.github.stazxr.zblog.foundation.security.jwt.autoconfigure.properties.JwtProperties;
import com.github.stazxr.zblog.foundation.security.jwt.decoder.JwtDecoder;
import com.github.stazxr.zblog.foundation.security.jwt.decoder.JwtDecodingException;
import com.github.stazxr.zblog.foundation.security.jwt.exception.JwtAuthenticationException;
import com.github.stazxr.zblog.foundation.security.jwt.storage.JwtTokenStorage;
import com.github.stazxr.zblog.foundation.security.jwt.storage.TokenPayload;
import com.github.stazxr.zblog.foundation.security.service.SecurityUserService;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.net.IpUtils;
import com.nimbusds.jwt.JWTClaimsSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

/**
 * jwt认证拦截器
 *
 * @author SunTao
 * @since 2022-01-29
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private static final String ERROR_PREFIX = "Token 认证异常: ";

    private JwtDecoder jwtDecoder;

    private JwtTokenStorage jwtTokenStorage;

    private JwtProperties jwtProperties;

    private SecurityUserService securityUserService;

    private SecurityResourceService securityResourceService;

    private AuthenticationEntryPoint authenticationEntryPoint;

    private String errorPath;

    private String loginPath;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response, @NonNull FilterChain chain) throws IOException, ServletException {
        // 白名单
        String requestURI = request.getRequestURI();
        if (requestURI.equals(loginPath) || requestURI.equals(errorPath) || !requestURI.startsWith("/api/")) {
            chain.doFilter(request, response);
            return;
        }

        // 只处理本过滤器产生的认证异常，不能捕获下游业务异常后再次执行请求链。
        String jwtToken = getTokenFromCookie(request);
        try {
            JwtAuthenticationException failure = null;
            if (StringUtils.isNotBlank(jwtToken)) {
                try {
                    authenticationTokenHandle(jwtToken, request);
                } catch (JwtAuthenticationException ex) {
                    failure = ex;
                }
            }

            if (failure != null || StringUtils.isBlank(jwtToken)) {
                // 认证失败后，开放接口只能以匿名身份继续执行。
                SecurityContextHolder.clearContext();
                boolean isOpenApi;
                try {
                    isOpenApi = isOpenResource(request);
                } catch (Exception ex) {
                    authenticationEntryPoint.commence(request, response, new JwtAuthenticationException(TokenError.TE099, ex));
                    return;
                }

                if (!isOpenApi) {
                    authenticationEntryPoint.commence(request, response,
                            failure == null ? new JwtAuthenticationException(TokenError.TE001) : failure);
                    return;
                }

                // 无令牌访问开放接口属于正常行为，不返回令牌失效标记。
                if (failure != null) {
                    response.setHeader(JwtConstants.X_TOKEN_STATUS, failure.getTokenError().getLabel());
                    request.setAttribute(JwtConstants.__TOKEN_ERROR, failure);
                }
            }

            chain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /** 从 Cookie 中获取 jwt token */
    private String getTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                String name = cookie.getName();
                String value = cookie.getValue();
                if (JwtConstants.ACCESS_TOKEN.equals(name) && StringUtils.isNotBlank(value)) {
                    return value;
                }
            }
        }
        return null;
    }

    /** 判断接口是否是开放接口 */
    private boolean isOpenResource(HttpServletRequest request) {
        int resourceLevel = securityResourceService.getResourceLevel(request.getRequestURI(), request.getMethod());
        request.setAttribute(JwtConstants.__RESOURCE_LEVEL, resourceLevel);
        return RouterLevel.OPEN == resourceLevel;
    }

    private void authenticationTokenHandle(String accessToken, HttpServletRequest request) throws AuthenticationException {
        try {
            // 解码 token 获取 JWTClaimsSet 对象
            Date requestTime = new Date();
            JWTClaimsSet claimsSet = jwtDecoder.decode(accessToken);

            // 必需声明缺失时拒绝认证，避免空值进入会话存储。
            if (claimsSet == null || StringUtils.isBlank(claimsSet.getSubject())
                    || StringUtils.isBlank(claimsSet.getJWTID()) || claimsSet.getExpirationTime() == null) {
                throw new JwtAuthenticationException(TokenError.TE002);
            }

            // 检查 token 缓存信息
            String userId = claimsSet.getSubject();
            request.setAttribute(JwtConstants.__WEAK_USER_ID, userId);
            TokenPayload tokenPayload = jwtTokenStorage.get(userId);
            if (tokenPayload == null) {
                throw new JwtAuthenticationException(TokenError.TE009);
            }
            if (!userId.equals(tokenPayload.getUserId())) {
                throw new JwtAuthenticationException(TokenError.TE006);
            }

            // 检查 access token 信息
            checkAccessToken(request, tokenPayload, claimsSet, requestTime);

            // 获取用户信息
            SecurityUser loginUser = loadUserFromClaimSet(userId);

            // 设置 Authentication 上下文
            setContextAuthentication(request, loginUser);
            request.setAttribute(JwtConstants.SESSION_ATTRIBUTE, tokenPayload.getSessionId());

            // 更新 access token 访问时间
            updateLastAccessTime(tokenPayload, requestTime);
        } catch (JwtAuthenticationException ex) {
            throw ex;
        } catch (JwtDecodingException ex) {
            throw new JwtAuthenticationException(TokenError.TE002, ex);
        } catch (Exception ex) {
            throw new JwtAuthenticationException(TokenError.TE099, ex);
        }
    }

    protected SecurityUser loadUserFromClaimSet(String userId) {
        try {
            if (StringUtils.isNotBlank(userId)) {
                SecurityUser user = SecurityUserCache.getOrLoad(userId, securityUserService::loadUserInfo);
                if (user != null && user.getId() != null && user.getId() > 0 && userId.equals(user.getId().toString())
                        && StringUtils.isNotBlank(user.getUsername())) {
                    if (UserStatus.FORBID.getStatus().equals(user.getUserStatus())) {
                        throw new JwtAuthenticationException(TokenError.TE003);
                    }
                    if (UserStatus.LOCKED.getStatus().equals(user.getUserStatus())) {
                        throw new JwtAuthenticationException(TokenError.TE004);
                    }
                    if (!UserStatus.NORMAL.getStatus().equals(user.getUserStatus()) || !user.isAccountNonExpired()) {
                        throw new JwtAuthenticationException(TokenError.TE005);
                    }
                    return user;
                }
            }
        } catch (JwtAuthenticationException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("{} 用户信息查询失败: {}", ERROR_PREFIX, userId, ex);
        }

        throw new JwtAuthenticationException(TokenError.TE005);
    }

    private void checkAccessToken(HttpServletRequest request, TokenPayload tokenPayload, JWTClaimsSet claimsSet, Date requestTime) {
        // 校验过期
        if (!requestTime.before(claimsSet.getExpirationTime())) {
            throw new JwtAuthenticationException(TokenError.TE010);
        }
        // 校验越权
        if (!claimsSet.getJWTID().equals(tokenPayload.getAccessTokenId())) {
            throw new JwtAuthenticationException(TokenError.TE006);
        }
        // 校验踢人
        if (tokenPayload.isKickOut()) {
            throw new JwtAuthenticationException(TokenError.TE007);
        }
        // 校验访问IP
        checkLoginIp(request, claimsSet);
    }

    private void checkLoginIp(HttpServletRequest request, JWTClaimsSet claimsSet) {
        if (jwtProperties.isCheckIpChange()) {
            try {
                String loginIp = claimsSet.getStringClaim(JwtConstants.LOGIN_IP_KEY);
                String requestIp = IpUtils.getTrustedIp(request);
                if (StringUtils.isNotBlank(loginIp) && loginIp.equals(requestIp)) {
                    return;
                }
                log.error("{} 用户 [{}] IP发生变化 {} >>> {}", ERROR_PREFIX, claimsSet.getSubject(), loginIp, requestIp);
            } catch (Exception ex) {
                log.error("{} 用户 [{}] IP检查异常", ERROR_PREFIX, claimsSet.getSubject(), ex);
            }

            throw new JwtAuthenticationException(TokenError.TE008);
        }
    }

    private void updateLastAccessTime(TokenPayload tokenPayload, Date requestTime) {
        try {
            jwtTokenStorage.updateAccessTime(tokenPayload, requestTime);
        } catch (RuntimeException ex) {
            log.warn("更新会话访问时间失败，用户ID: {}", tokenPayload.getUserId(), ex);
        }
    }

    private void setContextAuthentication(HttpServletRequest request, SecurityUser user) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        Context.put(new ContextTag(TagConstants.LOGIN_ID_TAG, String.valueOf(user.getId())));
        org.slf4j.MDC.put("authenticatedAt", String.valueOf(System.currentTimeMillis()));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
    }

    public void setJwtDecoder(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    public void setJwtTokenStorage(JwtTokenStorage jwtTokenStorage) {
        this.jwtTokenStorage = jwtTokenStorage;
    }

    public void setJwtProperties(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    public void setSecurityUserService(SecurityUserService securityUserService) {
        this.securityUserService = securityUserService;
    }

    public void setSecurityResourceService(SecurityResourceService securityResourceService) {
        this.securityResourceService = securityResourceService;
    }

    public void setAuthenticationEntryPoint(AuthenticationEntryPoint authenticationEntryPoint) {
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    public void setErrorPath(String errorPath) {
        this.errorPath = errorPath;
    }

    public void setLoginPath(String loginPath) {
        this.loginPath = loginPath;
    }
}
