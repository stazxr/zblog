package com.github.stazxr.zblog.mail.service.impl;

import com.github.stazxr.zblog.mail.domain.enums.MailTemplate;
import com.github.stazxr.zblog.mail.domain.vo.MailCenterVo.Delivery;
import com.github.stazxr.zblog.mail.mapper.MailDeliveryMapper;
import com.github.stazxr.zblog.mail.service.MailDeliveryService;
import com.github.stazxr.zblog.foundation.encryption.secret.SecretService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.mail.Address;
import javax.mail.MessagingException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * 邮件发送记录业务实现层
 *
 * @author SunTao
 * @since 2026-12-20
 */
@Service
public class MailDeliveryServiceImpl implements MailDeliveryService {
    private static final Logger log = LoggerFactory.getLogger(MailDeliveryServiceImpl.class);
    /** 允许暂存的邮件大小上限，单位为字节 */
    private static final int MAX_RETRY_SIZE = 2 * 1024 * 1024;

    private static final int PAGE_SIZE = 20;

    private final MailDeliveryMapper mailDeliveryMapper;

    private final SecretService secretService;

    public MailDeliveryServiceImpl(MailDeliveryMapper mailDeliveryMapper,
            SecretService secretService) {
        this.mailDeliveryMapper = mailDeliveryMapper;
        this.secretService = secretService;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveMailDelivery(MimeMessage message, boolean success, Long parentId) {
        String recipient = "***";
        String category = "业务邮件";
        String payload = null;
        try {
            recipient = getMaskedRecipient(message);
            String subject = message.getSubject();
            if (MailTemplate.EMAIL_CODE.getSubject().equals(subject)) {
                category = "验证码";
            } else {
                if ("邮件服务测试".equals(subject)) {
                    category = "测试邮件";
                }
                if (!success) {
                    payload = encryptRetryPayload(message);
                }
            }
        } catch (Exception ex) {
            log.warn("邮件内容解析失败，仅记录发送结果");
        }
        mailDeliveryMapper.insertMailDelivery(recipient, category, success ? "成功" : "失败",
                success ? "SMTP 已接受" : "SMTP 发送失败", payload, parentId);
    }

    @Override
    public List<Delivery> queryMailDeliveryList(int page) {
        int offset = (Math.min(Math.max(page, 1), 100000) - 1) * PAGE_SIZE;
        return mailDeliveryMapper.selectMailDeliveryList(offset);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public MimeMessage claimRetryMail(Long deliveryId, JavaMailSender mailSender) {
        Assert.notNull(deliveryId, "请选择邮件记录");
        String payload = mailDeliveryMapper.selectRetryPayload(deliveryId);
        Assert.notNull(payload, "邮件已重试或超出24小时");
        byte[] content = secretService.open("delivery", payload, null);
        MimeMessage message = mailSender.createMimeMessage(new ByteArrayInputStream(content));

        // 解析成功后再领取重试资格，并发请求仅允许一个节点成功
        Assert.state(mailDeliveryMapper.claimRetryPayload(deliveryId) == 1, "邮件已重试");
        return message;
    }

    @Override
    @Scheduled(fixedDelay = 3600000, initialDelay = 60000)
    public void clearExpiredPayload() {
        mailDeliveryMapper.clearExpiredPayload();
    }

    private String getMaskedRecipient(MimeMessage message) throws MessagingException {
        Address[] recipients = message.getAllRecipients();
        if (recipients == null || recipients.length == 0 || !(recipients[0] instanceof InternetAddress)) {
            return "***";
        }
        String address = ((InternetAddress) recipients[0]).getAddress();
        int index = address.lastIndexOf('@');
        return index > 0 ? address.substring(0, 1) + "***" + address.substring(index) : "***";
    }

    private String encryptRetryPayload(MimeMessage message) throws Exception {
        if (message.getSize() > MAX_RETRY_SIZE) {
            return null;
        }
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        message.writeTo(outputStream);
        if (outputStream.size() > MAX_RETRY_SIZE) {
            return null;
        }
        return secretService.seal("delivery", outputStream.toByteArray(), null);
    }
}
