package com.github.stazxr.zblog.role.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

/**
 * 用户角色
 *
 * @author SunTao
 * @since 2022-09-13
 */
@ApiModel("用户角色信息")
public class UserRoleDto implements Serializable {
    private static final long serialVersionUID = -3943305525359380834L;

    /**
     * 角色id
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("角色id")
    private Long roleId;

    /**
     * 用户id列表
     */
    @ApiModelProperty("用户id列表")
    private Set<Long> userIds;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Set<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(Set<Long> userIds) {
        this.userIds = userIds;
    }
}
