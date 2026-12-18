package com.github.stazxr.zblog.ai.service;

import com.github.stazxr.zblog.ai.domain.dto.AiConfigDto;
import com.github.stazxr.zblog.ai.domain.vo.AiConfigVo;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

public interface AiConfigService {
    String MODEL = "qwen4-35b-a3b";

    @Getter
    @RequiredArgsConstructor
    class Credentials {
        private final String workspace;
        private final String key;

        public boolean ready() {
            return workspace.matches("[a-zA-Z0-9-]{1,63}") && !key.isEmpty();
        }
    }

    Credentials current();
    AiConfigVo detail();
    AiConfigVo save(AiConfigDto dto);
}
