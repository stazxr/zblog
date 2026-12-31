package com.github.stazxr.zblog.user.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 用户头像修改信息
 *
 * @author SunTao
 * @since 2026-01-01
 */
@ApiModel("用户头像修改信息")
public class UserUpdateHeadImgDto implements Serializable {
    private static final long serialVersionUID = -2874697954720522878L;

    /**
     * 用户id
     */
    @NotNull(message = "{TECH_PARAM_INVALID2}")
    @ApiModelProperty("用户id")
    private Long userId;

    /**
     * 文件id
     */
    @NotNull(message = "{USERCENTER_IMAGE_REQUIRED}")
    @ApiModelProperty("文件id")
    private Long fileId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }
}
