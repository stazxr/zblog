package com.github.stazxr.zblog.ai.mapper;

import com.github.stazxr.zblog.ai.domain.vo.SourceVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface AssistantMapper {
    List<SourceVo> selectPublicArticles(@Param("keyword") String keyword, @Param("hot") boolean hot);
}
