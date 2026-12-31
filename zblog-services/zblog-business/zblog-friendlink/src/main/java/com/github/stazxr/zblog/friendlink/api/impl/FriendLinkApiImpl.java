package com.github.stazxr.zblog.friendlink.api.impl;

import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.foundation.exception.ServiceException;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.friendlink.api.FriendLinkApi;
import com.github.stazxr.zblog.friendlink.api.model.ApplyFriendLinkDto;
import com.github.stazxr.zblog.friendlink.api.model.PublishedFriendLink;
import com.github.stazxr.zblog.friendlink.domain.entity.FriendLink;
import com.github.stazxr.zblog.friendlink.domain.entity.FriendLinkClickLog;
import com.github.stazxr.zblog.friendlink.domain.enums.FriendLinkStatus;
import com.github.stazxr.zblog.friendlink.domain.enums.FriendLinkType;
import com.github.stazxr.zblog.friendlink.error.FriendLinkErrorCode;
import com.github.stazxr.zblog.friendlink.mapper.FriendLinkClickLogMapper;
import com.github.stazxr.zblog.friendlink.mapper.FriendLinkMapper;
import com.github.stazxr.zblog.friendlink.mapper.FriendLinkStatMapper;
import com.github.stazxr.zblog.friendlink.spi.FriendLinkSettings;
import com.github.stazxr.zblog.util.http.UrlUtils;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 友链对外服务实现 */
@Service
public class FriendLinkApiImpl implements FriendLinkApi {
    private final FriendLinkMapper friendLinkMapper;
    private final FriendLinkClickLogMapper clickLogMapper;
    private final FriendLinkStatMapper statMapper;
    private final FriendLinkSettings settings;

    public FriendLinkApiImpl(FriendLinkMapper friendLinkMapper,
            FriendLinkClickLogMapper clickLogMapper,
            FriendLinkStatMapper statMapper,
            FriendLinkSettings settings) {
        this.friendLinkMapper = friendLinkMapper;
        this.clickLogMapper = clickLogMapper;
        this.statMapper = statMapper;
        this.settings = settings;
    }

    @Override
    public Map<String, List<PublishedFriendLink>> queryFriendLinkList() {
        return friendLinkMapper.selectWebFriendLinkList().stream().collect(Collectors.groupingBy(
                link -> link.getLinkType().toString(), LinkedHashMap::new, Collectors.toList()));
    }

    @Override
    public void applyFriendLink(ApplyFriendLinkDto friendLinkDto) {
        ThrowUtils.throwIf(!settings.acceptsApplications(), FriendLinkErrorCode.ELINKA005);
        // 获取友链信息
        FriendLink friendLink = new FriendLink();
        friendLink.setId(SequenceUtils.getId());
        friendLink.setName(friendLinkDto.getName().trim());
        try {
            friendLink.setUrl(UrlUtils.normalize(friendLinkDto.getUrl()));
        } catch (Exception e) {
            throw new ServiceException(FriendLinkErrorCode.ELINKA002, e);
        }
        try {
            friendLink.setLogo(UrlUtils.normalize(friendLinkDto.getLogo()));
        } catch (Exception e) {
            throw new ServiceException(FriendLinkErrorCode.ELINKA003, e);
        }
        friendLink.setDescription(friendLinkDto.getDescription().trim());
        friendLink.setEmail(friendLinkDto.getEmail()); // 暂不使用
        friendLink.setContact(friendLinkDto.getContact()); // 暂不使用
        friendLink.setLinkType(FriendLinkType.NORMAL.getType());
        friendLink.setStatus(FriendLinkStatus.PENDING.getStatus());
        friendLink.setIsVisible(true);
        friendLink.setAllowFollow(false);
        friendLink.setCheckEnabled(false);
        friendLink.setSort(0);
        try {
            ThrowUtils.when(friendLinkMapper.insert(friendLink) != 1).system(BaseErrorCode.SCOREA001);
        } catch (DuplicateKeyException ex) {
            throw new ServiceException(FriendLinkErrorCode.ELINKA001, ex);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordFriendLinkClickLog(Long friendLinkId, String visitorId, String ip) {
        ThrowUtils.throwIf(!friendLinkMapper.isPublished(friendLinkId), BaseErrorCode.ECOREA001);
        FriendLinkClickLog clickLog = new FriendLinkClickLog();
        clickLog.setId(SequenceUtils.getId());
        clickLog.setLinkId(friendLinkId);
        clickLog.setVisitorId(visitorId);
        clickLog.setIp(ip);
        clickLog.setCreateTime(LocalDateTime.now());
        ThrowUtils.when(clickLogMapper.insert(clickLog) != 1).system(BaseErrorCode.SCOREA001);
        statMapper.incrementClickCount(friendLinkId);
    }
}
