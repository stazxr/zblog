package com.github.stazxr.zblog.ai.domain.vo;

import lombok.Data;
import lombok.Value;
import com.github.stazxr.zblog.ai.domain.dto.AssistantPolicyDto;

public class AssistantAdminVo {
    @Value
    public static class Policy<T extends AssistantPolicyDto> {
        T settings;
    }

    @Data
    public static class Session {
        private String sessionId;
        private String updated;
        private long turns;
        private long knowledgeTurns;
    }

    @Data
    public static class Overview {
        private long sessions;
        private long users;
        private long requests;
        private long successes;
        private long tokens;
        private long metered;
        private String model;
        private boolean enabled;
        private boolean configured;
    }
}
