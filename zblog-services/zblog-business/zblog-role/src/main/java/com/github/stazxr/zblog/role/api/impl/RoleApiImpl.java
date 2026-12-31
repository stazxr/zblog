package com.github.stazxr.zblog.role.api.impl;

import com.github.stazxr.zblog.role.api.RoleApi;
import com.github.stazxr.zblog.role.domain.entity.Role;
import com.github.stazxr.zblog.role.domain.entity.UserRoleRelation;
import com.github.stazxr.zblog.role.mapper.RoleMapper;
import com.github.stazxr.zblog.role.mapper.UserRoleMapper;
import com.github.stazxr.zblog.role.mapper.RolePermMapper;
import com.github.stazxr.zblog.foundation.security.cache.SecurityUserCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 用户角色和角色权限关联管理 */
@Service
public class RoleApiImpl implements RoleApi {
    private final RoleMapper roles;
    private final UserRoleMapper userRoles;
    private final RolePermMapper rolePermissions;

    public RoleApiImpl(RoleMapper roles, UserRoleMapper userRoles, RolePermMapper rolePermissions) {
        this.roles = roles;
        this.userRoles = userRoles;
        this.rolePermissions = rolePermissions;
    }

    @Override
    public List<Role> rolesForUser(Long userId) {
        return roles.selectRolesByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replaceUserRoles(Long userId, List<Long> roleIds) {
        userRoles.deleteByUserIdHard(userId);
        if (roleIds != null) {
            for (Long roleId : roleIds) {
                UserRoleRelation relation = new UserRoleRelation();
                relation.setUserId(userId);
                relation.setRoleId(roleId);
                relation.setDeleted(false);
                userRoles.insert(relation);
            }
        }
        SecurityUserCache.remove(String.valueOf(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeUserRoles(Long userId) {
        userRoles.deleteByUserIdSoft(userId);
        SecurityUserCache.remove(String.valueOf(userId));
    }

    @Override
    public void revokePermission(Long permissionId) {
        rolePermissions.deleteByPermIdSoft(permissionId);
    }
}
