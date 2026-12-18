package com.github.stazxr.zblog.ai.domain.vo;

import lombok.Data;

@Data
public class ConversationVo {
    private String sessionId;
    private String question;
    private String answer;
    private boolean knowledge;
    private String sources;
    private String created;
}
