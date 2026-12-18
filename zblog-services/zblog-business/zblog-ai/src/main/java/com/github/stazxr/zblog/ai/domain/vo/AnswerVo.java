package com.github.stazxr.zblog.ai.domain.vo;

import lombok.Value;
import java.util.List;

@Value
public class AnswerVo {
    String answer;
    List<SourceVo> sources;
}
