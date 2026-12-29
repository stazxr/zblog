package com.github.stazxr.zblog.foundation.encryption.rsa;

import com.github.stazxr.zblog.foundation.encryption.rsa.RsaEncryptor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class RsaEncryptorTest {
    @Test
    public void testRsaEncryptor() {
        RsaEncryptor encryptor = new RsaEncryptor();
        String plainTest = "RSA加解密测试";
        String encrypt = encryptor.encrypt(plainTest);
        String decrypt = encryptor.decrypt(encrypt);
        Assertions.assertEquals(plainTest, decrypt);
    }
}
