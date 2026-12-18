package com.github.stazxr.zblog.ai.service.impl;

import com.github.stazxr.zblog.ai.domain.vo.ConversationVo;
import com.github.stazxr.zblog.ai.domain.vo.UsageVo;
import java.util.List;
import com.github.stazxr.zblog.ai.mapper.ConversationMapper;
import com.github.stazxr.zblog.ai.service.ConversationService;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {
    private final ConversationMapper mapper;

    @Override
    public List<ConversationVo> sessions() {
        return mapper.sessions(SecurityUtils.getLoginId());
    }

    @Override
    public List<ConversationVo> turns(String sessionId) {
        return mapper.turns(SecurityUtils.getLoginId(), sessionId);
    }

    @Override
    public boolean delete(String sessionId) {
        return mapper.delete(SecurityUtils.getLoginId(), sessionId) > 0;
    }

    @Override
    public String memory() {
        String value = mapper.memory(SecurityUtils.getLoginId());
        return value == null ? "" : value;
    }

    @Override
    public boolean remember(String preference) {
        Long uid = SecurityUtils.getLoginId();
        if (preference.trim().isEmpty()) mapper.forget(uid);
        else mapper.remember(uid, preference.trim());
        return true;
    }

    @Override
    public List<UsageVo> usage() {
        return mapper.usage();
    }
}
