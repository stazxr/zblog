package com.github.stazxr.zblog.portal.domain.entity;

/** 登录读者的文章互动记录。 */
public class ArticleReaction {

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

    /** 读者编号。 */
    private Long userId;

    /** 获取读者编号。 */
    public Long getUserId() {
        return userId;
    }

    /** 设置读者编号。 */
    public void setUserId(Long userId) {
        this.userId = userId;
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

    /** 创建时间。 */
    private java.time.LocalDateTime created;

    /** 获取创建时间。 */
    public java.time.LocalDateTime getCreated() {
        return created;
    }

    /** 设置创建时间。 */
    public void setCreated(java.time.LocalDateTime created) {
        this.created = created;
    }
}
