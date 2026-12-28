package com.github.stazxr.zblog.foundation.security;

import com.github.stazxr.zblog.foundation.security.jwt.JwtConstants;
import com.github.stazxr.zblog.foundation.security.jwt.JwtTokenRenewalService;
import com.github.stazxr.zblog.foundation.security.jwt.autoconfigure.properties.JwtProperties;
import com.github.stazxr.zblog.foundation.security.jwt.exception.JwtException;
import com.github.stazxr.zblog.foundation.security.jwt.storage.JwtTokenStorage;
import com.github.stazxr.zblog.foundation.security.jwt.storage.TokenPayload;
import com.nimbusds.jwt.JWTClaimsSet;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.fail;

public class JwtTokenRenewalServiceTest {
    @Test
    public void rejectDisabledRenewal() {
        JwtProperties properties = new JwtProperties();
        reject(new JwtTokenRenewalService(properties, token -> {
            throw new AssertionError("disabled renewal must not decode");
        }, null, null), "127.0.0.1");
    }

    @Test
    public void rejectExpiredOrMissingExpiration() {
        reject(service(claims("r1", new Date(0)), null), "127.0.0.1");
        reject(service(claims("r1", null), null), "127.0.0.1");
    }

    @Test
    public void rejectIpMismatch() {
        reject(service(claims("r1", future()), null), "127.0.0.2");
    }

    @Test
    public void rejectMissingSessionWrongTokenAndKickout() {
        JWTClaimsSet claims = claims("r1", future());
        reject(service(claims, null), "127.0.0.1");
        TokenPayload other = new TokenPayload("u1", "test", new Date(), "a1", "r2");
        reject(service(claims, other), "127.0.0.1");
        TokenPayload kicked = new TokenPayload("u1", "test", new Date(), "a1", "r1");
        kicked.setKickOut(true);
        reject(service(claims, kicked), "127.0.0.1");
    }

    private JwtTokenRenewalService service(JWTClaimsSet claims, TokenPayload payload) {
        JwtProperties properties = new JwtProperties();
        properties.setAllowedRenewToken(true);
        JwtTokenStorage storage = (JwtTokenStorage) Proxy.newProxyInstance(
            JwtTokenStorage.class.getClassLoader(), new Class<?>[]{JwtTokenStorage.class},
            (proxy, method, args) -> {
                if ("get".equals(method.getName())) {
                    return payload;
                }
                throw new AssertionError("invalid renewal must not update the session");
            });
        return new JwtTokenRenewalService(properties, token -> claims, null, storage);
    }

    private JWTClaimsSet claims(String refreshId, Date expiration) {
        JWTClaimsSet.Builder builder = new JWTClaimsSet.Builder()
            .subject("u1").jwtID(refreshId).claim(JwtConstants.LOGIN_IP_KEY, "127.0.0.1");
        if (expiration != null) {
            builder.expirationTime(expiration);
        }
        return builder.build();
    }

    private Date future() {
        return new Date(System.currentTimeMillis() + 60000);
    }

    private void reject(JwtTokenRenewalService service, String ip) {
        try {
            service.renewAccessToken("refresh-token", ip);
            fail("invalid renewal must be rejected");
        } catch (JwtException expected) {
            // expected
        }
    }
}
