package com.github.stazxr.zblog.article.api;

import com.github.stazxr.zblog.article.domain.vo.ArticleCoverImageVo;
import com.github.stazxr.zblog.article.domain.vo.ArticleTagNameVo;
import java.util.List;

/** 文章版本展示和定时发布接口 */
public interface ArticleApi {
    /**
     * 批量查询版本标签
     *
     * @param ids 文章版本编号
     * @return 标签列表
     */
    List<ArticleTagNameVo> tags(List<Long> ids);

    /**
     * 批量查询版本封面
     *
     * @param ids 文章版本编号
     * @return 封面列表
     */
    List<ArticleCoverImageVo> covers(List<Long> ids);

    /**
     * 发布指定版本的定时文章
     *
     * @param articleId 文章编号
     * @param version 文章版本号
     */
    void publishScheduled(Long articleId, Integer version);
}
