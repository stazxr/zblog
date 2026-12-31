package com.github.stazxr.zblog.article.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文章操作日志
 *
 * @author SunTao
 * @since 2026-10-27
 */
@TableName("article_operation_log")
public class ArticleOperationLog implements Serializable {
    private static final long serialVersionUID = 3864289666283686665L;

    /**
     * 操作日志id
     */
    @TableId
    private Long id;

    /**
     * 文章id
     */
    private Long articleId;

    /**
     * 操作人id
     */
    private Long operatorId;

    /**
     * 操作类型
     */
    private Integer operationType;

    /**
     * 操作前文章类型
     */
    private Integer beforeType;

    /**
     * 操作后文章类型
     */
    private Integer afterType;

    /**
     * 操作前文章权限
     */
    private Integer beforePerm;

    /**
     * 操作后文章权限
     */
    private Integer afterPerm;

    /**
     * 操作前文章状态
     */
    private Integer beforeStatus;

    /**
     * 操作后文章状态
     */
    private Integer afterStatus;

    /**
     * 关联的正式版本号
     */
    private Integer version;

    /**
     * 操作说明
     */
    private String remark;

    /**
     * 操作时间
     */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createTime;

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

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public Integer getOperationType() {
        return operationType;
    }

    public void setOperationType(Integer operationType) {
        this.operationType = operationType;
    }

    public Integer getBeforeType() {
        return beforeType;
    }

    public void setBeforeType(Integer beforeType) {
        this.beforeType = beforeType;
    }

    public Integer getAfterType() {
        return afterType;
    }

    public void setAfterType(Integer afterType) {
        this.afterType = afterType;
    }

    public Integer getBeforePerm() {
        return beforePerm;
    }

    public void setBeforePerm(Integer beforePerm) {
        this.beforePerm = beforePerm;
    }

    public Integer getAfterPerm() {
        return afterPerm;
    }

    public void setAfterPerm(Integer afterPerm) {
        this.afterPerm = afterPerm;
    }

    public Integer getBeforeStatus() {
        return beforeStatus;
    }

    public void setBeforeStatus(Integer beforeStatus) {
        this.beforeStatus = beforeStatus;
    }

    public Integer getAfterStatus() {
        return afterStatus;
    }

    public void setAfterStatus(Integer afterStatus) {
        this.afterStatus = afterStatus;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
