package com.github.stazxr.zblog.foundation.encryption.des;

import com.github.stazxr.zblog.foundation.encryption.DecryptException;
import com.github.stazxr.zblog.foundation.encryption.EncryptException;
import org.junit.jupiter.api.Test;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

/** 校验 DES 封装与标准 JCE 的互操作性及异常约定。 */
class DesEncryptorTest {
    private final byte[] key = {1, 35, 69, 103, -119, -85, -51, -17};
    private final byte[] macKey = new byte[32];
    private final DesEncryptor encryptor;

    DesEncryptorTest() {
        new SecureRandom().nextBytes(macKey);
        encryptor = new DesEncryptor(key, macKey);
    }

    @Test
    void roundTripsWithRandomIvAcrossInstances() {
        DesEncryptor reader = new DesEncryptor(key, macKey);
        for (String text : new String[]{"", "12345678", "小隅🐈\n第二行", "  abc  "}) {
            String encoded = encryptor.encrypt(text);
            assertNotEquals(encoded, encryptor.encrypt(text));
            assertEquals(text, reader.decrypt(encoded));
        }
    }

    @Test
    void standardJceCanReadEnvelope() throws Exception {
        byte[] data = Base64.getDecoder().decode(encryptor.encrypt("中文"));
        assertEquals(1, data[0]);
        int end = data.length - 32;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(macKey, "HmacSHA256"));
        assertArrayEquals(mac.doFinal(Arrays.copyOf(data, end)), Arrays.copyOfRange(data, end, data.length));
        Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "DES"), new IvParameterSpec(data, 1, 8));
        assertArrayEquals("中文".getBytes(UTF_8), cipher.doFinal(data, 9, end - 9));
    }

    @Test
    void rejectsInvalidDataAndWrongAuthenticationKey() {
        String encoded = encryptor.encrypt("测试");
        DesEncryptor other = new DesEncryptor(key, new byte[32]);
        assertThrows(DecryptException.class, () -> other.decrypt(encoded));
        for (int offset : new int[]{0, 1, 9, 17}) {
            byte[] data = Base64.getDecoder().decode(encoded);
            data[offset] ^= 1;
            assertThrows(DecryptException.class, () -> encryptor.decrypt(Base64.getEncoder().encodeToString(data)));
        }
        for (String invalid : new String[]{null, "", "!", "AA=="}) {
            assertThrows(DecryptException.class, () -> encryptor.decrypt(invalid));
        }
        assertThrows(EncryptException.class, () -> encryptor.encrypt(null));
    }

    @Test
    void validatesKeysAtConstruction() {
        assertThrows(IllegalArgumentException.class, () -> new DesEncryptor(new byte[7], macKey));
        assertThrows(IllegalArgumentException.class, () -> new DesEncryptor(new byte[8], macKey));
        assertThrows(IllegalArgumentException.class, () -> new DesEncryptor(key, new byte[31]));
    }
}
