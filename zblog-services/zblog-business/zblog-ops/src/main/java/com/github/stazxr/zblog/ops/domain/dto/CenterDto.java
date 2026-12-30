package com.github.stazxr.zblog.ops.domain.dto;

import lombok.Data;
import javax.validation.constraints.Size;

@Data
public class CenterDto {
    private Long id, owner;
    private String kind;
    private int page = 1;
    private String filter;
    @Size(max=150) private String keyword;
    @Size(max=255) private String seoTitle;
    @Size(max=255) private String seoKeywords;
    @Size(max=500) private String seoDescription;
    private String revision;

    public int getOffset() {
        return (Math.max(1, Math.min(page, 1000000)) - 1) * 30;
    }
}
