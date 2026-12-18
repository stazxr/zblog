package com.github.stazxr.zblog.ai.service;

import com.github.stazxr.zblog.ai.domain.vo.SourceVo;
import java.util.List;

public interface KnowledgeService {
    SourceVo article(String id);
    List<SourceVo> retrieve(String question, String articleId);
}
