package com.github.stazxr.zblog.user.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 用户个人修改微信公众号信息
 *
 * @author SunTao
 * @since 2026-10-30
 */
@ApiModel("用户个人修改微信公众号信息")
public class UserUpdateWechatAccountDto implements Serializable {
    private static final long serialVersionUID = -3592828589721792065L;

    /**
     * 微信公众号名称
     */
    @NotBlank(message = "{USERCENTER_WECHAT_ACCOUNT_NAME_REQUIRED}")
    @ApiModelProperty("微信公众号名称")
    private String accountName;

    /**
     * 微信公众号AppID
     */
    @NotBlank(message = "{USERCENTER_WECHAT_APP_ID_REQUIRED}")
    @ApiModelProperty("微信公众号AppID")
    private String appId;

    /**
     * 微信公众号AppSecret密文
     */
    @NotNull(message = "{USERCENTER_WECHAT_APP_SECRET_REQUIRED}")
    @ApiModelProperty("微信公众号AppSecret密文")
    private String appSecret;

    /**
     * 是否启用
     */
    @NotNull(message = "{USERCENTER_WECHAT_ENABLED_REQUIRED}")
    @ApiModelProperty("是否启用")
    private Boolean enabled;

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
