package com.github.stazxr.zblog.foundation.encryption.secret;

import com.github.stazxr.zblog.foundation.encryption.aes.AesGcmEncryptor;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * 系统敏感数据加解密服务。
 *
 * <p>基于系统主密钥，通过 HMAC-SHA256 按照不同业务用途，派生独立的子密钥，并使用 AES-GCM 对敏感数据进行加解密。</p>
 *
 * @author SunTao
 * @since 2026-12-20
 */
public final class SecretService {
    /**
     * 密文版本标识
     */
    public static final String PREFIX = "zb1:";

    /**
     * 系统主密钥，用于派生不同业务用途的子密钥
     */
    private final SecretKeySpec masterKey;

    /**
     * 初始化敏感数据加解密服务。
     *
     * @param key 32 字节的系统主密钥
     */
    public SecretService(byte[] key) {
        if (key.length != 32) {
            throw new IllegalArgumentException("主密钥长度错误");
        }
        masterKey = new SecretKeySpec(key, "HmacSHA256");
    }

    /**
     * 加密字符串，不使用附加认证上下文。
     *
     * @param purpose 密钥用途标识
     * @param value   待加密字符串
     * @return 带版本标识的密文
     */
    public String encrypt(String purpose, String value) {
        return seal(purpose, value.getBytes(UTF_8), null);
    }

    /**
     * 解密字符串，不使用附加认证上下文。
     *
     * @param purpose 密钥用途标识，必须与加密时一致
     * @param value   带版本标识的密文
     * @return 解密后的字符串
     */
    public String decrypt(String purpose, String value) {
        return new String(open(purpose, value, null), UTF_8);
    }

    /**
     * 加密字符串。
     *
     * @param purpose 密钥用途
     * @param value   待加密的明文
     * @param context 附加认证上下文
     * @return 加密后的密文
     */
    public String encrypt(String purpose, String value, String context) {
        return seal(purpose, value.getBytes(UTF_8), context);
    }

    /**
     * 解密字符串。
     *
     * @param purpose 密钥用途
     * @param value   待解密的密文
     * @param context 附加认证上下文
     * @return 解密后的明文
     */
    public String decrypt(String purpose, String value, String context) {
        return new String(open(purpose, value, context), UTF_8);
    }

    /**
     * 加密原始字节数据。
     *
     * @param purpose 密钥用途标识
     * @param data    待加密数据
     * @param context 附加认证上下文，可为空
     * @return 带版本标识的密文
     */
    public String seal(String purpose, byte[] data, String context) {
        return PREFIX + forPurpose(purpose).seal(data, context);
    }

    /**
     * 解密字节数据。
     *
     * @param purpose 密钥用途标识，必须与加密时一致
     * @param value   带版本标识的密文
     * @param context 附加认证上下文，必须与加密时一致
     * @return 解密后的原始字节数据
     */
    public byte[] open(String purpose, String value, String context) {
        // 校验密文版本，拒绝不支持的密文格式
        if (!value.startsWith(PREFIX)) {
            throw new IllegalStateException("密文版本不支持");
        }

        // 移除版本标识，使用对应业务子密钥进行解密
        return forPurpose(purpose).open(value.substring(PREFIX.length()), context);
    }

    /**
     * 根据业务用途派生独立的加密密钥。
     *
     * @param purpose 密钥用途标识
     * @return 对应业务用途的 AES-GCM 加解密器
     */
    private AesGcmEncryptor forPurpose(String purpose) {
        // 限制用途标识的字符范围及长度
        if (!purpose.matches("[a-z0-9.-]{1,64}")) {
            throw new IllegalArgumentException("密钥用途无效");
        }

        try {
            // 通过 HMAC-SHA256 派生 256 位业务子密钥，实现不同业务之间的密钥隔离
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(masterKey);
            return new AesGcmEncryptor(mac.doFinal(("zblog/zb1/" + purpose).getBytes(UTF_8)));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("密钥派生失败", ex);
        }
    }
}
