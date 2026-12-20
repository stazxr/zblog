package com.github.stazxr.zblog.base.service;

import com.github.stazxr.zblog.base.domain.dto.MailConfigDto;
import javax.mail.internet.MimeMessage;

/**
 * 邮件发送业务层
 *
 * @author SunTao
 * @since 2026-12-20
 */
public interface MailSendService {
    /**
     * 检查当前生效的 SMTP 配置
     */
    void checkCurrentConnection() throws Exception;

    /**
     * 测试表单中的 SMTP 连接
     */
    String testMailConnection(MailConfigDto mailConfigDto);

    /**
     * 发送测试邮件
     */
    String sendTestMail(MailConfigDto mailConfigDto);

    /**
     * 使用当前配置发送业务邮件
     */
    void sendMail(MimeMessage message);

    /**
     * 使用最新配置重新投递失败邮件
     */
    String retryMail(Long deliveryId);
}
