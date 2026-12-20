package com.github.stazxr.zblog.base.config;

import com.github.stazxr.zblog.base.mapper.SecretMapper;
import com.github.stazxr.zblog.foundation.encryption.secret.MasterKeyStore;
import com.github.stazxr.zblog.foundation.encryption.secret.SecretService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;

/**
 * 系统敏感数据加密配置。
 *
 * <p>负责系统主密钥初始化、一致性校验
 * 及敏感数据加解密服务的注册。</p>
 *
 * @author SunTao
 * @since 2026-12-20
 */
@Configuration
public class SecretConfiguration {
    /**
     * 初始化并注册敏感数据加解密服务。
     *
     * @param secretMapper 密文数据访问接口
     * @param environment  系统环境配置
     * @param manager      事务管理器
     * @return 敏感数据加解密服务
     */
    @Bean
    public SecretService secretService(SecretMapper secretMapper, Environment environment, PlatformTransactionManager manager) {
        // 在同一事务中完成主密钥初始化及一致性校验
        return new TransactionTemplate(manager).execute(status -> {
            try {
                return initialize(secretMapper, environment);
            } catch (IOException e) {
                throw new IllegalStateException("主密钥文件或加密配置不可读，请检查权限和配置");
            }
        });
    }

    /**
     * 初始化系统主密钥，并校验各节点的主密钥是否一致。
     *
     * @param secretMapper 密文数据访问接口
     * @param environment  系统环境配置
     * @return 初始化完成的敏感数据加解密服务
     * @throws IOException 主密钥文件读取异常
     */
    SecretService initialize(SecretMapper secretMapper, Environment environment) throws IOException {
        // 解析主密钥加载模式，优先使用环境变量配置，默认使用 AUTO 模式
        MasterKeyStore.Mode mode = MasterKeyStore.parseMode(environment.getProperty("ZBLOG_MASTER_KEY_MODE",
            environment.getProperty("zblog.security.master-key.mode", "AUTO")));

        // 锁定主密钥校验记录，避免多个节点同时初始化
        secretMapper.prepare();
        String marker = secretMapper.lockVerifier();
        boolean initialized = marker != null;

        // 根据加载模式获取系统主密钥，并初始化加解密服务
        String masterKet = "", masterKetFile = "";
        if (mode == MasterKeyStore.Mode.ENV) {
            masterKet = environment.getProperty("ZBLOG_MASTER_KEY", "");
        } else {
            masterKetFile = environment.getProperty("ZBLOG_MASTER_KEY_FILE", "");
        }
        byte[] masterKetByte = MasterKeyStore.load(mode, masterKet, masterKetFile, initialized);
        SecretService service = new SecretService(masterKetByte);

        // 首次初始化时只保存校验密文，主密钥由部署环境保管
        if (!initialized) {
            if (secretMapper.saveVerifier(service.encrypt("check", "zblog")) != 1) {
                throw new IllegalStateException("保存主密钥校验记录失败");
            }
        } else if (!"zblog".equals(service.decrypt("check", marker))) {
            throw new IllegalStateException("主密钥不匹配");
        }

        return service;
    }
}