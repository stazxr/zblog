package com.github.stazxr.zblog.barrage.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.barrage.api.model.PublishedBarrage;
import com.github.stazxr.zblog.barrage.domain.dto.query.BarrageMessageQueryDto;
import com.github.stazxr.zblog.barrage.domain.entity.BarrageMessage;
import com.github.stazxr.zblog.barrage.domain.vo.BarrageMessageVo;
import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 弹幕管理数据层
 *
 * @author SunTao
 * @since 2026-07-07
 */
public interface BarrageMessageMapper extends BaseMapper<BarrageMessage> {
    /**
     * 分页查询弹幕列表
     *
     * @param page 分页参数
     * @param queryDto 查询参数
     * @return IPage<BarrageMessageVo>
     */
    IPage<BarrageMessageVo> selectBarrageMessageList(@Param("page") Page<BarrageMessageVo> page, @Param("query") BarrageMessageQueryDto queryDto);

    /**
     * 查询弹幕详情
     *
     * @param barrageMessageId 弹幕id
     * @return BarrageMessageVo
     */
    BarrageMessageVo selectBarrageMessageDetail(@Param("barrageMessageId") Long barrageMessageId);

    /**
     * 查询最新弹幕列表
     *
     * @param limit 查询数据量
     * @return 公开弹幕列表
     */
    List<PublishedBarrage> selectLatestBarrageMessageList(@Param("limit") int limit);

    /**
     * 仅在审核状态未变化时更新审核字段。
     *
     * @param row 审核结果
     * @param expected 原审核状态
     * @return 更新行数
     */
    int auditIfUnchanged(@Param("row") BarrageMessage row, @Param("expected") Integer expected);
}
