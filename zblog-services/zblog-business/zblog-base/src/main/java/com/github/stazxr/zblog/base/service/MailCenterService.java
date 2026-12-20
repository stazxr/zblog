package com.github.stazxr.zblog.base.service;

import com.github.stazxr.zblog.base.domain.dto.MailConfigDto;
import com.github.stazxr.zblog.base.domain.vo.MailCenterVo.Config;

/**
 * 邮件配置管理业务层
 *
 * @author SunTao
 * @since 2026-12-20
 */
public interface MailCenterService {
    /**
     * 校验发件或收件邮箱格式
     *
     * @param address 邮箱地址
     */
    void validateMailAddress(String address);

    /**
     * 查询邮件配置（授权码脱敏）
     */
    Config queryMailConfig();

    /**
     * 保存邮件配置
     */
    Config saveMailConfig(MailConfigDto mailConfigDto);

    /**
     * 读取当前生效的邮件配置，授权码保持密文
     */
    MailConfigDto getCurrentMailConfig();

    /**
     * 校验邮件配置，解析本次使用的授权码
     */
    String validateAndResolvePassword(MailConfigDto mailConfigDto);

    /**
     * 解密已保存的邮箱授权码
     */
    String decryptMailPassword(MailConfigDto mailConfigDto);
}
