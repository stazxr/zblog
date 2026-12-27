package com.github.stazxr.zblog.portal.domain.vo;

/** 当前读者的文章互动状态。 */
public class ArticleReactionVo {

    /** 已点赞。 */
    private Boolean liked;

    /** 获取已点赞。 */
    public Boolean getLiked() {
        return liked;
    }

    /** 设置已点赞。 */
    public void setLiked(Boolean liked) {
        this.liked = liked;
    }

    /** 已收藏。 */
    private Boolean saved;

    /** 获取已收藏。 */
    public Boolean getSaved() {
        return saved;
    }

    /** 设置已收藏。 */
    public void setSaved(Boolean saved) {
        this.saved = saved;
    }

    /** 点赞数。 */
    private Long likes;

    /** 获取点赞数。 */
    public Long getLikes() {
        return likes;
    }

    /** 设置点赞数。 */
    public void setLikes(Long likes) {
        this.likes = likes;
    }

    /** 收藏数。 */
    private Long saves;

    /** 获取收藏数。 */
    public Long getSaves() {
        return saves;
    }

    /** 设置收藏数。 */
    public void setSaves(Long saves) {
        this.saves = saves;
    }
}
