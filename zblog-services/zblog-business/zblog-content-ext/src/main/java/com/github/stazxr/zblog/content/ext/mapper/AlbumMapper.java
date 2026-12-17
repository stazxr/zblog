package com.github.stazxr.zblog.content.ext.mapper;

import com.github.stazxr.zblog.content.ext.domain.entity.Album;
import com.github.stazxr.zblog.core.base.BaseMapper;
import com.github.stazxr.zblog.content.ext.domain.vo.AlbumVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** Album 数据访问层 */
public interface AlbumMapper extends BaseMapper<Album> {
    List<AlbumVo> selectAlbumList(@Param("owner") Long owner);

    int insertAlbum(Album item);

    int updateAlbum(@Param("item") Album item, @Param("owner") Long owner, @Param("updated") Long updated);

    int deleteAlbum(@Param("id") Long id, @Param("owner") Long owner);

    Album lockAlbum(@Param("id") Long id, @Param("owner") Long owner);

    int updateCover(@Param("id") Long id, @Param("owner") Long owner, @Param("coverId") Long coverId, @Param("now") Long now);
}
