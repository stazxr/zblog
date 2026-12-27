package com.github.stazxr.zblog.portal.domain.vo;

import java.util.List;

/**
 * 当前发布版本的文章详情。
 */
public class PortalArticleDetailVo extends PortalArticleVo {
    private static final long serialVersionUID = 1L;

    /** 正文。 */
    private String contentMd;

    /** 页面标题。 */
    private String seoTitle;

    /** 关键词。 */
    private String seoKeywords;

    /** 页面描述。 */
    private String seoDescription;

    /** 来源。 */
    private String sourceName;

    /** 原文地址。 */
    private String sourceUrl;

    /** 上一篇。 */
    private ArticleLinkVo previous;

    /** 下一篇。 */
    private ArticleLinkVo next;

    /** 同分类推荐。 */
    private List<ArticleLinkVo> related;

    /** 文章标签。 */
    private List<ArticleGroupVo> labels;

    /** 获取正文。 */
    public String getContentMd() {
        return contentMd;
    }

    /** 设置正文。 */
    public void setContentMd(String contentMd) {
        this.contentMd = contentMd;
    }

    /** 获取页面标题。 */
    public String getSeoTitle() {
        return seoTitle;
    }

    /** 设置页面标题。 */
    public void setSeoTitle(String seoTitle) {
        this.seoTitle = seoTitle;
    }

    /** 获取关键词。 */
    public String getSeoKeywords() {
        return seoKeywords;
    }

    /** 设置关键词。 */
    public void setSeoKeywords(String seoKeywords) {
        this.seoKeywords = seoKeywords;
    }

    /** 获取页面描述。 */
    public String getSeoDescription() {
        return seoDescription;
    }

    /** 设置页面描述。 */
    public void setSeoDescription(String seoDescription) {
        this.seoDescription = seoDescription;
    }

    /** 获取来源。 */
    public String getSourceName() {
        return sourceName;
    }

    /** 设置来源。 */
    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    /** 获取原文地址。 */
    public String getSourceUrl() {
        return sourceUrl;
    }

    /** 设置原文地址。 */
    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    /** 获取上一篇。 */
    public ArticleLinkVo getPrevious() {
        return previous;
    }

    /** 设置上一篇。 */
    public void setPrevious(ArticleLinkVo previous) {
        this.previous = previous;
    }

    /** 获取下一篇。 */
    public ArticleLinkVo getNext() {
        return next;
    }

    /** 设置下一篇。 */
    public void setNext(ArticleLinkVo next) {
        this.next = next;
    }

    /** 获取同分类推荐。 */
    public List<ArticleLinkVo> getRelated() {
        return related;
    }

    /** 设置同分类推荐。 */
    public void setRelated(List<ArticleLinkVo> related) {
        this.related = related;
    }

    /** 获取文章标签。 */
    public List<ArticleGroupVo> getLabels() {
        return labels;
    }

    /** 设置文章标签。 */
    public void setLabels(List<ArticleGroupVo> labels) {
        this.labels = labels;
    }

    /** 当前读者的互动信息。 */
    private ArticleReactionVo reaction;

    /** 获取当前读者的互动信息。 */
    public ArticleReactionVo getReaction() {
        return reaction;
    }

    /** 设置当前读者的互动信息。 */
    public void setReaction(ArticleReactionVo reaction) {
        this.reaction = reaction;
    }
}
