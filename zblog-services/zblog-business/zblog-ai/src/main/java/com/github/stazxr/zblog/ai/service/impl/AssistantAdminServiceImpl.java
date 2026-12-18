package com.github.stazxr.zblog.ai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.stazxr.zblog.ai.domain.dto.AssistantPolicyDto;
import com.github.stazxr.zblog.ai.domain.vo.AssistantAdminVo.*;
import com.github.stazxr.zblog.ai.mapper.AssistantAdminMapper;
import com.github.stazxr.zblog.ai.service.AiConfigService;
import com.github.stazxr.zblog.ai.service.AssistantAdminService;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssistantAdminServiceImpl implements AssistantAdminService {
    private final AssistantAdminMapper mapper;
    private final AiConfigService config;
    private final ObjectMapper json;

    @Override
    public <T extends AssistantPolicyDto> T read(Class<T> type) {
        AssistantAdminMapper.Row row = mapper.read("ai." + type.getSimpleName());
        try {
            T data = json.readValue(row == null ? "{}" : row.getBody(), type);
            data.setVersion(row == null ? 0 : row.getRevision());
            return data;
        } catch (IOException e) {
            throw new IllegalStateException("小隅策略读取失败", e);
        }
    }

    @Override
    @Transactional
    public <T extends AssistantPolicyDto> Policy<T> save(T settings) {
        String key = "ai." + settings.getClass().getSimpleName();
        Long editor = SecurityUtils.getLoginId();
        mapper.init(key, editor);
        try {
            int changed = mapper.write(key, json.writeValueAsString(settings), settings.getVersion(), editor);
            Assert.state(changed == 1, "配置已更新，请重新读取");
            settings.setVersion(settings.getVersion() + 1);
            return new Policy<>(settings);
        } catch (IOException e) {
            throw new IllegalStateException("小隅策略保存失败", e);
        }
    }

    @Override
    public Overview overview() {
        Overview data = mapper.overview();
        data.setModel(AiConfigService.MODEL);
        data.setEnabled(read(AssistantPolicyDto.Safety.class).isEnabled());
        data.setConfigured(config.detail().isConfigured());
        return data;
    }

    @Override
    public List<Session> sessions(int page) {
        Assert.isTrue(page > 0 && page <= 1000000, "页码错误");
        return mapper.sessions((page - 1) * 20);
    }

    @Override
    public boolean delete(String sessionId) {
        return mapper.delete(sessionId) > 0;
    }

    @Override
    @Transactional
    public String reserve(AssistantPolicyDto.Safety safety, boolean guest) {
        String day = mapper.today();
        mapper.initDay(day);
        return mapper.reserve(day, guest ? 1 : 0, safety) == 1 ? day : null;
    }
}
