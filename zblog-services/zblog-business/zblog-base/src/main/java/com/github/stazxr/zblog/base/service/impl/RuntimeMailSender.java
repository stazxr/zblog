package com.github.stazxr.zblog.base.service.impl;

import com.github.stazxr.zblog.base.service.MailSendService;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

/**
 * 保持原有模板邮件和服务检查入口，每次调用读取生效配置。
 */
@Component
public class RuntimeMailSender extends JavaMailSenderImpl {
    private final MailSendService mailSendService;

    public RuntimeMailSender(MailSendService mailSendService) {
        this.mailSendService = mailSendService;
        setDefaultEncoding("UTF-8");
    }

    @Override
    protected void doSend(MimeMessage[] messages, Object[] originals) {
        for (MimeMessage message : messages) {
            mailSendService.sendMail(message);
        }
    }

    @Override
    public void testConnection() throws MessagingException {
        try {
            mailSendService.checkCurrentConnection();
        } catch (Exception ex) {
            throw new MessagingException("邮件服务未启用或连接失败");
        }
    }
}
