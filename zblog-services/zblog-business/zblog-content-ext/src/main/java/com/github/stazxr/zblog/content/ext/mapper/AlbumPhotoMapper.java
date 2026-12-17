package com.github.stazxr.zblog.content.ext.mapper;

import com.github.stazxr.zblog.content.ext.domain.entity.AlbumPhoto;
import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** AlbumPhoto 数据访问层 */
public interface AlbumPhotoMapper extends BaseMapper<AlbumPhoto> {
    int insertBatchItems(@Param("items") List<AlbumPhoto> items);

    int countPhotos(@Param("albumId") Long albumId);

    List<AlbumPhoto> lockPhotos(@Param("albumId") Long albumId, @Param("ids") List<Long> ids);

    int changeState(@Param("albumId") Long albumId, @Param("ids") List<Long> ids, @Param("deleted") Integer deleted);

    int movePhotos(@Param("albumId") Long albumId, @Param("ids") List<Long> ids, @Param("targetId") Long targetId);

    int purgePhotos(@Param("albumId") Long albumId, @Param("ids") List<Long> ids);
}
