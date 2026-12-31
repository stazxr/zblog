package com.github.stazxr.zblog.role.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 角色查询参数
 *
 * @author SunTao
 * @since 2022-08-29
 */
@ApiModel("角色查询参数")
public class RoleQueryDto extends PageParam {
    private static final long serialVersionUID = -9147384406122755611L;

    /**
     * 角色名称
     */
    @ApiModelProperty("角色名称")
    private String roleName;

    /**
     * 角色编码
     */
    @ApiModelProperty("角色编码")
    private String roleCode;

    /**
     * 角色状态
     */
    @ApiModelProperty("角色状态")
    private Boolean enabled;

    /**
     * 权限id
     */
    @ApiModelProperty("权限id")
    private Long permId;

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Long getPermId() {
        return permId;
    }

    public void setPermId(Long permId) {
        this.permId = permId;
    }
}
