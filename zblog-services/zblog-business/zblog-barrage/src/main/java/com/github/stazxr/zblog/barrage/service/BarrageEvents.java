package com.github.stazxr.zblog.barrage.service;

import com.github.stazxr.zblog.barrage.api.model.PublishedBarrage;
import com.github.stazxr.zblog.barrage.domain.entity.BarrageMessage;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** 自动审核和人工审核共用同一份公开字段清单 */
@Component
public class BarrageEvents {
    private final ApplicationEventPublisher publisher;

    public BarrageEvents(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    /** 通知门户有新弹幕通过审核 */
    public void publish(BarrageMessage message) {
        PublishedBarrage event = new PublishedBarrage();
        event.setId(message.getId());
        event.setContent(message.getContent());
        event.setNickname(message.getNickname());
        event.setAvatar(message.getAvatar());
        event.setColor(message.getColor());
        event.setLikeCount(0);
        publisher.publishEvent(event);
    }
}
