package com.github.stazxr.zblog.comment.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 评论审核信息
 *
 * @author SunTao
 * @since 2026-09-09
 */
@ApiModel("评论审核DTO")
public class CommentAuditDto extends BaseDto {
    private static final long serialVersionUID = -5289861858508492439L;

    /**
     * 评论id
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("评论id")
    private Long commentId;

    /**
     * 评论审核状态
     */
    @NotNull(message = "{COMMENT_AUDIT_STATUS_REQUIRED}")
    @ApiModelProperty("评论审核状态")
    @Min(value = 1, message = "{TECH_PARAM_INVALID1}")
    @Max(value = 2, message = "{TECH_PARAM_INVALID1}")
    private Integer status;

    /**
     * 评论审核备注
     */
    @ApiModelProperty("评论审核备注")
    private String reason;

    public Long getCommentId() {
        return commentId;
    }

    public void setCommentId(Long commentId) {
        this.commentId = commentId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
