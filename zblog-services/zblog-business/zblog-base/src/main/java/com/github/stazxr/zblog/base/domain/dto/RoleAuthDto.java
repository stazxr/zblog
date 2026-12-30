package com.github.stazxr.zblog.base.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

/**
 * 角色授权DTO
 *
 * @author SunTao
 * @since 2022-08-30
 */
@ApiModel("角色授权DTO")
public class RoleAuthDto implements Serializable {
    private static final long serialVersionUID = -277112550492354876L;

    /**
     * 角色id
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("角色id")
    private Long roleId;

    /**
     * 权限id列表
     */
    @ApiModelProperty("权限id列表")
    private Set<Long> permIds;

    /**
     * 打开授权窗口时的角色版本号
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("打开授权窗口时的角色版本号")
    private Integer version;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Set<Long> getPermIds() {
        return permIds;
    }

    public void setPermIds(Set<Long> permIds) {
        this.permIds = permIds;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
