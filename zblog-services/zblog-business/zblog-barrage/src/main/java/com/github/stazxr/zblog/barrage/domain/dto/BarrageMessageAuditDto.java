package com.github.stazxr.zblog.barrage.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 弹幕审核信息
 *
 * @author SunTao
 * @since 2026-07-06
 */
@ApiModel("弹幕审核DTO")
public class BarrageMessageAuditDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    /**
     * 弹幕id
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("弹幕id")
    private Long barrageMessageId;

    /**
     * 弹幕状态
     */
    @NotNull(message = "{BARRAGE_MESSAGE_STATUS_REQUIRED}")
    @ApiModelProperty("弹幕状态")
    @Min(value = 1, message = "{TECH_PARAM_INVALID1}")
    @Max(value = 2, message = "{TECH_PARAM_INVALID1}")
    private Integer auditStatus;

    /**
     * 审核拒绝原因
     */
    @ApiModelProperty("审核拒绝原因")
    private String auditReason;

    public Long getBarrageMessageId() {
        return barrageMessageId;
    }

    public void setBarrageMessageId(Long barrageMessageId) {
        this.barrageMessageId = barrageMessageId;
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
}
