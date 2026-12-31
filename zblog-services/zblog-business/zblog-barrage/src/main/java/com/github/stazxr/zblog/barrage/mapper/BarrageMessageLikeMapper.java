package com.github.stazxr.zblog.barrage.mapper;

import com.github.stazxr.zblog.barrage.domain.entity.BarrageMessageLike;
import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 弹幕点赞管理数据层
 *
 * @author SunTao
 * @since 2026-07-20
 */
public interface BarrageMessageLikeMapper extends BaseMapper<BarrageMessageLike> {
    /**
     * 仅在弹幕已通过审核时写入点赞
     *
     * @param row 点赞记录
     * @return 新增行数
     */
    int insertPublishedLike(@Param("row") BarrageMessageLike row);
}
