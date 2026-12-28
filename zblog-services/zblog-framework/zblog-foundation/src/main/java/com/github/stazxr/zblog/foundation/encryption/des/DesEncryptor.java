package com.github.stazxr.zblog.foundation.encryption.des;

import com.github.stazxr.zblog.foundation.encryption.DecryptException;
import com.github.stazxr.zblog.foundation.encryption.EncryptException;
import com.github.stazxr.zblog.foundation.encryption.EncryptionErrorCode;
import com.github.stazxr.zblog.foundation.encryption.Encryptor;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * 仅用于明确要求 DES 的场景
 * <p>
 * {@link com.github.stazxr.zblog.foundation.encryption.aes.AesGcmEncryptor}。
 * 密文格式为 Base64(版本字节 + 随机 IV + DES/CBC 密文 + HMAC-SHA256)。
 * 密钥由调用方提供和保管，不参与序列化。
 *
 * @author SunTao
 * @since 2024-07-28
 */
public final class DesEncryptor implements Encryptor {
    private static final long serialVersionUID = -554364823075839194L;

    private static final String TRANSFORMATION = "DES/CBC/PKCS5Padding";

    private static final String MAC_ALGORITHM = "HmacSHA256";

    private static final byte VERSION = 1;

    private static final int BLOCK_SIZE = 8;

    private static final int HEADER_SIZE = 1 + BLOCK_SIZE;

    private static final int TAG_SIZE = 32;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final transient SecretKeySpec encryptionKey;

    private final transient SecretKeySpec authenticationKey;

    /**
     * @param desKey 8 字节 DES 密钥
     * @param macKey 独立生成的 32 字节认证密钥
     */
    public DesEncryptor(byte[] desKey, byte[] macKey) {
        if (desKey == null || desKey.length != DESKeySpec.DES_KEY_LEN) {
            throw new IllegalArgumentException("DES 密钥必须为 8 字节");
        }
        if (macKey == null || macKey.length != TAG_SIZE) {
            throw new IllegalArgumentException("认证密钥必须为 32 字节");
        }

        try {
            // 使用 JCE 规范化奇偶校验位，再执行标准弱密钥检查。
            DESKeySpec desKeySpec = new DESKeySpec(desKey);
            byte[] normalized = SecretKeyFactory.getInstance("DES").generateSecret(desKeySpec).getEncoded();
            if (DESKeySpec.isWeak(normalized, 0)) {
                throw new IllegalArgumentException("不支持 DES 弱密钥");
            }

            encryptionKey = new SecretKeySpec(normalized, "DES");
            authenticationKey = new SecretKeySpec(macKey, MAC_ALGORITHM);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("初始化 DES 密钥失败", ex);
        }
    }

    /**
     * 使用独立的随机 IV 加密 UTF-8 文本，再对版本、IV 和密文进行认证。
     */
    @Override
    public String encrypt(String plainText) throws EncryptException {
        try {
            Objects.requireNonNull(plainText, "明文不能为空引用");
            byte[] iv = new byte[BLOCK_SIZE];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, encryptionKey, new IvParameterSpec(iv));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(UTF_8));
            ByteBuffer payload = ByteBuffer.allocate(HEADER_SIZE + encrypted.length + TAG_SIZE);
            payload.put(VERSION).put(iv).put(encrypted);
            payload.put(tag(payload.array(), payload.position()));
            return Base64.getEncoder().encodeToString(payload.array());
        } catch (GeneralSecurityException | RuntimeException ex) {
            throw new EncryptException(EncryptionErrorCode.SENCYA000, ex);
        }
    }

    /**
     * 先验证格式和认证标签，校验成功后才解密。
     */
    @Override
    public String decrypt(String cipherText) throws DecryptException {
        try {
            byte[] payload = Base64.getDecoder().decode(cipherText);
            int tagOffset = payload.length - TAG_SIZE;
            int length = tagOffset - HEADER_SIZE;
            if (length < BLOCK_SIZE || length % BLOCK_SIZE != 0 || payload[0] != VERSION
                    || !MessageDigest.isEqual(tag(payload, tagOffset),
                    Arrays.copyOfRange(payload, tagOffset, payload.length))) {
                throw new GeneralSecurityException("密文校验失败");
            }

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, encryptionKey, new IvParameterSpec(payload, 1, BLOCK_SIZE));
            return new String(cipher.doFinal(payload, HEADER_SIZE, length), UTF_8);
        } catch (GeneralSecurityException | RuntimeException ex) {
            throw new DecryptException(EncryptionErrorCode.SENCYA000, ex);
        }
    }

    private byte[] tag(byte[] payload, int length) throws GeneralSecurityException {
        Mac mac = Mac.getInstance(MAC_ALGORITHM);
        mac.init(authenticationKey);
        mac.update(payload, 0, length);
        return mac.doFinal();
    }
}
