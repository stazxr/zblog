package com.github.stazxr.zblog.base.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 系统主密钥校验记录访问接口。
 *
 * @author SunTao
 * @since 2026-12-20
 */
@Mapper
public interface SecretMapper {
    /**
     * 创建主密钥校验占位记录，已存在时保留原值。
     */
    void prepare();

    /**
     * 查询并锁定主密钥校验记录。
     *
     * @return 校验密文，首次初始化时为空
     */
    String lockVerifier();

    /**
     * 保存主密钥校验记录。
     *
     * @param verifier 加密后的主密钥校验内容
     * @return 受影响的记录数
     */
    int saveVerifier(@Param("verifier") String verifier);
}
