package com.github.stazxr.zblog.foundation.encryption.util;

import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5 摘要工具，统一返回 32 位小写十六进制字符串。
 *
 * @author SunTao
 * @since 2021-01-25
 */
public final class Md5Utils {
    private static final int BUFFER_SIZE = 8192;

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private Md5Utils() {
    }

    /**
     * 按 UTF-8 编码计算文本摘要。
     *
     * @param text 字符串
     * @return 32 位小写十六进制 MD5 摘要
     */
    public static String md5(String text) {
        return md5(text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 直接计算原始字节摘要。
     *
     * @param bytes 字节数组
     * @return 32 位小写十六进制 MD5 摘要
     */
    public static String md5(byte[] bytes) {
        return toHex(newDigest().digest(bytes));
    }

    /**
     * 从当前位置分块读取到流末尾，输入流由调用方关闭。
     *
     * @param inputStream 字节输入流
     * @return 32 位小写十六进制 MD5 摘要
     * @throws UncheckedIOException 读取失败
     */
    public static String md5(InputStream inputStream) {
        MessageDigest digest = newDigest();
        byte[] buffer = new byte[BUFFER_SIZE];
        try {
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, length);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("读取 MD5 摘要数据失败", ex);
        }
        return toHex(digest.digest());
    }

    /**
     * 从输入流当前位置复制到流末尾，同时计算所复制数据的 MD5 摘要。
     * 复制完成后刷新输出流，输入流和输出流均由调用方关闭。
     *
     * @param inputStream 字节输入流
     * @param outputStream 字节输出流
     * @return 32 位小写十六进制 MD5 摘要
     * @throws UncheckedIOException 读取或写入失败
     */
    public static String copyAndDigest(InputStream inputStream, OutputStream outputStream) {
        MessageDigest digest = newDigest();
        try {
            StreamUtils.copy(new DigestInputStream(inputStream, digest), outputStream);
        } catch (IOException ex) {
            throw new UncheckedIOException("复制数据并计算 MD5 摘要失败", ex);
        }
        return toHex(digest.digest());
    }

    /**
     * 将已计算的摘要转换为小写十六进制字符串，保留前导零。
     *
     * @param bytes 摘要字节数组
     * @return 十六进制字符串
     */
    private static String toHex(byte[] bytes) {
        char[] chars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            chars[i * 2] = HEX[v >>> 4];
            chars[i * 2 + 1] = HEX[v & 0x0F];
        }
        return new String(chars);
    }

    /**
     * 为每次计算创建独立的摘要实例。
     *
     * @return MD5 摘要实例
     * @throws IllegalStateException 当前运行环境不支持 MD5
     */
    private static MessageDigest newDigest() {
        try {
            return MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("当前运行环境不支持 MD5", ex);
        }
    }
}
