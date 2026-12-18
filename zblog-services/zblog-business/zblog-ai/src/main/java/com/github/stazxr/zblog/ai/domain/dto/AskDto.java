package com.github.stazxr.zblog.ai.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class AskDto {
    @NotBlank
    @Size(max = 120)
    private String question;
}
