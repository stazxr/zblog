package com.github.stazxr.zblog.content.ext.converter;

import com.github.stazxr.zblog.content.ext.domain.dto.EssayDto;
import com.github.stazxr.zblog.content.ext.domain.entity.Essay;
import com.github.stazxr.zblog.content.ext.domain.vo.EssayVo;
import com.github.stazxr.zblog.core.base.BaseConverter;
import org.springframework.stereotype.Component;

/** 随笔字段转换 */
@Component
public class EssayConverter implements BaseConverter<Essay, EssayDto, EssayVo> {
    @Override
    public Class<Essay> getEntityClass() {
        return Essay.class;
    }

    @Override
    public Class<EssayVo> getVoClass() {
        return EssayVo.class;
    }

    @Override
    public Class<EssayDto> getDtoClass() {
        return EssayDto.class;
    }

    @Override
    public Essay dtoToEntity(EssayDto dto) {
        Essay item = BaseConverter.super.dtoToEntity(dto);
        item.setModified(System.currentTimeMillis());
        item.setVisibility("公开".equals(dto.getVisibility()) ? 1 : "私密".equals(dto.getVisibility()) ? 2 : 0);
        item.setContent(trim(dto.getContent()));
        item.setMood(trim(dto.getMood()));
        item.setLocation(trim(dto.getLocation()));
        return item;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
