package com.github.stazxr.zblog.user.domain.vo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;

/**
 * 用户登录日志
 *
 * @author SunTao
 * @since 2026-01-23
 */
@ApiModel("用户登录日志VO")
public class UserLoginLogVo extends BaseVo {
    private static final long serialVersionUID = -6011107531417391695L;

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String username;

    /**
     * 登录时间
     */
    @ApiModelProperty("登录时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginTime;

    /**
     * 登录渠道, 01:移动端; 02:PC端
     */
    @ApiModelProperty("登录渠道")
    private String loginChan;

    /**
     * 登录类型, 00:访客登录; 01:密码登录; 02:QQ登录; 99:未知
     */
    @ApiModelProperty("登录类型")
    private String loginType;

    /**
     * 登录IP
     */
    @ApiModelProperty("登录IP")
    private String loginIp;

    /**
     * 登录地址
     */
    @ApiModelProperty("登录地址")
    private String loginAddress;

    /**
     * 浏览器
     */
    @ApiModelProperty("浏览器")
    private String loginBrowser;

    /**
     * 浏览器版本
     */
    @ApiModelProperty("浏览器版本")
    private String loginBrowserVersion;

    /**
     * 登录平台
     */
    @ApiModelProperty("登录平台")
    private String loginPlatform;

    /**
     * 用户代理
     */
    @ApiModelProperty("用户代理")
    private String userAgent;

    /**
     * 登录是否成功
     */
    @ApiModelProperty("登录是否成功")
    private Boolean isSuccess;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }

    public String getLoginChan() {
        return loginChan;
    }

    public void setLoginChan(String loginChan) {
        this.loginChan = loginChan;
    }

    public String getLoginType() {
        return loginType;
    }

    public void setLoginType(String loginType) {
        this.loginType = loginType;
    }

    public String getLoginIp() {
        return loginIp;
    }

    public void setLoginIp(String loginIp) {
        this.loginIp = loginIp;
    }

    public String getLoginAddress() {
        return loginAddress;
    }

    public void setLoginAddress(String loginAddress) {
        this.loginAddress = loginAddress;
    }

    public String getLoginBrowser() {
        return loginBrowser;
    }

    public void setLoginBrowser(String loginBrowser) {
        this.loginBrowser = loginBrowser;
    }

    public String getLoginBrowserVersion() {
        return loginBrowserVersion;
    }

    public void setLoginBrowserVersion(String loginBrowserVersion) {
        this.loginBrowserVersion = loginBrowserVersion;
    }

    public String getLoginPlatform() {
        return loginPlatform;
    }

    public void setLoginPlatform(String loginPlatform) {
        this.loginPlatform = loginPlatform;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public Boolean getIsSuccess() {
        return isSuccess;
    }

    public void setIsSuccess(Boolean isSuccess) {
        this.isSuccess = isSuccess;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
