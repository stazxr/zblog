package com.github.stazxr.zblog.ai.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class AiConfigDto {
    @NotNull(message = "{LOCK_VERSION_REQUIRED}")
    @Min(value = 0, message = "{CONFIG_VERSION_INVALID}")
    private Integer version;
    private String workspace;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String apiKey;
    private boolean reset;
}
