package com.github.stazxr.zblog.ranking.domain.vo;

/** 文章排行快照 */
public class ArticleRankingVo {
    /** 编号 */
    private String id;

    /** 标题 */
    private String title;

    /** 摘要 */
    private String summary;

    /** 分类编号 */
    private String categoryId;

    /** 分类 */
    private String categoryName;

    /** 上级分类 */
    private String parentCategoryName;

    /** 作者 */
    private String authorName;

    /** 阅读 */
    private Long viewCount;

    /** 点赞 */
    private Long likeCount;

    /** 评论 */
    private Long commentCount;

    /** 收藏 */
    private Long favoriteCount;

    /** 创建日期 */
    private String createdDay;

    /** 封面 */
    private String cover;

    /** @return 编号 */
    public String getId() {
        return id;
    }

    /** @param id 编号 */
    public void setId(String id) {
        this.id = id;
    }

    /** @return 标题 */
    public String getTitle() {
        return title;
    }

    /** @param title 标题 */
    public void setTitle(String title) {
        this.title = title;
    }

    /** @return 摘要 */
    public String getSummary() {
        return summary;
    }

    /** @param summary 摘要 */
    public void setSummary(String summary) {
        this.summary = summary;
    }

    /** @return 分类编号 */
    public String getCategoryId() {
        return categoryId;
    }

    /** @param categoryId 分类编号 */
    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    /** @return 分类 */
    public String getCategoryName() {
        return categoryName;
    }

    /** @param categoryName 分类 */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /** @return 上级分类 */
    public String getParentCategoryName() {
        return parentCategoryName;
    }

    /** @param parentCategoryName 上级分类 */
    public void setParentCategoryName(String parentCategoryName) {
        this.parentCategoryName = parentCategoryName;
    }

    /** @return 作者 */
    public String getAuthorName() {
        return authorName;
    }

    /** @param authorName 作者 */
    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    /** @return 阅读 */
    public Long getViewCount() {
        return viewCount;
    }

    /** @param viewCount 阅读 */
    public void setViewCount(Long viewCount) {
        this.viewCount = viewCount;
    }

    /** @return 点赞 */
    public Long getLikeCount() {
        return likeCount;
    }

    /** @param likeCount 点赞 */
    public void setLikeCount(Long likeCount) {
        this.likeCount = likeCount;
    }

    /** @return 评论 */
    public Long getCommentCount() {
        return commentCount;
    }

    /** @param commentCount 评论 */
    public void setCommentCount(Long commentCount) {
        this.commentCount = commentCount;
    }

    /** @return 收藏 */
    public Long getFavoriteCount() {
        return favoriteCount;
    }

    /** @param favoriteCount 收藏 */
    public void setFavoriteCount(Long favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    /** @return 创建日期 */
    public String getCreatedDay() {
        return createdDay;
    }

    /** @param createdDay 创建日期 */
    public void setCreatedDay(String createdDay) {
        this.createdDay = createdDay;
    }

    /** @return 封面 */
    public String getCover() {
        return cover;
    }

    /** @param cover 封面 */
    public void setCover(String cover) {
        this.cover = cover;
    }
}
