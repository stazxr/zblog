package com.github.stazxr.zblog.ai.service;

import com.github.stazxr.zblog.ai.domain.dto.AssistantPolicyDto;
import com.github.stazxr.zblog.ai.domain.vo.AssistantAdminVo.*;
import java.util.List;

public interface AssistantAdminService {
    <T extends AssistantPolicyDto> T read(Class<T> type);
    <T extends AssistantPolicyDto> Policy<T> save(T settings);
    Overview overview();
    List<Session> sessions(int page);
    boolean delete(String sessionId);
    String reserve(AssistantPolicyDto.Safety safety, boolean guest);
}
