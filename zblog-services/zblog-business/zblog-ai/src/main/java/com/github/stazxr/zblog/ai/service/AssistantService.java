package com.github.stazxr.zblog.ai.service;

import com.github.stazxr.zblog.ai.domain.dto.AskDto;
import com.github.stazxr.zblog.ai.domain.vo.AnswerVo;

public interface AssistantService {
    AnswerVo ask(AskDto dto);
}
