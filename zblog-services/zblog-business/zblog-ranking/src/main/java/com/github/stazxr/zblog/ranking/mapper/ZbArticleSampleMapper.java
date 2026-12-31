package com.github.stazxr.zblog.ranking.mapper;

import com.baomidou.mybatisplus.core.mapper.Mapper;
import com.github.stazxr.zblog.ranking.domain.entity.ZbArticleSample;
import com.github.stazxr.zblog.ranking.domain.vo.ArticleRankingVo;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/** zb_article_sample数据访问 */
public interface ZbArticleSampleMapper extends Mapper<ZbArticleSample> {

    /** 保存当天文章计数 */
    int snapshot(@Param("day") LocalDate day);

    /** 读取历史统计 */
    List<ZbArticleSample> samples(@Param("start") LocalDate start, @Param("end") LocalDate end);

    /** 查询已发布文章统计 */
    List<ArticleRankingVo> current();
}
