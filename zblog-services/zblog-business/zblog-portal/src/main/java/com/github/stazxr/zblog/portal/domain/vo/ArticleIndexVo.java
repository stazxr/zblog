package com.github.stazxr.zblog.portal.domain.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 门户文章导航及侧栏。
 */
public class ArticleIndexVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 分类。 */
    private List<ArticleGroupVo> categories;

    /** 标签。 */
    private List<ArticleGroupVo> tags;

    /** 归档月份。 */
    private List<ArticleGroupVo> months;

    /** 热门文章。 */
    private List<ArticleLinkVo> popular;

    /** 最新评论。 */
    private List<LatestCommentVo> comments;

    /** 获取分类。 */
    public List<ArticleGroupVo> getCategories() {
        return categories;
    }

    /** 设置分类。 */
    public void setCategories(List<ArticleGroupVo> categories) {
        this.categories = categories;
    }

    /** 获取标签。 */
    public List<ArticleGroupVo> getTags() {
        return tags;
    }

    /** 设置标签。 */
    public void setTags(List<ArticleGroupVo> tags) {
        this.tags = tags;
    }

    /** 获取归档月份。 */
    public List<ArticleGroupVo> getMonths() {
        return months;
    }

    /** 设置归档月份。 */
    public void setMonths(List<ArticleGroupVo> months) {
        this.months = months;
    }

    /** 获取热门文章。 */
    public List<ArticleLinkVo> getPopular() {
        return popular;
    }

    /** 设置热门文章。 */
    public void setPopular(List<ArticleLinkVo> popular) {
        this.popular = popular;
    }

    /** 获取最新评论。 */
    public List<LatestCommentVo> getComments() {
        return comments;
    }

    /** 设置最新评论。 */
    public void setComments(List<LatestCommentVo> comments) {
        this.comments = comments;
    }

    /** 专栏。 */
    private List<ArticleGroupVo> columns;

    /** 获取专栏。 */
    public List<ArticleGroupVo> getColumns() {
        return columns;
    }

    /** 设置专栏。 */
    public void setColumns(List<ArticleGroupVo> columns) {
        this.columns = columns;
    }
}
