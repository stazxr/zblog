package com.github.stazxr.zblog.foundation.encryption;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 状态码
 *
 * @author SunTao
 * @since 2024-07-28
 */
public enum StatusCode {
    /**
     * RSA 密钥对生成失败
     */
    ZENC001("RSA key pairs generation failed"),

    /**
     * RSA 加密失败
     */
    ZENC002("RSA encryption failed"),

    /**
     * RSA 解密失败
     */
    ZENC003("RSA decryption failed"),

    /**
     * 未找到对应的加解密器
     */
    ZENC004("Encryptor not found"),

    /**
     * 不支持的操作
     */
    ZENC006("Unsupported");

    private final String message;

    /**
     * 用于缓存状态码和错误信息的映射
     */
    private static final Map<String, String> CACHE_MAP;

    static {
        Map<String, String> messages = new HashMap<>();
        for (StatusCode status : values()) {
            messages.put(status.name(), status.message);
        }
        CACHE_MAP = Collections.unmodifiableMap(messages);
    }

    /**
     * 构造函数，初始化状态码及其对应的错误信息
     *
     * @param message 错误信息
     */
    StatusCode(String message) {
        this.message = message;
    }

    /**
     * 根据状态码获取对应的错误信息
     *
     * @param code 状态码
     * @return 状态码对应的错误信息，如果状态码不存在则返回null
     */
    public static String of(String code) {
        return CACHE_MAP.get(code);
    }
}

