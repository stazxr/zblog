package com.github.stazxr.zblog.user.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 用户邮箱修改信息
 *
 * @author SunTao
 * @since 2022-08-04
 */
@ApiModel("用户邮箱修改信息")
public class UserUpdateEmailDto implements Serializable {
    private static final long serialVersionUID = 3383905751403264518L;

    /**
     * 邮箱
     */
    @NotBlank(message = "{USERCENTER_EMAIL_REQUIRED}")
    @ApiModelProperty("邮箱")
    private String email;

    /**
     * 邮箱验证码
     */
    @NotBlank(message = "{USERCENTER_EMAIL_CODE_REQUIRED}")
    @ApiModelProperty("邮箱验证码")
    private String code;

    /**
     * 缓存标识
     */
    @NotBlank(message = "{USERCENTER_EMAIL_UUID_REQUIRED}")
    @ApiModelProperty("缓存标识")
    private String uuid;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
}
