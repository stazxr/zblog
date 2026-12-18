package com.github.stazxr.zblog.ai.mapper;

import com.github.stazxr.zblog.ai.domain.vo.SourceVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface KnowledgeMapper {
    SourceVo article(@Param("id") String id);
    List<SourceVo> search(@Param("terms") List<String> terms,
                          @Param("policy") com.github.stazxr.zblog.ai.domain.dto.AssistantPolicyDto.Knowledge policy);
}
