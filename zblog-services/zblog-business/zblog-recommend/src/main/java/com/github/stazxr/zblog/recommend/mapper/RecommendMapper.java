package com.github.stazxr.zblog.recommend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/** 推荐文章数据访问 */
@Mapper
public interface RecommendMapper {
    /** 校验推荐文章发布状态 */
    List<Long> selectEligible(@Param("ids") Set<Long> ids);

    /** 检查访问权限 */
    List<Long> selectVisible(@Param("authenticated") boolean authenticated, @Param("ids") Set<Long> ids);

    /** 按热度获取可见推荐 */
    List<Long> selectFeatured(@Param("authenticated") boolean authenticated, @Param("limit") int limit);
}
