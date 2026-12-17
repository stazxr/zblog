package com.github.stazxr.zblog.content.ext.mapper;

import com.github.stazxr.zblog.content.ext.domain.entity.ContentImage;
import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Param;

/** ContentImage 数据访问层 */
public interface ContentImageMapper extends BaseMapper<ContentImage> {
    int insertImage(ContentImage image);

    Long lockImage(@Param("id") Long id, @Param("owner") Long owner);

    ContentImage selectImage(@Param("id") Long id, @Param("owner") Long owner);

    int deleteUnreferenced(@Param("id") Long id, @Param("owner") Long owner);
}
