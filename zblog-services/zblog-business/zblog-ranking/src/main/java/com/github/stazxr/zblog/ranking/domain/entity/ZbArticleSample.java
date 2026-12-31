package com.github.stazxr.zblog.ranking.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** zb_article_sample */
@TableName("zb_article_sample")
public class ZbArticleSample implements Serializable {
    private static final long serialVersionUID = 1L;

    /** sample_day */
    private java.time.LocalDate sampleDay;

    /** article_id */
    private Long articleId;

    /** views_n */
    private Long viewsN;

    /** likes_n */
    private Long likesN;

    /** comments_n */
    private Long commentsN;

    /** favorites_n */
    private Long favoritesN;

    /** @return sample_day */
    public java.time.LocalDate getSampleDay() {
        return sampleDay;
    }

    /** @param sampleDay sample_day */
    public void setSampleDay(java.time.LocalDate sampleDay) {
        this.sampleDay = sampleDay;
    }

    /** @return article_id */
    public Long getArticleId() {
        return articleId;
    }

    /** @param articleId article_id */
    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    /** @return views_n */
    public Long getViewsN() {
        return viewsN;
    }

    /** @param viewsN views_n */
    public void setViewsN(Long viewsN) {
        this.viewsN = viewsN;
    }

    /** @return likes_n */
    public Long getLikesN() {
        return likesN;
    }

    /** @param likesN likes_n */
    public void setLikesN(Long likesN) {
        this.likesN = likesN;
    }

    /** @return comments_n */
    public Long getCommentsN() {
        return commentsN;
    }

    /** @param commentsN comments_n */
    public void setCommentsN(Long commentsN) {
        this.commentsN = commentsN;
    }

    /** @return favorites_n */
    public Long getFavoritesN() {
        return favoritesN;
    }

    /** @param favoritesN favorites_n */
    public void setFavoritesN(Long favoritesN) {
        this.favoritesN = favoritesN;
    }
}
