package com.github.stazxr.zblog.ai.domain.dto;

import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Getter
@Setter
public class MemoryDto {
    @NotNull
    @Size(max = 400)
    private String preference;
}
