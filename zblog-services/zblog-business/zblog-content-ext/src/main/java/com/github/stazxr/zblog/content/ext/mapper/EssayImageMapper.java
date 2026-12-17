package com.github.stazxr.zblog.content.ext.mapper;

import com.github.stazxr.zblog.content.ext.domain.entity.EssayImage;
import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** EssayImage 数据访问层 */
public interface EssayImageMapper extends BaseMapper<EssayImage> {
    int insertBatchItems(@Param("items") List<EssayImage> items);

    int deleteImages(@Param("essayId") Long essayId);
}
