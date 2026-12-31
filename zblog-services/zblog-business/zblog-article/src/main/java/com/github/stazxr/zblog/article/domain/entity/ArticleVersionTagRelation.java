package com.github.stazxr.zblog.article.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * 文章版本标签关联
 *
 * @author SunTao
 * @since 2026-10-26
 */
@TableName("article_version_tag_relation")
public class ArticleVersionTagRelation implements Serializable {
    private static final long serialVersionUID = 8217095433710609546L;

    /**
     * 文章版本id
     */
    private Long articleVersionId;

    /**
     * 文章id
     */
    private Long articleId;

    /**
     * 标签id
     */
    private Long tagId;

    /**
     * 标签名称
     */
    private Long tagName;

    /**
     * 标签SLUG
     */
    private Long tagSlug;

    public Long getArticleVersionId() {
        return articleVersionId;
    }

    public void setArticleVersionId(Long articleVersionId) {
        this.articleVersionId = articleVersionId;
    }

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    public Long getTagName() {
        return tagName;
    }

    public void setTagName(Long tagName) {
        this.tagName = tagName;
    }

    public Long getTagSlug() {
        return tagSlug;
    }

    public void setTagSlug(Long tagSlug) {
        this.tagSlug = tagSlug;
    }
}
