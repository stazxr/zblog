package com.github.stazxr.zblog.album.service.impl;

import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.album.converter.AlbumConverter;
import com.github.stazxr.zblog.album.domain.dto.AlbumDeleteDto;
import com.github.stazxr.zblog.album.domain.dto.AlbumDto;
import com.github.stazxr.zblog.album.domain.dto.AlbumPhotoDto;
import com.github.stazxr.zblog.file.api.model.ContentImageDto;
import com.github.stazxr.zblog.album.domain.entity.Album;
import com.github.stazxr.zblog.album.domain.entity.AlbumPhoto;
import com.github.stazxr.zblog.album.error.AlbumErrorCode;
import com.github.stazxr.zblog.album.domain.vo.AlbumVo;
import com.github.stazxr.zblog.album.mapper.AlbumMapper;
import com.github.stazxr.zblog.album.mapper.AlbumPhotoMapper;
import com.github.stazxr.zblog.album.service.AlbumService;
import com.github.stazxr.zblog.file.api.ContentImageApi;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** 相册管理业务实现层 */
@Service
public class AlbumServiceImpl extends BaseServiceImpl<AlbumMapper, Album> implements AlbumService {
    private final AlbumConverter converter;
    private final AlbumPhotoMapper albumPhotoMapper;
    private final ContentImageApi imageService;

    public AlbumServiceImpl(AlbumConverter converter,
            AlbumPhotoMapper albumPhotoMapper,
            ContentImageApi imageService) {
        this.converter = converter;
        this.albumPhotoMapper = albumPhotoMapper;
        this.imageService = imageService;
    }

    @Override
    public List<AlbumVo> queryAlbumList() {
        return baseMapper.selectAlbumList(SecurityUtils.getLoginId());
    }

