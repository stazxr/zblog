package com.github.stazxr.zblog.ai.domain.vo;

import lombok.Data;

@Data
public class UsageVo {
    private String day;
    private long requests;
    private long successes;
    private long guests;
    private long metered;
    private long inputTokens;
    private long outputTokens;
}
