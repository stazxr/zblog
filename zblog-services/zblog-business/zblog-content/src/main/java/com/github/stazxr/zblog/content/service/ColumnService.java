package com.github.stazxr.zblog.content.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.github.stazxr.zblog.content.domain.dto.ColumnDto;
import com.github.stazxr.zblog.content.domain.dto.query.ColumnQueryDto;
import com.github.stazxr.zblog.content.domain.entity.Column;
import com.github.stazxr.zblog.content.domain.vo.ColumnVo;

/**
 * 专栏管理业务层
 *
 * @author SunTao
 * @since 2026-12-16
 */
public interface ColumnService extends IService<Column> {
    /**
     * 分页查询专栏列表
     *
     * @param queryDto 查询参数
     * @return IPage<ColumnVo>
     */
    IPage<ColumnVo> queryColumnListByPage(ColumnQueryDto queryDto);

    /**
     * 查询专栏详情
     *
     * @param columnId 专栏id
     * @return ColumnVo
     */
    ColumnVo queryColumnDetail(Long columnId);

    /**
     * 新增专栏
     *
     * @param columnDto 专栏信息
     */
    void addColumn(ColumnDto columnDto);

    /**
     * 编辑专栏
     *
     * @param columnDto 专栏信息
     */
    void editColumn(ColumnDto columnDto);

    /**
     * 删除专栏
     *
     * @param columnId 专栏ID
     */
    void deleteColumn(Long columnId);
}
