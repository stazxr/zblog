package com.github.stazxr.zblog.visitor.api.impl;

import cn.hutool.http.useragent.*;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.net.IpRegion;
import com.github.stazxr.zblog.util.net.IpRegionUtils;
import com.github.stazxr.zblog.visitor.api.VisitorApi;
import com.github.stazxr.zblog.visitor.api.model.VisitorIdentity;
import com.github.stazxr.zblog.visitor.api.model.VisitorRequest;
import com.github.stazxr.zblog.visitor.domain.entity.VisitClient;
import com.github.stazxr.zblog.visitor.domain.entity.Visitor;
import com.github.stazxr.zblog.visitor.domain.entity.VisitorLog;
import com.github.stazxr.zblog.visitor.domain.entity.VisitorProfile;
import com.github.stazxr.zblog.visitor.mapper.VisitorLogMapper;
import com.github.stazxr.zblog.visitor.mapper.VisitorMapper;
import com.github.stazxr.zblog.visitor.mapper.VisitorProfileMapper;
import com.github.stazxr.zblog.visitor.util.VisitorUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** 访客登记、展示资料和访问日志 */
@Service
public class VisitorApiImpl implements VisitorApi {
    private static final Logger log = LoggerFactory.getLogger(VisitorApiImpl.class);

    private final VisitorMapper visitorMapper;
    private final VisitorProfileMapper profileMapper;
    private final VisitorLogMapper logMapper;

    public VisitorApiImpl(VisitorMapper visitorMapper,
            VisitorProfileMapper profileMapper,
            VisitorLogMapper logMapper) {
        this.visitorMapper = visitorMapper;
        this.profileMapper = profileMapper;
        this.logMapper = logMapper;
    }

    @Override
    public VisitorIdentity findIdentity(String visitorId) {
        VisitorProfile profile = profileMapper.selectById(visitorId);
        if (profile == null) {
            return null;
        }
        VisitorIdentity identity = new VisitorIdentity();
        identity.setVisitorId(profile.getVisitorId());
        identity.setNickname(profile.getNickname());
        identity.setAvatar(profile.getAvatar());
        return identity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordVisitor(VisitorRequest request) {
        String id = request.getVisitorId();
        if (StringUtils.isBlank(id) || id.length() > 64) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        Visitor visitor = new Visitor();
        visitor.setVisitorId(id);
        visitor.setUserId(request.getUserId());
        fillClient(visitor, request);
        visitor.setFirstVisitTime(now);
        visitor.setLastVisitDate(now.toLocalDate());
        visitor.setCreateTime(now);
        visitorMapper.recordVisit(visitor);

        VisitorProfile profile = new VisitorProfile();
        profile.setVisitorId(id);
        profile.setNickname(VisitorUtil.getNickname(id));
        profile.setAvatar(VisitorUtil.getAvatar(id));
        profileMapper.createIfAbsent(profile);
    }

    @Override
    public void recordVisitorLog(VisitorRequest request) {
        if (StringUtils.hasBlank(request.getVisitorId(), request.getPath(), request.getTitle(), request.getType())
                || request.getVisitorId().length() > 64) {
            return;
        }
        VisitorLog visit = new VisitorLog();
        visit.setId(SequenceUtils.getId());
        visit.setVisitorId(request.getVisitorId());
        visit.setUserId(request.getUserId());
        visit.setPath(limit(request.getPath(), 512));
        visit.setTitle(limit(request.getTitle(), 256));
        visit.setType(limit(request.getType(), 32));
        visit.setReferer(limit(request.getReferer(), 512));
        fillClient(visit, request);
        visit.setVisitTime(LocalDateTime.now());
        logMapper.insert(visit);
    }

    @Override
    public List<LocalDateTime> recentVisits(int limit) {
        return logMapper.recentVisits(Math.min(101, Math.max(0, limit)));
    }

    private void fillClient(VisitClient client, VisitorRequest request) {
        String ip = request.getIp();
        if (StringUtils.isNotBlank(ip)) {
            client.setIp(ip);
            IpRegion region = IpRegionUtils.search(ip);
            client.setCountry(region.getCountry());
            client.setProvince(region.getProvince());
            client.setCity(region.getCity());
            client.setIsp(region.getIsp());
        }
        String ua = limit(request.getUserAgent(), 512);
        if (StringUtils.isBlank(ua)) {
            return;
        }
        client.setUserAgent(ua);
        try {
            UserAgent agent = UserAgentUtil.parse(ua);
            if (agent == null) {
                return;
            }
            Browser browser = agent.getBrowser();
            if (browser != null) {
                client.setBrowser(browser.getName());
                client.setBrowserVersion(browser.getVersion(ua));
            }
            if (agent.getOs() != null) {
                client.setOs(agent.getOs().getName());
            }
            if (agent.getPlatform() != null) {
                client.setDeviceType(agent.getPlatform().getName());
            }
        } catch (RuntimeException ex) {
            log.warn("解析访客客户端信息失败", ex);
        }
    }

    private String limit(String value, int size) {
        if (value == null || value.codePointCount(0, value.length()) <= size) {
            return value;
        }
        return value.substring(0, value.offsetByCodePoints(0, size));
    }
}
