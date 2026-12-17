package com.github.stazxr.zblog.content.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.content.domain.dto.query.ColumnQueryDto;
import com.github.stazxr.zblog.content.domain.entity.Column;
import com.github.stazxr.zblog.content.domain.vo.ColumnVo;
import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 专栏管理数据层
 *
 * @author SunTao
 * @since 2026-12-16
 */
public interface ColumnMapper extends BaseMapper<Column> {
    /** 分页查询专栏 */
    IPage<ColumnVo> selectColumnList(@Param("page") Page<ColumnVo> page, @Param("query") ColumnQueryDto queryDto);

    /** 查询专栏详情 */
    ColumnVo selectColumnDetail(@Param("columnId") Long columnId);

    /** 检查专栏名称是否重复 */
    boolean existsColumnName(Column column);

    /** 检查路径标识是否重复 */
    boolean existsColumnSlug(Column column);

    /** 删除专栏 */
    int deleteColumn(@Param("columnId") Long columnId);
}
