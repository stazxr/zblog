package com.github.stazxr.zblog.portal.domain.dto;

/** 设置点赞或收藏状态。 */
public class ArticleReactionDto {

    /** 文章编号。 */
    private Long articleId;

    /** 获取文章编号。 */
    public Long getArticleId() {
        return articleId;
    }

    /** 设置文章编号。 */
    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    /** 互动类型。 */
    private String kind;

    /** 获取互动类型。 */
    public String getKind() {
        return kind;
    }

    /** 设置互动类型。 */
    public void setKind(String kind) {
        this.kind = kind;
    }

    /** 是否选中。 */
    private Boolean active;

    /** 获取是否选中。 */
    public Boolean getActive() {
        return active;
    }

    /** 设置是否选中。 */
    public void setActive(Boolean active) {
        this.active = active;
    }
}
