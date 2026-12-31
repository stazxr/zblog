package com.github.stazxr.zblog.role.domain.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * 角色权限
 *
 * @author SunTao
 * @since 2020-01-03
 */
@TableName("role_permission_relation")
public class RolePermissionRelation implements Serializable {
    private static final long serialVersionUID = 6823950832644631052L;

    /**
     * 角色序列
     */
    private Long roleId;

    /**
     * 权限序列
     */
    private Long permId;

    /**
     * 是否有效
     */
    @TableLogic
    private Boolean deleted;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Long getPermId() {
        return permId;
    }

    public void setPermId(Long permId) {
        this.permId = permId;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}
