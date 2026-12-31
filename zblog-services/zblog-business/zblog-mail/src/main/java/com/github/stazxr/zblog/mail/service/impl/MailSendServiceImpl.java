package com.github.stazxr.zblog.mail.service.impl;

import com.github.stazxr.zblog.mail.domain.dto.MailConfigDto;
import com.github.stazxr.zblog.mail.service.MailCenterService;
import com.github.stazxr.zblog.mail.service.MailDeliveryService;
import com.github.stazxr.zblog.mail.service.MailSendService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

/**
 * 邮件发送业务实现层
 *
 * @author SunTao
 * @since 2026-12-20
 */
@Service
public class MailSendServiceImpl implements MailSendService {
    private static final Logger log = LoggerFactory.getLogger(MailSendServiceImpl.class);
    private final MailCenterService mailCenterService;

    private final MailDeliveryService mailDeliveryService;

    public MailSendServiceImpl(MailCenterService mailCenterService,
            MailDeliveryService mailDeliveryService) {
        this.mailCenterService = mailCenterService;
        this.mailDeliveryService = mailDeliveryService;
    }

    // 每次发送使用同一份配置快照，避免并发修改影响已创建的发送器
    private JavaMailSenderImpl createMailSender(MailConfigDto mailConfigDto, String password) {
        Assert.state(mailConfigDto.isEnabled(), "邮件服务未启用");
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(mailConfigDto.getHost());
        mailSender.setPort(mailConfigDto.getPort());
        mailSender.setDefaultEncoding("UTF-8");
        if (mailConfigDto.isAuth()) {
            mailSender.setUsername(mailConfigDto.getUsername());
            mailSender.setPassword(password);
        }
        Properties properties = mailSender.getJavaMailProperties();
        boolean ssl = "SSL".equals(mailConfigDto.getMode());
        properties.setProperty("mail.smtp.auth", String.valueOf(mailConfigDto.isAuth()));
        properties.setProperty("mail.smtp.ssl.enable", String.valueOf(ssl));
        properties.setProperty("mail.smtp.ssl.checkserveridentity", "true");
        properties.setProperty("mail.smtp.starttls.enable", String.valueOf(!ssl));
        properties.setProperty("mail.smtp.starttls.required", String.valueOf(!ssl));
        properties.setProperty("mail.smtp.connectiontimeout", String.valueOf(mailConfigDto.getConnect()));
        properties.setProperty("mail.smtp.timeout", String.valueOf(mailConfigDto.getRead()));
        properties.setProperty("mail.smtp.writetimeout", String.valueOf(mailConfigDto.getWrite()));
        return mailSender;
    }

    @Override
    public void checkCurrentConnection() throws Exception {
        MailConfigDto mailConfigDto = mailCenterService.getCurrentMailConfig();
        createMailSender(mailConfigDto, mailCenterService.decryptMailPassword(mailConfigDto)).testConnection();
    }

    @Override
    public String testMailConnection(MailConfigDto mailConfigDto) {
        JavaMailSenderImpl mailSender = createMailSender(mailConfigDto, mailCenterService.validateAndResolvePassword(mailConfigDto));
        try {
            mailSender.testConnection();
            return "SMTP 连接成功";
        } catch (Exception e) {
            for (Throwable cause = e; cause != null; cause = cause.getCause()) {
                if (cause instanceof javax.mail.AuthenticationFailedException) {
                    throw new IllegalStateException("认证失败，请检查 SMTP 服务是否已开启、账号和授权码是否正确");
                }
                if (cause instanceof java.net.UnknownHostException) {
                    throw new IllegalStateException("无法解析 SMTP 服务器地址，请检查域名和网络");
                }
                if (cause instanceof java.net.SocketTimeoutException) {
                    throw new IllegalStateException("连接超时，请检查网络、端口和超时设置");
                }
                if (cause instanceof javax.net.ssl.SSLException) {
                    throw new IllegalStateException("加密连接失败，请检查证书及端口与加密方式是否匹配");
                }
                if (cause instanceof java.net.ConnectException) {
                    throw new IllegalStateException("无法连接 SMTP 服务器，请检查端口和防火墙");
                }
            }
            throw new IllegalStateException("连接失败，请核对服务器、加密方式和授权码");
        }
    }

    @Override
    public String sendTestMail(MailConfigDto mailConfigDto) {
        mailCenterService.validateMailAddress(mailConfigDto.getRecipient());
        JavaMailSenderImpl mailSender = createMailSender(mailConfigDto, mailCenterService.validateAndResolvePassword(mailConfigDto));
        MimeMessage mail = mailSender.createMimeMessage();
        try {
            mail.setRecipient(javax.mail.Message.RecipientType.TO, new InternetAddress(mailConfigDto.getRecipient()));
            mail.setSubject("邮件服务测试", "UTF-8");
            mail.setText("这是一封由管理后台主动发送的 SMTP 测试邮件。", "UTF-8");
        } catch (Exception e) {
            throw new IllegalArgumentException("测试邮件创建失败");
        }
        deliver(mailConfigDto, mailSender, mail, null);
        return "测试邮件已提交 SMTP 服务器";
    }

    @Override
    public void sendMail(MimeMessage mail) {
        MailConfigDto mailConfigDto = mailCenterService.getCurrentMailConfig();
        deliver(mailConfigDto, createMailSender(mailConfigDto, mailCenterService.decryptMailPassword(mailConfigDto)), mail, null);
    }

    @Override
    public String retryMail(Long deliveryId) {
        MailConfigDto mailConfigDto = mailCenterService.getCurrentMailConfig();
        JavaMailSenderImpl mailSender = createMailSender(mailConfigDto, mailCenterService.decryptMailPassword(mailConfigDto));
        MimeMessage message = mailDeliveryService.claimRetryMail(deliveryId, mailSender);
        deliver(mailConfigDto, mailSender, message, deliveryId);
        return "已重新提交";
    }

    // 发件人统一取自邮件配置中心，记录写入异常不改变实际投递结果
    void deliver(MailConfigDto mailConfigDto, JavaMailSenderImpl mailSender, MimeMessage message, Long parentId) {
        boolean success = false;
        try {
            message.setFrom(new InternetAddress(mailConfigDto.getAddress(), mailConfigDto.getName(), "UTF-8"));
            mailSender.send(message);
            success = true;
        } catch (Exception ex) {
            throw new MailSendException("SMTP 发送失败，请检查邮件配置", ex);
        } finally {
            try {
                mailDeliveryService.saveMailDelivery(message, success, parentId);
            } catch (Exception ex) {
                log.warn("邮件发送记录保存失败，异常类型：{}", ex.getClass().getSimpleName());
            }
        }
    }
}
