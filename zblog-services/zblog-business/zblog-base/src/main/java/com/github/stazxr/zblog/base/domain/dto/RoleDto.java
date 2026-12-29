package com.github.stazxr.zblog.base.domain.dto;

import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.core.base.VersionedDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 角色DTO
 *
 * @author SunTao
 * @since 2025-09-13
 */
@ApiModel("角色DTO")
public class RoleDto extends VersionedDto {
    private static final long serialVersionUID = 5704217272490958998L;

    /**
     * 角色id
     */
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty(value = "角色id")
    private Long id;

    /**
     * 角色名称
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{ROLE_ROLENAME_REQUIRED}")
    @ApiModelProperty(value = "角色名称")
    private String roleName;

    /**
     * 角色编码
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{ROLE_ROLECODE_REQUIRED}")
    @ApiModelProperty(value = "角色编码")
    private String roleCode;

    /**
     * 角色描述
     */
    @ApiModelProperty(value = "角色描述")
    private String roleDesc;

    /**
     * 角色状态
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{ROLE_ENABLED_REQUIRED}")
    @ApiModelProperty(value = "角色状态")
    private Boolean enabled;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getRoleDesc() {
        return roleDesc;
    }

    public void setRoleDesc(String roleDesc) {
        this.roleDesc = roleDesc;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
