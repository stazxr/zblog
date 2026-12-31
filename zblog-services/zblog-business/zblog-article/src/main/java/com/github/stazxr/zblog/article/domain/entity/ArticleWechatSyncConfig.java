package com.github.stazxr.zblog.article.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文章微信公众号同步配置
 *
 * @author SunTao
 * @since 2026-11-01
 */
@TableName("article_wechat_sync_config")
public class ArticleWechatSyncConfig implements Serializable {
    private static final long serialVersionUID = -1474172623049018532L;

    /**
     * 配置id
     */
    @TableId
    private Long id;

    /**
     * 文章id
     */
    private Long articleId;

    /**
     * 同步的文章版本
     */
    private Integer articleVersion;

    /**
     * 微信公众号草稿id
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String mediaId;

    /**
     * 微信公众号封面素材id
     */
    private String thumbMediaId;

    /**
     * 微信公众号封面素材url
     */
    private String thumbMediaUrl;

    /**
     * 微信公众号文章标题
     */
    private String wechatTitle;

    /**
     * 微信公众号文章作者
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String wechatAuthor;

    /**
     * 微信公众号文章摘要
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String wechatDigest;

    /**
     * 同步状态
     */
    private Integer syncStatus;

    /**
     * 错误信息
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String errorMsg;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;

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

    public Integer getArticleVersion() {
        return articleVersion;
    }

    public void setArticleVersion(Integer articleVersion) {
        this.articleVersion = articleVersion;
    }

    public String getMediaId() {
        return mediaId;
    }

    public void setMediaId(String mediaId) {
        this.mediaId = mediaId;
    }

    public String getThumbMediaId() {
        return thumbMediaId;
    }

    public void setThumbMediaId(String thumbMediaId) {
        this.thumbMediaId = thumbMediaId;
    }

    public String getThumbMediaUrl() {
        return thumbMediaUrl;
    }

    public void setThumbMediaUrl(String thumbMediaUrl) {
        this.thumbMediaUrl = thumbMediaUrl;
    }

    public String getWechatTitle() {
        return wechatTitle;
    }

    public void setWechatTitle(String wechatTitle) {
        this.wechatTitle = wechatTitle;
    }

    public String getWechatAuthor() {
        return wechatAuthor;
    }

    public void setWechatAuthor(String wechatAuthor) {
        this.wechatAuthor = wechatAuthor;
    }

    public String getWechatDigest() {
        return wechatDigest;
    }

    public void setWechatDigest(String wechatDigest) {
        this.wechatDigest = wechatDigest;
    }

    public Integer getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(Integer syncStatus) {
        this.syncStatus = syncStatus;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
