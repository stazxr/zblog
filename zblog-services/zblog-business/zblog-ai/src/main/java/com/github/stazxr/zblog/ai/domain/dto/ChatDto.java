package com.github.stazxr.zblog.ai.domain.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Collections;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class ChatDto extends AskDto {
    @javax.validation.constraints.Pattern(regexp = "[a-f0-9]{32}")
    private String sessionId;
    @Size(max = 20)
    private String account;
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String preference;
    private boolean knowledge;

    /** 仅供登录用户生成摘要，草稿不写入会话历史。 */
    @Size(max = 12000)
    private String articleDraft;
    @javax.validation.constraints.Pattern(regexp = "[1-9][0-9]{0,18}")
    private String articleId;

    @Valid
    @NotNull
    @Size(max = 3)
    private List<@NotNull Turn> history = Collections.emptyList();

    @Data
    public static class Turn {
        @NotBlank
        @Size(max = 120)
        private String question;

        @NotBlank
        @Size(max = 1500)
        private String answer;
    }
}
