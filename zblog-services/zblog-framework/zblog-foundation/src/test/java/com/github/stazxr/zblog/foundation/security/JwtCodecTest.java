package com.github.stazxr.zblog.foundation.security;

import com.github.stazxr.zblog.foundation.security.jwt.decoder.NimbusJwsDecoder;
import com.github.stazxr.zblog.foundation.security.jwt.encoder.NimbusJwsEncoder;
import com.github.stazxr.zblog.foundation.security.jwt.exception.JwtException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jwt.JWTClaimsSet;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class JwtCodecTest {
    @Test
    public void selectsVerificationKeyByKid() throws Exception {
        RSAKey first = new RSAKeyGenerator(2048).keyID("first").generate();
        RSAKey second = new RSAKeyGenerator(2048).keyID("second").generate();
        NimbusJwsEncoder encoder = new NimbusJwsEncoder(new ImmutableJWKSet<>(new JWKSet(first)));
        NimbusJwsDecoder decoder = new NimbusJwsDecoder(new ImmutableJWKSet<>(new JWKSet(Arrays.asList(first.toPublicJWK(), second.toPublicJWK()))));
        String token = encoder.encode(JWSAlgorithm.RS256, new JWTClaimsSet.Builder().subject("user").build());
        assertEquals("user", decoder.decode(token).getSubject());
    }

    @Test
    public void rejectsUnsupportedSigningAlgorithm() throws Exception {
        RSAKey key = new RSAKeyGenerator(2048).keyID("first").generate();
        assertThrows(JwtException.class, () -> new NimbusJwsEncoder(new ImmutableJWKSet<>(new JWKSet(key)))
            .encode(JWSAlgorithm.RS512, new JWTClaimsSet.Builder().subject("user").build()));
    }
}
