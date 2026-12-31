package com.github.stazxr.zblog.article.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * 文章封面
 *
 * @author SunTao
 * @since 2026-10-11
 */
@TableName("article_image_relation")
public class ArticleImageRelation implements Serializable {
    private static final long serialVersionUID = -6026000270110491394L;

    /**
     * 文章id
     */
    private Long articleId;

    /**
     * 封面访问地址
     */
    private String articleImage;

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
