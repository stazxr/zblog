package com.github.stazxr.zblog.ai.domain.vo;

import lombok.Value;

@Value
public class AiConfigVo {
    String model;
    String workspace;
    boolean configured;
    boolean writable;
    boolean overridden;
    int version;
}
