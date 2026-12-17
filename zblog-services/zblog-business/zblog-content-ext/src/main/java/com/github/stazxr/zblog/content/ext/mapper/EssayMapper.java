package com.github.stazxr.zblog.content.ext.mapper;

import com.github.stazxr.zblog.content.ext.domain.entity.Essay;
import com.github.stazxr.zblog.core.base.BaseMapper;
import com.github.stazxr.zblog.content.ext.domain.vo.EssayVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** Essay 数据访问层 */
public interface EssayMapper extends BaseMapper<Essay> {
    List<EssayVo> selectEssayList(@Param("owner") Long owner);

    int insertEssay(Essay item);

    int updateEssay(@Param("item") Essay item, @Param("owner") Long owner, @Param("updated") Long updated);

    int deleteEssay(@Param("id") Long id, @Param("owner") Long owner);
}
