package com.github.stazxr.zblog.article.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * 文章版本封面关联
 *
 * @author SunTao
 * @since 2026-10-26
 */
@TableName("article_version_image_relation")
public class ArticleVersionImageRelation implements Serializable {
    private static final long serialVersionUID = 2857870954545357174L;

    /**
     * 文章版本id
     */
    private Long articleVersionId;

    /**
     * 文章id
     */
    private Long articleId;

    /**
     * 封面访问地址
     */
    private String articleImage;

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

    public String getArticleImage() {
        return articleImage;
    }

    public void setArticleImage(String articleImage) {
        this.articleImage = articleImage;
    }
}
