package com.github.stazxr.zblog.content.converter;

import com.github.stazxr.zblog.content.domain.dto.ColumnDto;
import com.github.stazxr.zblog.content.domain.entity.Column;
import com.github.stazxr.zblog.content.domain.vo.ColumnVo;
import com.github.stazxr.zblog.core.base.BaseConverter;
import org.springframework.stereotype.Component;

/**
 * ColumnConverter
 *
 * @author SunTao
 * @since 2026-12-16
 */
@Component
public class ColumnConverter implements BaseConverter<Column, ColumnDto, ColumnVo> {
    /**
     * 获取实体对象类型
     *
     * @return 实体对象类型
     */
    @Override
    public Class<Column> getEntityClass() {
        return Column.class;
    }

    /**
     * 获取视图对象类型
     *
     * @return 视图对象类型
     */
    @Override
    public Class<ColumnVo> getVoClass() {
        return ColumnVo.class;
    }

    /**
     * 获取数据对象类型
     *
     * @return 数据对象类型
     */
    @Override
    public Class<ColumnDto> getDtoClass() {
        return ColumnDto.class;
    }
}
