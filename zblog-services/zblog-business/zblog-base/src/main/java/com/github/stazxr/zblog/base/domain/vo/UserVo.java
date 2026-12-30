package com.github.stazxr.zblog.base.domain.vo;

import com.github.stazxr.zblog.foundation.mask.MaskScene;
import com.github.stazxr.zblog.foundation.mask.MaskType;
import com.github.stazxr.zblog.foundation.mask.core.FieldMask;
import com.github.stazxr.zblog.core.base.VersionedVo;
import com.github.stazxr.zblog.util.time.DateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * UserVo
 *
 * @author SunTao
 * @since 2022-08-29
 */
@ApiModel("用户VO")
public class UserVo extends VersionedVo {
    private static final long serialVersionUID = -746423782527946064L;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    private Long id;

    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名")
    private String username;

    /**
     * 用户类型
     */
    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    /**
     * 用户状态
     */
    @ApiModelProperty(value = "用户状态")
    private Integer userStatus;

    /**
     * 如果是临时账户，需要注明过期时间
     * 格式：{@link DateUtils#defaultPattern}
     */
    @ApiModelProperty(value = "账户过期时间")
    private String expireTime;

    /**
     * 用户修改密码时间
     */
    @ApiModelProperty(value = "用户修改密码时间")
    private String changePasswordTime;

    /**
     * 密码到期时间
     */
    @ApiModelProperty(value = "密码到期时间")
    private String passwordExpireTime;

    /**
     * 昵称
     */
    @ApiModelProperty(value = "昵称")
    private String nickname;

    /**
     * 邮箱
     */
    @FieldMask(type = MaskType.EMAIL, scene = MaskScene.ALL, permission = {"USERA001", "USERU001"})
    @ApiModelProperty(value = "邮箱")
    private String email;

    /**
     * 性别
     */
    @ApiModelProperty(value = "性别")
    private Integer gender;

    /**
     * 签名
     */
    @ApiModelProperty(value = "签名")
    private String signature;

    /**
     * 个人网站
     */
    @ApiModelProperty(value = "个人网站")
    private String website;

    /**
     * 头像地址
     */
    @ApiModelProperty(value = "头像地址")
    private String headImgUrl;

    /**
     * 成功登录时间
     */
    @ApiModelProperty(value = "成功登录时间")
    private String successLoginTime;

    /**
     * 用户锁定到期时间
     */
    @ApiModelProperty(value = "用户锁定到期时间")
    private String lockedExpireTime;

    /**
     * 登录渠道
     */
    @ApiModelProperty(value = "登录渠道")
    private String loginChan;

    /**
     * 登录平台
     */
    @ApiModelProperty(value = "登录平台")
    private String loginPlatform;

    /**
     * 登录类型
     */
    @ApiModelProperty(value = "登录类型")
    private String loginType;

    /**
     * 登录地址
     */
    @ApiModelProperty(value = "登录地址")
    private String loginAddress;

    /**
     * 用户代理
     */
    @ApiModelProperty(value = "用户代理")
    private String userAgent;

    /**
     * 用户对应的角色序号列表
     */
    @ApiModelProperty(value = "用户对应的角色序号列表")
    private List<Long> roleIds;

    /**
     * 用户对应的角色列表
     */
    @ApiModelProperty(value = "用户对应的角色列表")
    private List<String> roleNames;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public Integer getUserStatus() {
        return userStatus;
    }

    public void setUserStatus(Integer userStatus) {
        this.userStatus = userStatus;
    }

    public String getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(String expireTime) {
        this.expireTime = expireTime;
    }

    public String getChangePasswordTime() {
        return changePasswordTime;
    }

    public void setChangePasswordTime(String changePasswordTime) {
        this.changePasswordTime = changePasswordTime;
    }

    public String getPasswordExpireTime() {
        return passwordExpireTime;
    }

    public void setPasswordExpireTime(String passwordExpireTime) {
        this.passwordExpireTime = passwordExpireTime;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getHeadImgUrl() {
        return headImgUrl;
    }

    public void setHeadImgUrl(String headImgUrl) {
        this.headImgUrl = headImgUrl;
    }

    public String getSuccessLoginTime() {
        return successLoginTime;
    }

    public void setSuccessLoginTime(String successLoginTime) {
        this.successLoginTime = successLoginTime;
    }

    public String getLockedExpireTime() {
        return lockedExpireTime;
    }

    public void setLockedExpireTime(String lockedExpireTime) {
        this.lockedExpireTime = lockedExpireTime;
    }

    public String getLoginChan() {
        return loginChan;
    }

    public void setLoginChan(String loginChan) {
        this.loginChan = loginChan;
    }

    public String getLoginPlatform() {
        return loginPlatform;
    }

    public void setLoginPlatform(String loginPlatform) {
        this.loginPlatform = loginPlatform;
    }

    public String getLoginType() {
        return loginType;
    }

    public void setLoginType(String loginType) {
        this.loginType = loginType;
    }

    public String getLoginAddress() {
        return loginAddress;
    }

    public void setLoginAddress(String loginAddress) {
        this.loginAddress = loginAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public List<Long> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(List<Long> roleIds) {
        this.roleIds = roleIds;
    }

    public List<String> getRoleNames() {
        return roleNames;
    }

    public void setRoleNames(List<String> roleNames) {
        this.roleNames = roleNames;
    }
}
