package com.github.stazxr.zblog.foundation.props.datasource;

import com.github.stazxr.zblog.foundation.encryption.Encryptor;
import com.github.stazxr.zblog.foundation.encryption.EncryptorContext;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.io.ObjectStreamUtils;
import com.github.stazxr.zblog.util.io.ResourceLoader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.io.File;
import java.util.Properties;

/**
 * 参数配置数据源，扩展自 {@link DriverManagerDataSource}，提供支持加密密码的功能。
 *
 * @author SunTao
 * @since 2024-07-25
 */
@Slf4j
public class PropsDriverManagerDataSource extends DriverManagerDataSource {
    private String encryptorFile = null;

    private String encryptorKey = null;

    /**
     * 构造函数，根据提供的配置初始化数据源。
     *
     * @param config 包含数据库连接和加密相关配置的 {@link Properties} 对象
     */
    public PropsDriverManagerDataSource(Properties config) {
        this.setDriverClassName(config.getProperty("zblog.props.db-driver"));
        this.setUrl(config.getProperty("zblog.props.db-url"));
        Properties options = new Properties();
        options.setProperty("connectTimeout", String.valueOf(timeout(config, "connect-timeout-ms", 5000)));
        options.setProperty("socketTimeout", String.valueOf(timeout(config, "socket-timeout-ms", 15000)));
        setConnectionProperties(options);
        this.setUsername(config.getProperty("zblog.props.db-user"));
        this.setEncryptorFile(config.getProperty("zblog.props.encryptor-file"));
        this.setEncryptorKey(config.getProperty("zblog.props.encryptor-key"));
        this.setPassword(config.getProperty("zblog.props.db-pass"));
    }

    /**
     * 重写 {@link DriverManagerDataSource#setPassword(String)} 方法，以在设置密码之前进行解密。
     * <p>
     * 如果配置了加密器文件和密钥，将对提供的密码进行解密，然后设置解密后的密码。
     * </p>
     *
     * @param password 加密后的数据库密码
     */
    @Override
    public void setPassword(String password) {
        super.setPassword(decodePassword(password));
    }

    /**
     * 解密密码的方法。
     * <p>
     * 如果设置了加密器文件和密钥，将读取加密器实例并使用它解密密码。
     * </p>
     *
     * @param password 加密的密码
     * @return 解密后的密码
     */
    private String decodePassword(String password) {
        if (StringUtils.isNotBlank(encryptorFile) && StringUtils.isNotBlank(encryptorKey)) {
            try {
                EncryptorContext.set(encryptorKey);
                String absolutePath = getEncryptorFilePath(encryptorFile);
                Encryptor encryptor = (Encryptor) ObjectStreamUtils.readFile(absolutePath);
                password = encryptor.decrypt(password);
            } catch (Exception e) {
                throw new IllegalStateException("启动配置数据库密码解密失败，请检查加密配置", e);
            } finally {
                EncryptorContext.remove();
            }
        }

        return password;
    }

    /**
     * 设置加密器文件的路径。
     *
     * @param encryptorFile 加密器文件的路径
     */
    public void setEncryptorFile(String encryptorFile) {
        this.encryptorFile = encryptorFile;
    }

    /**
     * 获取加密文件绝对路径。
     *
     * <p>优先从外部配置目录加载，外部文件不存在时从 classpath 加载。
     */
    private String getEncryptorFilePath(String fileName) {
        String configPath = System.getProperty("zblog.config.path");

        // 生产环境：优先从外部配置目录加载
        if (StringUtils.isNotBlank(configPath)) {
            File externalFile = new File(configPath, fileName);
            if (externalFile.isFile()) {
                log.info("Loading encryptor file from external path [{}]", externalFile.getAbsolutePath());
                return externalFile.getAbsolutePath();
            }
        }

        // 开发环境：从 classpath 加载
        String classpath = ResourceLoader.getResourceAbsolutePath(fileName);
        log.info("Loading encryptor file from classpath [{}]", classpath);
        return classpath;
    }

    /**
     * 设置加密器的密钥。
     *
     * @param encryptorKey 加密器的密钥
     */
    public void setEncryptorKey(String encryptorKey) {
        this.encryptorKey = encryptorKey;
    }

    /** 读取正整数超时值，避免使用全局 DriverManager 超时影响业务数据源。 */
    public static int timeout(Properties config, String suffix, int defaultValue) {
        String key = "zblog.props." + suffix;
        try {
            int value = Integer.parseInt(config.getProperty(key, Integer.toString(defaultValue)).trim());
            if (value > 0) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // 统一提示配置项名称。
        }
        throw new IllegalArgumentException(key + " 必须为正整数");
    }
}
