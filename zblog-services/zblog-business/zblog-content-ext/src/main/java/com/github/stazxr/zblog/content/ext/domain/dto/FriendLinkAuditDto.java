package com.github.stazxr.zblog.content.ext.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 友链审核信息
 *
 * @author SunTao
 * @since 2026-08-31
 */
@Getter
@Setter
@ApiModel("友链审核DTO")
public class FriendLinkAuditDto extends BaseDto {
    private static final long serialVersionUID = 7042566003586565623L;

    /**
     * 友链id
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("友链id")
    private Long friendLinkId;

    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("乐观锁版本号")
    private Integer version;

    /**
     * 友链状态
     */
    @NotNull(message = "{FRIEND_LINK_STATUS_REQUIRED}")
    @ApiModelProperty("友链状态")
    @Min(value = 1, message = "{TECH_PARAM_INVALID1}")
    @Max(value = 2, message = "{TECH_PARAM_INVALID1}")
    private Integer status;
}
