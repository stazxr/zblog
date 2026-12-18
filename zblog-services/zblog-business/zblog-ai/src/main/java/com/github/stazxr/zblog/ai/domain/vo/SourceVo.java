package com.github.stazxr.zblog.ai.domain.vo;

import lombok.Data;

@Data
public class SourceVo {
    private String id;
    private String title;
    private String summary;
    private String content;
    private String kind;
    private Integer line;
    private String heading;
    private String excerpt;
    private String revision;
}
