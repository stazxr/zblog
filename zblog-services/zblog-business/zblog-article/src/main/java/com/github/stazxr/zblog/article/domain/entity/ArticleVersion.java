package com.github.stazxr.zblog.article.domain.entity;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文章发布版本
 *
 * @author SunTao
 * @since 2026-10-26
 */
@TableName("article_version")
public class ArticleVersion implements Serializable {
    private static final long serialVersionUID = -5231723418387374948L;

    /**
     * 文章版本id
     */
    @TableId
    private Long id;

    /**
     * 文章id
     */
    private Long articleId;

    /**
     * 文章版本
     */
    private Integer version;

    /**
     * 文章标题
     */
    private String title;

    /**
     * 路径标识
     */
    private String slug;

    /**
     * 文章概要
     */
    private String summary;

    /**
     * 文章内容（Markdown）
     */
    private String contentMd;

    /**
     * 文章内容（HTML）
     */
    private String contentHtml;

    /**
     * 分类id
     */
    private Long categoryId;

    /**
     * SEO标题
     */
    private String seoTitle;

    /**
     * SEO关键词
     */
    private String seoKeywords;

    /**
     * SEO描述
     */
    private String seoDescription;

    /**
     * 文章类型
     *
     * @see com.github.stazxr.zblog.article.domain.enums.ArticleType
     */
    private Integer articleType;

    /**
     * 文章权限
     *
     * @see com.github.stazxr.zblog.article.domain.enums.ArticlePerm
     */
    private Integer articlePerm;

    /**
     * 文章来源名称
     */
    private String sourceName;

    /**
     * 原作者
     */
    private String sourceAuthor;

    /**
     * 原文地址
     */
    private String sourceUrl;

    /**
     * 是否允许评论
     */
    private Boolean commentFlag;

    /**
     * 封面类型
     *
     * @see com.github.stazxr.zblog.article.domain.enums.ArticleCoverImageType
     */
    private Integer coverImageType;

    /**
     * 总字数
     */
    private Integer wordsCount;

    /**
     * 发布人
     */
    private Long publishUserId;

    /**
     * 版本发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 扩展字段
     */
    @TableField(typeHandler = FastjsonTypeHandler.class)
    private JSONObject extraInfo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getContentMd() {
        return contentMd;
    }

    public void setContentMd(String contentMd) {
        this.contentMd = contentMd;
    }

    public String getContentHtml() {
        return contentHtml;
    }

    public void setContentHtml(String contentHtml) {
        this.contentHtml = contentHtml;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getSeoTitle() {
        return seoTitle;
    }

    public void setSeoTitle(String seoTitle) {
        this.seoTitle = seoTitle;
    }

    public String getSeoKeywords() {
        return seoKeywords;
    }

    public void setSeoKeywords(String seoKeywords) {
        this.seoKeywords = seoKeywords;
    }

    public String getSeoDescription() {
        return seoDescription;
    }

    public void setSeoDescription(String seoDescription) {
        this.seoDescription = seoDescription;
    }

    public Integer getArticleType() {
        return articleType;
    }

    public void setArticleType(Integer articleType) {
        this.articleType = articleType;
    }

    public Integer getArticlePerm() {
        return articlePerm;
    }

    public void setArticlePerm(Integer articlePerm) {
        this.articlePerm = articlePerm;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getSourceAuthor() {
        return sourceAuthor;
    }

    public void setSourceAuthor(String sourceAuthor) {
        this.sourceAuthor = sourceAuthor;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public Boolean getCommentFlag() {
        return commentFlag;
    }

    public void setCommentFlag(Boolean commentFlag) {
        this.commentFlag = commentFlag;
    }

    public Integer getCoverImageType() {
        return coverImageType;
    }

    public void setCoverImageType(Integer coverImageType) {
        this.coverImageType = coverImageType;
    }

    public Integer getWordsCount() {
        return wordsCount;
    }

    public void setWordsCount(Integer wordsCount) {
        this.wordsCount = wordsCount;
    }

    public Long getPublishUserId() {
        return publishUserId;
    }

    public void setPublishUserId(Long publishUserId) {
        this.publishUserId = publishUserId;
    }

    public LocalDateTime getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(LocalDateTime publishTime) {
        this.publishTime = publishTime;
    }

    public JSONObject getExtraInfo() {
        return extraInfo;
    }

    public void setExtraInfo(JSONObject extraInfo) {
        this.extraInfo = extraInfo;
    }
}
