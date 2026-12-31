package com.github.stazxr.zblog.role.api;

import com.github.stazxr.zblog.foundation.security.core.SecurityRole;

import java.util.List;

/** 用户管理和权限管理使用的角色接口 */
public interface RoleApi {
    /**
     * 查询登录用户的角色
     *
     * @param userId 用户编号
     * @return 角色列表
     */
    List<? extends SecurityRole> rolesForUser(Long userId);

    /**
     * 替换用户的全部角色
     *
     * @param userId 用户编号
     * @param roleIds 角色编号，空表示清除授权
     */
    void replaceUserRoles(Long userId, List<Long> roleIds);

    /**
     * 用户删除时软删除关联
     *
     * @param userId 用户编号
     */
    void removeUserRoles(Long userId);

    /**
     * 权限删除时解除所有关联角色
     *
     * @param permissionId 权限编号
     */
    void revokePermission(Long permissionId);
}
