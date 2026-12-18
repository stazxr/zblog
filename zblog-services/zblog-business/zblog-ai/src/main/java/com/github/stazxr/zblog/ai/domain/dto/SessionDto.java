package com.github.stazxr.zblog.ai.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
public class SessionDto {
    @NotNull
    @Pattern(regexp = "[a-f0-9]{32}")
    private String sessionId;
}
