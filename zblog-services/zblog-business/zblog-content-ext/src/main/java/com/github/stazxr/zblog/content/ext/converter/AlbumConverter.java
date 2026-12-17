package com.github.stazxr.zblog.content.ext.converter;

import com.github.stazxr.zblog.content.ext.domain.dto.AlbumDto;
import com.github.stazxr.zblog.content.ext.domain.entity.Album;
import com.github.stazxr.zblog.content.ext.domain.vo.AlbumVo;
import com.github.stazxr.zblog.core.base.BaseConverter;
import org.springframework.stereotype.Component;

/** 相册字段转换 */
@Component
public class AlbumConverter implements BaseConverter<Album, AlbumDto, AlbumVo> {
    @Override
    public Class<Album> getEntityClass() {
        return Album.class;
    }

    @Override
    public Class<AlbumVo> getVoClass() {
        return AlbumVo.class;
    }

    @Override
    public Class<AlbumDto> getDtoClass() {
        return AlbumDto.class;
    }

    @Override
    public Album dtoToEntity(AlbumDto dto) {
        Album item = BaseConverter.super.dtoToEntity(dto);
        item.setModified(System.currentTimeMillis());
        item.setVisibility("公开".equals(dto.getVisibility()) ? 1 : 2);
        item.setName(trim(dto.getName()));
        item.setDescription(trim(dto.getDescription()));
        return item;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
