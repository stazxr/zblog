package com.github.stazxr.zblog.permission.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 权限查询
 *
 * @author SunTao
 * @since 2022-08-25
 */
@ApiModel("权限查询参数")
public class PermissionQueryDto extends PageParam {
    private static final long serialVersionUID = 4162110989469140333L;

    /**
     * 权限id
     */
    @ApiModelProperty("权限id")
    private Long permId;

    /**
     * 角色id
     */
    @ApiModelProperty("角色id")
    private Long roleId;

    /**
     * 模糊查询（标题、权限标识、组件名称）
     */
    @ApiModelProperty(value = "标题、权限标识、组件名称查询", notes = "模糊查询")
    private String blurry;

    /**
     * 权限状态
     */
    @ApiModelProperty("权限状态")
    private Boolean enabled;

    /**
     * 是否只显示菜单
     */
    @ApiModelProperty("是否只显示菜单")
    private Boolean onlyShowMenu;

    /**
     * 是否包含顶级菜单
     */
    @ApiModelProperty("是否包含顶级菜单")
    private Boolean needTop;

    public Long getPermId() {
        return permId;
    }

    public void setPermId(Long permId) {
        this.permId = permId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getBlurry() {
        return blurry;
    }

    public void setBlurry(String blurry) {
        this.blurry = blurry;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Boolean getOnlyShowMenu() {
        return onlyShowMenu;
    }

    public void setOnlyShowMenu(Boolean onlyShowMenu) {
        this.onlyShowMenu = onlyShowMenu;
    }

    public Boolean getNeedTop() {
        return needTop;
    }

    public void setNeedTop(Boolean needTop) {
        this.needTop = needTop;
    }
}
