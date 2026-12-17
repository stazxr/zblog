package com.github.stazxr.zblog.content.ext.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.stazxr.zblog.content.ext.domain.dto.AlbumDeleteDto;
import com.github.stazxr.zblog.content.ext.domain.dto.AlbumDto;
import com.github.stazxr.zblog.content.ext.domain.dto.AlbumPhotoDto;
import com.github.stazxr.zblog.content.ext.domain.vo.AlbumVo;
import com.github.stazxr.zblog.content.ext.domain.entity.Album;

import java.util.List;

/** 相册管理业务层 */
public interface AlbumService extends IService<Album> {
    /** 查询相册列表 */
    List<AlbumVo> queryAlbumList();

    /** 新增相册 */
    AlbumVo addAlbum(AlbumDto dto);

    /** 编辑相册 */
    AlbumVo editAlbum(AlbumDto dto);

    /** 删除相册 */
    void deleteAlbum(AlbumDeleteDto dto);

    /** 公开相册列表 */
    List<AlbumVo> queryPublicAlbumList();

    /** 管理照片 */
    void managePhotos(AlbumPhotoDto dto);

    /** 删除照片 */
    void removePhotos(AlbumPhotoDto dto);
}
