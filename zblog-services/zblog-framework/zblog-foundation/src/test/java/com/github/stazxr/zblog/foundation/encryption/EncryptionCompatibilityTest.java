package com.github.stazxr.zblog.foundation.encryption;

import org.junit.jupiter.api.Test;
import com.github.stazxr.zblog.foundation.encryption.util.Md5Utils;
import com.github.stazxr.zblog.foundation.encryption.util.RsaUtils;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class EncryptionCompatibilityTest {
    @Test
    void retainsCodesAndFileDigest() {
        assertNotNull(StatusCode.of("ZENC001"));
        assertNull(StatusCode.of("unknown"));
        byte[] bytes = "测试".getBytes(StandardCharsets.UTF_8);
        assertEquals(Md5Utils.md5(bytes), Md5Utils.md5(new ByteArrayInputStream(bytes)));
    }

    @Test
    void roundTripsUtf8() throws Exception {
        RsaUtils.RsaKeyPair pair = RsaUtils.generateKeyPair();
        String cipher = RsaUtils.encryptByPublicKey(pair.getPublicKey(), "小隅🐈");
        assertEquals("小隅🐈", RsaUtils.decryptByPrivateKey(pair.getPrivateKey(), cipher));
    }
}
