package com.github.stazxr.zblog.notification.service;

import com.github.stazxr.zblog.notification.mapper.NoticeMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/** 站内投递成功表示收件记录已写入，不代表浏览器已展示。 */
@Component
public class NoticeDeliveryListener {
    private static final Logger log = LoggerFactory.getLogger(NoticeDeliveryListener.class);
    private final NoticeMapper noticeMapper;

    public NoticeDeliveryListener(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void deliver(NoticeService.Delivery event) {
        try {
            int count = noticeMapper.deliver(event.id);
            noticeMapper.finish(event.id, count > 0 ? "SENT" : "EMPTY");
        } catch (RuntimeException ex) {
            log.error("站内消息投递失败，消息ID {}", event.id, ex);
            noticeMapper.finish(event.id, "FAILED");
        }
    }
}
