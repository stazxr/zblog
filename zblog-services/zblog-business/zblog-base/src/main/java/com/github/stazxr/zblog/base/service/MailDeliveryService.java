package com.github.stazxr.zblog.base.service;

import com.github.stazxr.zblog.base.domain.vo.MailCenterVo.Delivery;
import org.springframework.mail.javamail.JavaMailSender;
import javax.mail.internet.MimeMessage;
import java.util.List;

/**
 * 邮件发送记录业务层
 *
 * @author SunTao
 * @since 2026-12-20
 */
public interface MailDeliveryService {
    /**
     * 独立保存投递结果，失败时按策略加密暂存邮件
     */
    void saveMailDelivery(MimeMessage message, boolean success, Long parentId);

    /**
     * 分页查询邮件发送记录
     */
    List<Delivery> queryMailDeliveryList(int page);

    /**
     * 解析待重试邮件并原子领取重试资格
     */
    MimeMessage claimRetryMail(Long deliveryId, JavaMailSender mailSender);

    /**
     * 清理超过重试期限的邮件内容
     */
    void clearExpiredPayload();
}
