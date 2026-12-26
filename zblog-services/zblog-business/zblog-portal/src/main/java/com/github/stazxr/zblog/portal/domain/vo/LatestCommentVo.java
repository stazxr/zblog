package com.github.stazxr.zblog.portal.domain.vo;

import java.io.Serializable;

/**
 * 已审核的文章评论摘要。
 */
public class LatestCommentVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 文章编号。 */
    private String articleId;

    /** 评论昵称。 */
    private String nickname;

    /** 评论内容。 */
    private String content;

    /** 评论时间。 */
    private String created;

    /** 获取文章编号。 */
    public String getArticleId() {
        return articleId;
    }

    /** 设置文章编号。 */
    public void setArticleId(String articleId) {
        this.articleId = articleId;
    }

    /** 获取评论昵称。 */
    public String getNickname() {
        return nickname;
    }

    /** 设置评论昵称。 */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /** 获取评论内容。 */
    public String getContent() {
        return content;
    }

    /** 设置评论内容。 */
    public void setContent(String content) {
        this.content = content;
    }

    /** 获取评论时间。 */
    public String getCreated() {
        return created;
    }

    /** 设置评论时间。 */
    public void setCreated(String created) {
        this.created = created;
    }
}
