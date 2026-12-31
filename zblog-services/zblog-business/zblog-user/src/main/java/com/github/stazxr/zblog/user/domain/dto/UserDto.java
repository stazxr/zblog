package com.github.stazxr.zblog.user.domain.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.core.base.VersionedDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户DTO
 *
 * @author SunTao
 * @since 2022-07-31
 */
@ApiModel("用户DTO")
public class UserDto extends VersionedDto {
    private static final long serialVersionUID = -2949645121252776835L;

    /**
     * 用户id
     */
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty(value = "用户id")
    private Long id;

    /**
     * 用户名
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{USER_USERNAME_REQUIRED}")
    @ApiModelProperty(value = "用户名")
    private String username;

    /**
     * 用户邮箱
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{USER_EMAIL_REQUIRED}")
    @ApiModelProperty("用户邮箱")
    private String email;

    /**
     * 用户类型
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{USER_USERTYPE_REQUIRED}")
    @ApiModelProperty("用户类型")
    private Integer userType;

    /**
     * 用户状态
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{USER_USERSTATUS_REQUIRED}")
    @ApiModelProperty("用户状态")
    private Integer userStatus;

    /**
     * 临时用户账户过期时间
     */
    @ApiModelProperty("临时用户账户过期时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    /**
     * 角色id列表
     */
    @ApiModelProperty("角色id列表")
    private List<Long> roleIds;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public LocalDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
    }

    public List<Long> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(List<Long> roleIds) {
        this.roleIds = roleIds;
    }
}
