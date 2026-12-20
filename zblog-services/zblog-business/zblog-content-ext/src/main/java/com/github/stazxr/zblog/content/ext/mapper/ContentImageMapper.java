package com.github.stazxr.zblog.content.ext.mapper;

import org.apache.ibatis.annotations.Param;

/** ContentImage 数据访问层 */
public interface ContentImageMapper {
    Long lockImage(@Param("id") Long id, @Param("owner") Long owner);

    String selectImage(@Param("id") Long id, @Param("owner") Long owner);


}
