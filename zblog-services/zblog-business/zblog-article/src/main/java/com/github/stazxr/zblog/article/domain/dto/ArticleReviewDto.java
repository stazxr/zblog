package com.github.stazxr.zblog.article.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 文章审核DTO
 *
 * @author SunTao
 * @since 2026-11-17
 */
@ApiModel(value = "文章审核DTO")
public class ArticleReviewDto implements Serializable {
    private static final long serialVersionUID = 8707837244254703075L;

    /**
     * 文章id
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty(value = "文章id")
    private Long articleId;

    /**
     * 审核结果
     */
    @NotNull(message = "{ARTICLE_AUDIT_STATUS_REQUIRED}")
    @ApiModelProperty(value = "审核结果")
    private Integer auditStatus;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String auditReason;

    /**
     * 文章编辑版本号
     */
    @NotNull(message = "{LOCK_VERSION_REQUIRED}")
    @Min(value = 1, message = "{LOCK_VERSION_INVALID}")
    @ApiModelProperty("文章编辑版本号")
    private Integer lockVersion;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getAuditReason() {
        return auditReason;
    }

    public void setAuditReason(String auditReason) {
        this.auditReason = auditReason;
    }

    public Integer getLockVersion() {
        return lockVersion;
    }

    public void setLockVersion(Integer lockVersion) {
        this.lockVersion = lockVersion;
    }
}
