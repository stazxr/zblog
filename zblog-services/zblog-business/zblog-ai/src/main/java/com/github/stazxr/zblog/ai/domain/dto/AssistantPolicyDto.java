package com.github.stazxr.zblog.ai.domain.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.*;

@Getter
@Setter
public abstract class AssistantPolicyDto {
    @NotNull(message = "{LOCK_VERSION_REQUIRED}")
    @Min(value = 0, message = "{CONFIG_VERSION_INVALID}")
    private Integer version;

    @Getter @Setter
    public static class Persona extends AssistantPolicyDto {
        /** 门户显示小隅。 */
        private boolean portalVisible = true;

        /** 登录管理端后显示小隅。 */
        private boolean adminVisible = true;

        @NotBlank @Size(max = 24)
        private String name = "小隅";
        @NotBlank @Size(max = 1000)
        private String prompt = "你是一只金渐层小猫，女孩子，偶尔蠢萌、偶尔高冷。用自然简洁的中文回答，偶尔说喵。技术问题先给结论，必要时给例子。";
    }

    @Getter @Setter
    public static class Generation extends AssistantPolicyDto {
        @NotNull @Min(64) @Max(4096)
        private Integer maxTokens = 800;
        @NotNull @DecimalMin("0.1") @DecimalMax("1.5")
        private java.math.BigDecimal temperature = new java.math.BigDecimal("0.7");
    }

    @Getter @Setter
    public static class Knowledge extends AssistantPolicyDto {
        private boolean enabled = true;
        private boolean columns = true;
        private boolean essays = true;
        @NotNull @Min(1) @Max(4)
        private Integer limit = 4;
    }

    @Getter @Setter
    public static class Safety extends AssistantPolicyDto {
        private boolean enabled = true;
        private boolean guests = true;
        @NotNull @Min(0) @Max(10000000)
        private Integer dailyRequests = 0;
        @NotNull @Min(0) @Max(10000000)
        private Integer guestRequests = 0;
        @NotNull @Min(0) @Max(2000000000)
        private Integer dailyTokens = 0;
    }
}
