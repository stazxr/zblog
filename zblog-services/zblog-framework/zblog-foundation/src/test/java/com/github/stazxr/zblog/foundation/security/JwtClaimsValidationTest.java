package com.github.stazxr.zblog.foundation.security;

import com.github.stazxr.zblog.foundation.security.jwt.autoconfigure.properties.JwtProperties;
import com.github.stazxr.zblog.foundation.security.jwt.decoder.JwtDecodingException;
import com.github.stazxr.zblog.foundation.security.jwt.decoder.NimbusJwsDecoder;
import com.github.stazxr.zblog.foundation.security.jwt.encoder.NimbusJwsEncoder;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class JwtClaimsValidationTest {
    private static NimbusJwsEncoder encoder;
    private static NimbusJwsDecoder decoder;
    private static ImmutableJWKSet<SecurityContext> source;

    @BeforeAll
    public static void initialize() throws Exception {
        RSAKey key = new RSAKeyGenerator(2048).keyID("test-key").generate();
        source = new ImmutableJWKSet<>(new JWKSet(key));
        encoder = new NimbusJwsEncoder(source);
        JwtProperties.Claims expected = new JwtProperties.Claims();
        expected.setIssuer("zblog");
        expected.setAudience("admin");
        decoder = new NimbusJwsDecoder(source, expected);
    }

    @Test
    public void acceptsMatchingIssuerAndAudience() {
        assertEquals("1", decoder.decode(sign(base().issuer("zblog").audience("admin"))).getSubject());
        assertEquals("1", decoder.decode(sign(base().issuer("zblog").audience(Arrays.asList("portal", "admin")))).getSubject());
    }

    @Test
    public void rejectsMissingOrWrongIssuer() {
        assertThrows(JwtDecodingException.class, () -> decoder.decode(sign(base().audience("admin"))));
        assertThrows(JwtDecodingException.class, () -> decoder.decode(sign(base().issuer("other").audience("admin"))));
    }

    @Test
    public void rejectsMissingOrWrongAudience() {
        assertThrows(JwtDecodingException.class, () -> decoder.decode(sign(base().issuer("zblog"))));
        assertThrows(JwtDecodingException.class, () -> decoder.decode(sign(base().issuer("zblog").audience("other"))));
    }

    @Test
    public void expirationRemainsOwnedByAuthenticationAndRenewal() {
        JWTClaimsSet decoded = decoder.decode(sign(base().issuer("zblog").audience("admin").expirationTime(new Date(0))));
        assertEquals(new Date(0), decoded.getExpirationTime());
    }

    @Test
    public void strictDecoderRejectsEmptyConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new NimbusJwsDecoder(source, new JwtProperties.Claims()));
    }

    @Test
    public void malformedTokenDoesNotRetainParserException() {
        JwtDecodingException ex = assertThrows(JwtDecodingException.class, () -> decoder.decode("invalid-test-token"));
        assertNull(ex.getCause());
        assertFalse(ex.getMessage().contains("invalid-test-token"));
    }

    private JWTClaimsSet.Builder base() {
        return new JWTClaimsSet.Builder().subject("1").jwtID("test");
    }

    private String sign(JWTClaimsSet.Builder claims) {
        return encoder.encode(JWSAlgorithm.RS256, claims.build());
    }
}
