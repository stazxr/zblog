package com.github.stazxr.zblog.foundation.encryption.aes;

import com.github.stazxr.zblog.foundation.encryption.DecryptException;
import com.github.stazxr.zblog.foundation.encryption.EncryptionErrorCode;
import com.github.stazxr.zblog.foundation.encryption.Encryptor;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * 12 字节随机 IV + 密文 + 128 位认证标签。密钥不参与序列化
 *
 * @author SunTao
 * @since 2026-12-20
 */
public final class AesGcmEncryptor implements Encryptor {
    private static final long serialVersionUID = 8249650210071259993L;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final transient SecretKeySpec key;

    public AesGcmEncryptor(byte[] bytes) {
        if (bytes.length != 32) {
            throw new IllegalArgumentException("AES 密钥应为 32 字节");
        }
        key = new SecretKeySpec(bytes, "AES");
    }

    private Cipher cipher(int mode, byte[] iv, String context) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, key, new GCMParameterSpec(128, iv));
        if (context != null) {
            cipher.updateAAD(context.getBytes(UTF_8));
        }
        return cipher;
    }

    public String seal(byte[] data, String context) {
        try {
            byte[] iv = new byte[12];
            RANDOM.nextBytes(iv);
            byte[] encrypted = cipher(Cipher.ENCRYPT_MODE, iv, context).doFinal(data);
            return Base64.getEncoder().encodeToString(ByteBuffer.allocate(iv.length + encrypted.length)
                    .put(iv).put(encrypted).array());
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("数据加密失败", ex);
        }
    }

    public byte[] open(String data, String context) {
        try {
            byte[] bytes = Base64.getDecoder().decode(data);
            if (bytes.length < 28) {
                throw new IllegalArgumentException();
            }
            byte[] iv = new byte[12];
            System.arraycopy(bytes, 0, iv, 0, 12);
            return cipher(Cipher.DECRYPT_MODE, iv, context).doFinal(bytes, 12, bytes.length - 12);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException("密文校验失败，请核对密钥及数据");
        }
    }

    @Override
    public String encrypt(String text) {
        try {
            return seal(text.getBytes(UTF_8), null);
        } catch (Exception e) {
            throw new DecryptException(EncryptionErrorCode.SENCYA000, e);
        }
    }

    @Override
    public String decrypt(String data) {
        try {
            return new String(open(data, null), UTF_8);
        } catch (Exception e) {
            throw new DecryptException(EncryptionErrorCode.SENCYA000, e);
        }
    }
}
