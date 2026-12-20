package com.github.stazxr.zblog.foundation.encryption.secret;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;

/**
 * 系统主密钥管理器。
 *
 * <p>负责主密钥的生成、加载、持久化及合法性校验，
 * 支持 AUTO、ENV、FILE 三种加载模式。</p>
 *
 * @author SunTao
 * @since 2026-12-20
 */
public final class MasterKeyStore {
    /**
     * 主密钥加载模式
     */
    public enum Mode {
        /** 自动加载，优先使用环境变量，其次使用密钥文件 */
        AUTO,

        /** 从环境变量加载主密钥 */
        ENV,

        /** 从指定文件加载主密钥 */
        FILE
    }

    /**
     * 解析主密钥加载模式。
     *
     * @param value 模式配置值
     * @return 主密钥加载模式
     */
    public static Mode parseMode(String value) {
        try {
            return Mode.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("ZBLOG_MASTER_KEY_MODE 仅支持 AUTO、ENV、FILE");
        }
    }

    private MasterKeyStore() {
    }

    /**
     * 解码并校验主密钥。
     *
     * @param value Base64 编码的主密钥
     * @return 32 字节的原始密钥
     */
    public static byte[] decode(String value) {
        try {
            byte[] bytes = Base64.getDecoder().decode(value.trim());
            if (bytes.length == 32) {
                return bytes;
            }
        } catch (IllegalArgumentException ignored) {
            // 不回显密钥，避免敏感信息泄露
        }

        throw new IllegalStateException("主密钥必须是 32 字节的 Base64 编码");
    }

    /**
     * 加载系统主密钥。
     *
     * <p>仅允许 AUTO 模式在系统未初始化且密钥文件不存在时
     * 自动生成主密钥，防止历史加密数据无法解密。</p>
     *
     * @param mode        主密钥加载模式
     * @param env         环境变量中的主密钥
     * @param file        主密钥文件路径
     * @param initialized 系统是否已完成密钥相关初始化
     * @return 32 字节的原始密钥
     * @throws IOException 密钥文件读写异常
     */
    public static byte[] load(Mode mode, String env, String file, boolean initialized) throws IOException {
        // ENV 模式：必须通过环境变量提供主密钥
        if (mode == Mode.ENV) {
            if (env.trim().isEmpty()) {
                throw new IllegalStateException("ENV 模式必须设置 ZBLOG_MASTER_KEY");
            }
            return decode(env);
        }

        // AUTO 模式：优先使用环境变量中的主密钥
        if (mode == Mode.AUTO && !env.trim().isEmpty()) {
            return decode(env);
        }

        // FILE 模式：必须指定主密钥文件的绝对路径
        Path securiteFile = Paths.get(file);
        if (mode == Mode.FILE && (file.trim().isEmpty() || !securiteFile.isAbsolute())) {
            throw new IllegalStateException("FILE 模式必须设置 ZBLOG_MASTER_KEY_FILE 绝对路径");
        }

        // 未指定文件路径时，使用当前运行用户目录下的默认密钥文件
        Path defaultSecurityFile = Paths.get(System.getProperty("user.home"), ".zblog", "security", "master.key");
        Path path = (file.trim().isEmpty() ? defaultSecurityFile : securiteFile).toAbsolutePath().normalize();

        if (Files.notExists(path, LinkOption.NOFOLLOW_LINKS)) {
            // FILE 模式禁止自动生成主密钥
            if (mode == Mode.FILE) {
                throw new IllegalStateException("FILE 模式指定的主密钥文件不存在，禁止自动生成");
            }

            // 系统已初始化时禁止重新生成主密钥，避免历史密文无法解密
            if (initialized) {
                throw new IllegalStateException("主密钥缺失，请恢复原文件或设置 ZBLOG_MASTER_KEY");
            }

            // 创建密钥存储目录，并生成 256 位安全随机密钥
            Files.createDirectories(path.getParent());
            byte[] key = new byte[32];
            new SecureRandom().nextBytes(key);

            // 根据操作系统支持的权限模型限制密钥文件访问权限
            if (Files.getFileStore(path.getParent()).supportsFileAttributeView("posix")) {
                // POSIX 文件系统：仅允许文件所有者读写（600）
                Files.createFile(path, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
            } else {
                // ACL 文件系统：将访问权限授予文件所有者
                Files.createFile(path);
                AclFileAttributeView acl = Files.getFileAttributeView(path, AclFileAttributeView.class);
                if (acl == null) {
                    throw new IOException("无法限制密钥文件权限，请使用 ZBLOG_MASTER_KEY");
                }
                acl.setAcl(Collections.singletonList(
                    AclEntry.newBuilder()
                        .setType(AclEntryType.ALLOW)
                        .setPrincipal(acl.getOwner())
                        .setPermissions(EnumSet.allOf(AclEntryPermission.class))
                        .build()
                ));
            }

            // 将 Base64 编码后的主密钥同步写入文件
            Files.write(path, Base64.getEncoder().encode(key), StandardOpenOption.WRITE, StandardOpenOption.SYNC);
        }

        // 校验密钥文件类型及大小，拒绝最终路径为符号链接的文件
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) || Files.size(path) > 128) {
            throw new IOException("主密钥文件无效");
        }

        // 读取并校验主密钥
        return decode(new String(Files.readAllBytes(path), StandardCharsets.US_ASCII));
    }
}
