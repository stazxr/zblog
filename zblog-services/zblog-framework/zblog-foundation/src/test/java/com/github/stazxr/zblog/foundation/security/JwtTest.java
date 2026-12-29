package com.github.stazxr.zblog.foundation.security;

import com.nimbusds.jose.JWSAlgorithm;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("manual")
@Disabled("历史手工示例，运行前检查本机环境和文件路径")
public class JwtTest {
    @Test
    public void testJWSAlgorithm() {
        JWSAlgorithm jwsAlgorithm = new JWSAlgorithm("HS256");
        System.out.println(jwsAlgorithm);
    }
}
