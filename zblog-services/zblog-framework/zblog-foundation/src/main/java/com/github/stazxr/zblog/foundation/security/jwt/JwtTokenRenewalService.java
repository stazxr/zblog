package com.github.stazxr.zblog.foundation.security.jwt;

import com.github.stazxr.zblog.foundation.security.jwt.autoconfigure.properties.JwtProperties;
import com.github.stazxr.zblog.foundation.security.jwt.decoder.JwtDecoder;
import com.github.stazxr.zblog.foundation.security.jwt.exception.JwtException;
import com.github.stazxr.zblog.foundation.security.jwt.storage.JwtTokenStorage;
import com.github.stazxr.zblog.foundation.security.jwt.storage.TokenPayload;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.nimbusds.jwt.JWTClaimsSet;

import java.text.ParseException;
import java.util.Date;
import java.util.Objects;

/**
 * JWT 续签服务。验证刷新令牌，生成访问令牌并条件提交会话更新。
 * 不处理 HTTP 响应、业务用户状态或刷新令牌轮换。
 */
public class JwtTokenRenewalService {
    private final JwtProperties jwtProperties;
    private final JwtDecoder jwtDecoder;
    private final JwtTokenGenerator jwtTokenGenerator;
    private final JwtTokenStorage jwtTokenStorage;

    public JwtTokenRenewalService(JwtProperties jwtProperties, JwtDecoder jwtDecoder,
                                  JwtTokenGenerator jwtTokenGenerator, JwtTokenStorage jwtTokenStorage) {
        this.jwtProperties = jwtProperties;
        this.jwtDecoder = jwtDecoder;
        this.jwtTokenGenerator = jwtTokenGenerator;
        this.jwtTokenStorage = jwtTokenStorage;
    }

    /**
     * 使用刷新令牌续签访问令牌，不延长刷新令牌及服务端会话的有效期。
     *
     * @param refreshToken 客户端提供的完整刷新令牌
     * @param requestIp 服务端解析的当前请求IP
     * @return 新的访问令牌（仅在会话更新成功后返回）
     * @throws JwtException 令牌或会话校验失败
     */
    public String renewAccessToken(String refreshToken, String requestIp) {
        if (!jwtProperties.isAllowedRenewToken() || jwtProperties.getAccessTokenTtl() <= 0) {
            throw new JwtException("令牌续签未启用或配置无效");
        }
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            throw new JwtException("缺少刷新令牌");
        }
        JWTClaimsSet claims = jwtDecoder.decode(refreshToken);
        Date renewTime = new Date();
        Date expirationTime = claims.getExpirationTime();
        String uid = claims.getSubject();
        String refreshTokenId = claims.getJWTID();
        if (expirationTime == null || !renewTime.before(expirationTime)
                || uid == null || uid.trim().isEmpty() || refreshTokenId == null || refreshTokenId.trim().isEmpty()) {
            throw new JwtException("刷新令牌无效或已过期");
        }
        String loginIp;
        try {
            loginIp = claims.getStringClaim(JwtConstants.LOGIN_IP_KEY);
        } catch (ParseException ex) {
            throw new JwtException("刷新令牌登录IP无效");
        }
        if (jwtProperties.isCheckIpChange() && (loginIp == null || loginIp.trim().isEmpty() || !Objects.equals(loginIp, requestIp))) {
            throw new JwtException("登录IP发生变化");
        }
        TokenPayload current = jwtTokenStorage.get(uid);
        if (current == null || current.isKickOut() || !uid.equals(current.getUserId())
                || !refreshTokenId.equals(current.getRefreshTokenId()) || current.getAccessTokenId() == null) {
            throw new JwtException("刷新令牌与当前会话不匹配");
        }
        String accessTokenId = "ATK_" + SequenceUtils.getId();
        String accessToken = jwtTokenGenerator.encodeAccessToken(renewTime, accessTokenId, uid, loginIp);
        if (!new Date().before(expirationTime)
                || !jwtTokenStorage.renewAccessToken(uid, refreshTokenId, current.getAccessTokenId(), accessTokenId, renewTime, expirationTime)) {
            throw new JwtException("会话已过期或发生变化");
        }
        return accessToken;
    }
}
