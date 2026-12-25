package com.github.stazxr.zblog.ai.domain.vo;

import lombok.Data;
import lombok.Value;
import com.github.stazxr.zblog.ai.domain.dto.AssistantPolicyDto;

public class AssistantAdminVo {
    /** 对外只公开形象显示开关，避免泄露模型提示词。 */
    public static class AssistantDisplayVo {
        private final boolean portalVisible;
        private final boolean adminVisible;

        /** 从角色策略读取两端的显示设置。 */
        public AssistantDisplayVo(AssistantPolicyDto.Persona persona) {
            portalVisible = persona.isPortalVisible();
            adminVisible = persona.isAdminVisible();
        }

        public boolean isPortalVisible() {
            return portalVisible;
        }

        public boolean isAdminVisible() {
            return adminVisible;
        }
    }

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