    @Override
    public List<AlbumVo> queryPublicAlbumList() {
        return baseMapper.selectAlbumList(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AlbumVo addAlbum(AlbumDto dto) {
        Album item = converter.dtoToEntity(dto);
        item.setId(SequenceUtils.getId());
        try {
            ThrowUtils.when(baseMapper.insertAlbum(item) != 1).system(BaseErrorCode.SCOREA001);
        } catch (DuplicateKeyException e) {
            ThrowUtils.service(AlbumErrorCode.EALBUA002, e);
        }
        AlbumVo result = new AlbumVo();
        result.setId(item.getId());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AlbumVo editAlbum(AlbumDto dto) {
        Album item = converter.dtoToEntity(dto);
        try {
            ThrowUtils.throwIf(baseMapper.updateAlbum(item, SecurityUtils.getLoginId(), dto.getUpdated()) != 1,
                    AlbumErrorCode.EALBUA001);
        } catch (DuplicateKeyException e) {
            ThrowUtils.service(AlbumErrorCode.EALBUA002, e);
        }
        AlbumVo result = new AlbumVo();
        result.setId(item.getId());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAlbum(AlbumDeleteDto dto) {
        lockAlbum(dto.getId());
        ThrowUtils.throwIf(albumPhotoMapper.countPhotos(dto.getId()) > 0, AlbumErrorCode.EALBUA003);
        ThrowUtils.throwIf(baseMapper.deleteAlbum(dto.getId(), SecurityUtils.getLoginId()) != 1, BaseErrorCode.ECOREA001);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void managePhotos(AlbumPhotoDto dto) {
        String action = dto.getAction();
        if ("move".equals(action)) {
            movePhotos(dto);
            return;
        }
        Album album = lockAlbum(dto.getAlbumId());
        switch (action) {
            case "add":
                addPhotos(dto);
                break;
            case "cover":
                List<AlbumPhoto> photos = selected(dto, false);
                ThrowUtils.throwIf(photos.size() != 1, AlbumErrorCode.EALBUA004);
                album.setCoverId(photos.get(0).getId());
                break;
            case "restore":
                selected(dto, true);
                albumPhotoMapper.changeState(album.getId(), dto.getIds(), 0);
                break;
            default:
                ThrowUtils.service(AlbumErrorCode.EALBUA004);
        }
        updateAlbumCover(album);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removePhotos(AlbumPhotoDto dto) {
        Album album = lockAlbum(dto.getAlbumId());
        if ("trash".equals(dto.getAction())) {
            selected(dto, false);
            albumPhotoMapper.changeState(album.getId(), dto.getIds(), 1);
        } else if ("purge".equals(dto.getAction())) {
            List<AlbumPhoto> photos = selected(dto, true);
            albumPhotoMapper.purgePhotos(album.getId(), dto.getIds());
            for (AlbumPhoto photo : photos) {
                imageService.unlink(photo.getId(), ContentImageApi.PHOTO);
            }
        } else {
            ThrowUtils.service(AlbumErrorCode.EALBUA004);
        }
        clearSelectedCover(album, dto.getIds());
    }

    private void addPhotos(AlbumPhotoDto dto) {
        ThrowUtils.throwIfEmpty(dto.getFiles(), AlbumErrorCode.EALBUA004);
        List<AlbumPhoto> photos = new ArrayList<>();
        for (ContentImageDto file : dto.getFiles()) {
            AlbumPhoto photo = new AlbumPhoto();
            photo.setImageId(imageService.lockOwnedImage(file));
            photo.setId(SequenceUtils.getId());
            photo.setAlbumId(dto.getAlbumId());
            imageService.bind(photo.getImageId(), photo.getId(), ContentImageApi.PHOTO);
            photo.setName(file.getName());
            photo.setCreateUser(SecurityUtils.getLoginId());
            photo.setSort(photos.size() + 1);
            photos.add(photo);
        }
        ThrowUtils.when(albumPhotoMapper.insertBatchItems(photos) != photos.size()).system(BaseErrorCode.SCOREA001);
    }

    /** 以固定顺序锁定两个相册，避免相向移动时互相等待。 */
    private void movePhotos(AlbumPhotoDto dto) {
        Long from = dto.getAlbumId();
        Long to = dto.getTargetId();
        ThrowUtils.throwIf(to == null || from.equals(to), AlbumErrorCode.EALBUA004);
        Album first = lockAlbum(Math.min(from, to));
        Album second = lockAlbum(Math.max(from, to));
        selected(dto, false);
        albumPhotoMapper.movePhotos(from, dto.getIds(), to);
        clearSelectedCover(first.getId().equals(from) ? first : second, dto.getIds());
        updateAlbumCover(first.getId().equals(to) ? first : second);
    }

    private Album lockAlbum(Long id) {
        return ThrowUtils.requireNonNull(baseMapper.lockAlbum(id, SecurityUtils.getLoginId()), BaseErrorCode.ECOREA001);
    }

    private List<AlbumPhoto> selected(AlbumPhotoDto dto, boolean deleted) {
        List<Long> ids = dto.getIds();
        ThrowUtils.throwIfEmpty(ids, AlbumErrorCode.EALBUA004);
        ThrowUtils.throwIf(ids.contains(null) || new HashSet<>(ids).size() != ids.size(), AlbumErrorCode.EALBUA004);
        List<AlbumPhoto> photos = albumPhotoMapper.lockPhotos(dto.getAlbumId(), ids);
        ThrowUtils.throwIf(photos.size() != ids.size(), AlbumErrorCode.EALBUA005);
        for (AlbumPhoto photo : photos) {
            ThrowUtils.throwIf(photo.getDeleted() != deleted, AlbumErrorCode.EALBUA005);
        }
        return photos;
    }

    private void clearSelectedCover(Album album, List<Long> ids) {
        if (ids.contains(album.getCoverId())) {
            album.setCoverId(null);
        }
        updateAlbumCover(album);
    }

    private void updateAlbumCover(Album album) {
        int rows = baseMapper.updateCover(album.getId(), SecurityUtils.getLoginId(),
                album.getCoverId(), System.currentTimeMillis());
        ThrowUtils.when(rows != 1).system(BaseErrorCode.SCOREA002);
    }
}
