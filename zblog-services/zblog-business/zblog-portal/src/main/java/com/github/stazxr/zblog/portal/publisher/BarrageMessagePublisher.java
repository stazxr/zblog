package com.github.stazxr.zblog.portal.publisher;

import com.github.stazxr.zblog.content.ext.domain.vo.BarrageMessageVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * 弹幕消息推送
 *
 * @author SunTao
 * @since 2026-07-11
 */
@Component
public class BarrageMessagePublisher {
    private static final Logger log = LoggerFactory.getLogger(BarrageMessagePublisher.class);

    private final SimpMessagingTemplate template;

    public BarrageMessagePublisher(SimpMessagingTemplate template){
        this.template = template;
    }

    public void send(BarrageMessageVo barrageMessage) {
        try {
            // STOMP 默认使用 Jackson，显式传字符串避免浏览器丢失长整型精度。
            java.util.Map<String, Object> event = new java.util.LinkedHashMap<>();
            event.put("id", String.valueOf(barrageMessage.getId()));
            event.put("content", barrageMessage.getContent());
            event.put("nickname", barrageMessage.getNickname());
            event.put("avatar", barrageMessage.getAvatar());
            event.put("color", barrageMessage.getColor());
            event.put("likeCount", barrageMessage.getLikeCount());
            template.convertAndSend("/topic/barrageMessage", event);
        } catch (Exception e) {
            log.error("topic [/topic/barrage] send failed", e);
        }
    }
}
