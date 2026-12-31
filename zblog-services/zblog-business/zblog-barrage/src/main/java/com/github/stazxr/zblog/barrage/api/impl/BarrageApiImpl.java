package com.github.stazxr.zblog.barrage.api.impl;

import com.github.stazxr.zblog.audit.api.AuditService;
import com.github.stazxr.zblog.audit.enums.AuditScene;
import com.github.stazxr.zblog.audit.model.AuditContext;
import com.github.stazxr.zblog.audit.model.AuditResult;
import com.github.stazxr.zblog.barrage.api.BarrageApi;
import com.github.stazxr.zblog.barrage.api.model.BarrageActor;
import com.github.stazxr.zblog.barrage.api.model.PublishedBarrage;
import com.github.stazxr.zblog.barrage.domain.entity.BarrageMessage;
import com.github.stazxr.zblog.barrage.domain.entity.BarrageMessageLike;
import com.github.stazxr.zblog.barrage.domain.enums.BarrageMessageAuditStatus;
import com.github.stazxr.zblog.barrage.mapper.BarrageMessageLikeMapper;
import com.github.stazxr.zblog.barrage.mapper.BarrageMessageMapper;
import com.github.stazxr.zblog.barrage.service.BarrageEvents;
import com.github.stazxr.zblog.core.audit.AuditOperatorProvider;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.foundation.encryption.util.Md5Utils;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.site.api.SiteApi;
import com.github.stazxr.zblog.site.api.model.SiteConfig;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.net.IpRegionUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** 弹幕发布与互动服务 */
@Service
public class BarrageApiImpl implements BarrageApi {
    private final BarrageMessageMapper messageMapper;
    private final BarrageMessageLikeMapper likeMapper;
    private final AuditService auditService;
    private final SiteApi siteApi;
    private final BarrageEvents events;

    public BarrageApiImpl(BarrageMessageMapper messageMapper,
            BarrageMessageLikeMapper likeMapper,
            AuditService auditService,
            SiteApi siteApi,
            BarrageEvents events) {
        this.messageMapper = messageMapper;
        this.likeMapper = likeMapper;
        this.auditService = auditService;
        this.siteApi = siteApi;
        this.events = events;
    }

    @Override
    public List<PublishedBarrage> queryBarrageMessageList() {
        SiteConfig config = siteApi.getConfig();
        Integer limit = config == null ? null : config.getBarrageMessageLoadSize();
        return messageMapper.selectLatestBarrageMessageList(limit == null ? 200 : Math.min(9999, Math.max(0, limit)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addBarrageMessage(BarrageActor actor, String content) {
        Long messageId = SequenceUtils.getId();
        String text = content.trim();
        AuditContext context = new AuditContext(text, AuditScene.BARRAGE);
        context.setOid(messageId.toString());
        context.setUid(actor.getUserId() == null ? actor.getVisitorId() : actor.getUserId().toString());
        AuditResult auditResult = auditService.audit(context);
        BarrageMessage message = buildMessage(actor, text, messageId, auditResult);
        ThrowUtils.when(messageMapper.insert(message) != 1).system(BaseErrorCode.SCOREA001);
        if (BarrageMessageAuditStatus.APPROVED.getStatus().equals(message.getAuditStatus())) {
            events.publish(message);
        }
    }

    private BarrageMessage buildMessage(BarrageActor actor, String content, Long messageId, AuditResult auditResult) {
        BarrageMessage message = new BarrageMessage();
        message.setId(messageId);
        message.setContent(content);
        message.setUserId(actor.getUserId());
        message.setVisitorId(actor.getVisitorId());
        message.setNickname(actor.getNickname());
        message.setAvatar(actor.getAvatar());
        if (StringUtils.isBlank(message.getNickname())) {
            message.setNickname("游客" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        }
        LocalDateTime now = LocalDateTime.now();
        switch (auditResult.getDecision()) {
            case PASS:
                message.setAuditStatus(BarrageMessageAuditStatus.APPROVED.getStatus());
                message.setAuditReason("自动审核通过");
                message.setContent(auditResult.getContent());
                message.setAuditUserId(AuditOperatorProvider.SYSTEM_USER_ID);
                message.setAuditTime(now);
                break;
            case REJECT:
                message.setAuditStatus(BarrageMessageAuditStatus.REJECTED.getStatus());
                message.setAuditReason(auditResult.getReason());
                message.setAuditUserId(AuditOperatorProvider.SYSTEM_USER_ID);
                message.setAuditTime(now);
                break;
            case MANUAL:
                message.setAuditStatus(BarrageMessageAuditStatus.MANUAL.getStatus());
                message.setAuditReason(auditResult.getReason());
                message.setAuditUserId(AuditOperatorProvider.SYSTEM_USER_ID);
                message.setAuditTime(now);
                break;
            default:
                message.setAuditStatus(BarrageMessageAuditStatus.PENDING.getStatus());
        }

        String ip = actor.getIp();
        String userAgent = actor.getUserAgent();
        message.setIp(ip);
        message.setIpRegion(IpRegionUtils.getRegion(ip));
        message.setUserAgent(userAgent);
        message.setDeviceId(Md5Utils.md5(ip + userAgent));
        message.setColor("#FFFFFF");
        message.setCreateTime(now);
        return message;
    }

    @Override
    public boolean likeBarrageMessage(BarrageActor actor, Long barrageMessageId) {
        if (actor.getUserId() == null && StringUtils.isBlank(actor.getVisitorId())) {
            return false;
        }
        BarrageMessageLike like = new BarrageMessageLike();
        like.setId(SequenceUtils.getId());
        like.setBarrageMessageId(barrageMessageId);
        like.setUserId(actor.getUserId());
        like.setVisitorId(actor.getUserId() == null ? actor.getVisitorId() : null);
        like.setIp(actor.getIp());
        like.setUserAgent(actor.getUserAgent());
        like.setCreateTime(LocalDateTime.now());
        try {
            return likeMapper.insertPublishedLike(like) == 1;
        } catch (DuplicateKeyException ex) {
            // 同一用户或游客重复点赞
            return false;
        }
    }
}
