package com.github.stazxr.zblog.base.mapper;

import com.baomidou.mybatisplus.core.mapper.Mapper;
import com.github.stazxr.zblog.base.domain.entity.ZbArticleSample;
import com.github.stazxr.zblog.base.domain.vo.ArticleRankingVo;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.apache.ibatis.annotations.Param;

/** zb_article_sample数据访问。 */
public interface ZbArticleSampleMapper extends Mapper<ZbArticleSample> {

    /** 校验推荐文章发布状态 */
    List<Long> selectEligible(@Param("ids") Set<Long> ids);

    /** 检查访问权限 */
    int countVisible(@Param("authenticated") boolean authenticated, @Param("id") Long id);

    /** 按热度获取可见推荐 */
    List<Long> selectFeatured(@Param("authenticated") boolean authenticated, @Param("limit") int limit);

    /** 保存当天文章计数 */
    int snapshot(@Param("day") LocalDate day);

    /** 读取历史统计 */
    List<ZbArticleSample> samples(@Param("start") LocalDate start, @Param("end") LocalDate end);

    /** 查询已发布文章统计 */
    List<ArticleRankingVo> current();
}
