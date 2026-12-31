package com.github.stazxr.zblog.role.service.impl;

import com.github.stazxr.zblog.foundation.security.cache.SecurityCacheInvalidation;

import com.github.stazxr.zblog.log.annotation.AuditChange;
import com.github.stazxr.zblog.log.context.LogContext;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.router.Resource;
import com.github.stazxr.zblog.foundation.security.cache.SecurityUserCache;
import com.github.stazxr.zblog.role.converter.RoleConverter;
import com.github.stazxr.zblog.role.domain.dto.RoleAuthDto;
import com.github.stazxr.zblog.role.domain.dto.RoleDto;
import com.github.stazxr.zblog.role.domain.dto.query.RoleQueryDto;
import com.github.stazxr.zblog.role.domain.dto.UserRoleDto;
import com.github.stazxr.zblog.role.domain.entity.Role;
import com.github.stazxr.zblog.role.domain.entity.RolePermissionRelation;
import com.github.stazxr.zblog.role.domain.entity.UserRoleRelation;
import com.github.stazxr.zblog.role.error.RoleErrorCode;
import com.github.stazxr.zblog.role.domain.vo.RoleVo;
import com.github.stazxr.zblog.role.mapper.RoleMapper;
import com.github.stazxr.zblog.role.mapper.RolePermMapper;
import com.github.stazxr.zblog.role.mapper.UserRoleMapper;
import com.github.stazxr.zblog.role.service.RoleService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.util.RegexUtils;
import com.github.stazxr.zblog.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.github.stazxr.zblog.role.constant.RoleCodes.*;

/**
 * 角色管理业务实现层
 *
 * @author SunTao
 * @since 2020-11-16
 */
@Service
public class RoleServiceImpl extends BaseServiceImpl<RoleMapper, Role> implements RoleService {
    /**
     * 内置角色列表
     */
    private static final String[] INNER_ROLES = { OPEN, PUBLIC, FORBIDDEN, NONE, NULL, NO_TEST };

    private final RoleConverter roleConverter;

    private final UserRoleMapper userRoleMapper;

    private final RolePermMapper rolePermMapper;

    public RoleServiceImpl(RoleConverter roleConverter,
            UserRoleMapper userRoleMapper,
            RolePermMapper rolePermMapper) {
        this.roleConverter = roleConverter;
        this.userRoleMapper = userRoleMapper;
        this.rolePermMapper = rolePermMapper;
    }

    /**
     * 分页查询角色列表
     *
     * @param queryDto 查询参数
     * @return IPage<RoleVo>
     */
    @Override
    public IPage<RoleVo> queryRoleListByPage(RoleQueryDto queryDto) {
        // 参数检查
        queryDto.checkPage();
        if (StringUtils.isNotBlank(queryDto.getRoleName())) {
            queryDto.setRoleName(queryDto.getRoleName().trim());
        }
        if (StringUtils.isNotBlank(queryDto.getRoleCode())) {
            queryDto.setRoleCode(queryDto.getRoleCode().trim());
        }
        // 分页查询
        Page<RoleVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return baseMapper.selectRoleList(page, queryDto);
    }

    /**
     * 查询角色列表
     *
     * @param queryDto 查询参数
     * @return roleList
     */
    @Override
    public List<RoleVo> queryRoleList(RoleQueryDto queryDto) {
        Page<RoleVo> page = new Page<>(1, Integer.MAX_VALUE);
        // 内部全量列表不接收客户端分页大小，避免截断角色选项或导出内容。
        page.setMaxLimit((long) Integer.MAX_VALUE);
        page.setSearchCount(false);
        return baseMapper.selectRoleList(page, queryDto).getRecords();
    }

    /**
     * 查询角色详情
     *
     * @param roleId 角色ID
     * @return RoleVo
     */
    @Override
    public RoleVo queryRoleDetail(Long roleId) {
        RoleVo roleVo = baseMapper.selectRoleDetail(roleId);
        return ThrowUtils.requireNonNull(roleVo, BaseErrorCode.ECOREA001);
    }

    /**
     * 新增角色
     *
     * @param roleDto 角色信息
     */
    @Override
    @AuditChange(module = "role", action = "新增", create = true)
    public void addRole(RoleDto roleDto) {
        // 获取角色信息
        Role role = roleConverter.dtoToEntity(roleDto);
        // 新增时，不允许传入 RoleId
        ThrowUtils.when(role.getId() != null).system(BaseErrorCode.SCOREB001);
        // 角色信息检查
        checkRole(role);
        // 新增角色
        ThrowUtils.when(!save(role)).system(BaseErrorCode.SCOREA001);
        LogContext.created(role.getId());
    }

    /**
     * 编辑角色
     *
     * @param roleDto 角色信息
     */
    @Override
    @AuditChange(module = "role", action = "编辑")
    public void editRole(RoleDto roleDto) {
        // 获取角色信息
        Role role = roleConverter.dtoToEntity(roleDto);
        // 判断角色是否存在
        Role dbRole = baseMapper.selectById(role.getId());
        ThrowUtils.throwIfNull(dbRole, BaseErrorCode.ECOREA001);
        // 角色信息检查
        checkRole(role);
        // 编辑角色
        ThrowUtils.throwIf(role.getVersion() == null || !updateById(role), BaseErrorCode.ECOREA005);
        // 获取当前角色涉及的用户ID列表并清空缓存
        removeCache(role.getId(), Collections.emptySet());
    }

    /**
     * 角色授权
     *
     * @param authDto 授权信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @AuditChange(module = "grant", action = "角色授权", id = "roleId")
    public void authRole(RoleAuthDto authDto) {
        ThrowUtils.throwIf(baseMapper.advanceVersion(authDto.getRoleId(), authDto.getVersion()) != 1, BaseErrorCode.ECOREA005);
        // 授权覆盖前保存旧接口，撤销的权限在更新后已无法查到
        Set<String> previousKeys = resourceKeys(authDto.getRoleId());
        // 删除数据库存储的角色授权信息
        rolePermMapper.deleteByRoleIdHard(authDto.getRoleId());
        // 保存授权信息
        if (authDto.getPermIds() != null && !authDto.getPermIds().isEmpty()) {
            List<RolePermissionRelation> rolePerms = new ArrayList<>();
            for (Long permId : authDto.getPermIds()) {
                RolePermissionRelation rolePerm = new RolePermissionRelation();
                rolePerm.setRoleId(authDto.getRoleId());
                rolePerm.setPermId(permId);
                rolePerm.setDeleted(Boolean.FALSE);
                rolePerms.add(rolePerm);
            }
            rolePermMapper.insertBatch(rolePerms);
        }
        // 清除相关缓存
        removeCache(authDto.getRoleId(), previousKeys);
    }

    /**
     * 查询角色对应的权限id列表
     *
     * @param roleId 角色id
     * @return permIds
     */
    @Override
    public Set<Long> queryPermIdsByRoleId(Long roleId) {
        return rolePermMapper.selectPermIdsByRoleId(roleId);
    }

    /**
     * 删除角色
     *
     * @param roleId 角色ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @AuditChange(module = "role", action = "删除", id = "")
    public void deleteRole(Long roleId) {
        // 判断角色是否存在
        Role dbRole = baseMapper.selectById(roleId);
        ThrowUtils.throwIfNull(dbRole, BaseErrorCode.ECOREA001);
        // 判断角色是否关联用户
        List<Long> userIds = userRoleMapper.selectUserIdsByRoleId(roleId);
        ThrowUtils.when(!userIds.isEmpty()).service(RoleErrorCode.EROLEA004);
        // 删除角色
        ThrowUtils.when(!removeById(roleId)).system(BaseErrorCode.SCOREA003);
        // 删除角色关联信息
        Set<String> previousKeys = resourceKeys(roleId);
        rolePermMapper.deleteByRoleIdSoft(roleId);
        // 清除相关缓存
        removeCache(roleId, previousKeys);
    }

    /**
     * 批量新增用户角色
     *
     * @param userRoleDto 角色 - 用户对应信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @AuditChange(module = "member", action = "添加成员", id = "roleId")
    public void batchAddUserRole(UserRoleDto userRoleDto) {
        Set<Long> userIds = userRoleDto.getUserIds();
        if (userIds == null || userIds.isEmpty()) {
            return;
        }

        userRoleMapper.advanceUserVersions(userIds);
        for (Long userId : userIds) {
            UserRoleRelation userRole = new UserRoleRelation();
            userRole.setUserId(userId);
            userRole.setRoleId(userRoleDto.getRoleId());
            userRole.setDeleted(Boolean.FALSE);
            userRoleMapper.insert(userRole);
            SecurityUserCache.remove(String.valueOf(userId));
        }
    }

    /**
     * 批量删除用户角色
     *
     * @param userRoleDto 角色 - 用户对应信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @AuditChange(module = "member", action = "移除成员", id = "roleId")
    public void batchDeleteUserRole(UserRoleDto userRoleDto) {
        Set<Long> userIds = userRoleDto.getUserIds();
        if (userIds == null || userIds.isEmpty()) {
            return;
        }

        userRoleMapper.advanceUserVersions(userIds);
        userRoleMapper.batchDeleteUserRole(userRoleDto);
        userIds.forEach(userId -> SecurityUserCache.remove(String.valueOf(userId)));
    }

    /**
     * 获取指定资源的允许访问角色集合。
     *
     * @param requestUri    请求的 URL 路径，表示要访问的资源地址。
     * @param requestMethod 请求的 HTTP 方法类型（例如 GET、POST 等），
     *                      用于标识请求的操作类型。
     * @return 角色编码集合。
     */
    @Override
    public Set<String> selectResourceRoles(String requestUri, String requestMethod) {
        BaseConst.GlobalCacheKey resourceRolesKey = BaseConst.GlobalCacheKey.resourceRoles;
        String cacheKey = String.format(resourceRolesKey.getKey(), requestUri, requestMethod);
        return GlobalCache.getOrLoad(
            cacheKey,
            () -> baseMapper.selectResourceRoles(requestUri, requestMethod),
            GlobalCache.jitter(resourceRolesKey.duration() * 1000L),
            TimeUnit.MILLISECONDS
        );
    }

    private void checkRole(Role role) {
        // 检查角色名称
        role.setRoleName(role.getRoleName().trim());
        ThrowUtils.when(existsByField(Role::getRoleName, role.getRoleName(), Role::getId, role.getId())).service(RoleErrorCode.EROLEA000);

        // 检查角色编码
        String roleCode = role.getRoleCode().trim();
        role.setRoleCode(roleCode);
        ThrowUtils.throwIf(!roleCode.matches(RegexUtils.Regex.ROLE_CODE_REGEX), RoleErrorCode.EROLEA002);
        ThrowUtils.throwIf(Arrays.asList(INNER_ROLES).contains(roleCode), RoleErrorCode.EROLEA003);
        ThrowUtils.throwIf(checkRoleCodeExist(role), RoleErrorCode.EROLEA001);
    }

    private boolean checkRoleCodeExist(Role role) {
        if (role.getRoleCode() != null) {
            LambdaQueryWrapper<Role> queryWrapper = queryBuild().eq(Role::getRoleCode, role.getRoleCode());
            if (role.getId() != null) {
                queryWrapper.ne(Role::getId, role.getId());
            }
            return baseMapper.existsIgnoreDeleted(queryWrapper);
        }
        return false;
    }

    private Set<String> resourceKeys(Long roleId) {
        Set<String> keys = new HashSet<>();
        String pattern = BaseConst.GlobalCacheKey.resourceRoles.getKey();
        for (Resource resource : baseMapper.selectResourceByRoleId(roleId)) {
            keys.add(String.format(pattern, resource.getResourceUri(), resource.getResourceMethod()));
        }
        return keys;
    }

    private void removeCache(Long roleId, Set<String> previousKeys) {
        for (Long userId : userRoleMapper.selectUserIdsByRoleId(roleId)) {
            SecurityUserCache.remove(String.valueOf(userId));
        }
        Set<String> keys = resourceKeys(roleId);
        keys.addAll(previousKeys);
        SecurityCacheInvalidation.afterCommit(() -> {
            for (String key : keys) {
                try {
                    GlobalCache.remove(key);
                } catch (RuntimeException ex) {
                    log.error("清理接口角色缓存失败 " + key, ex);
                }
            }
        });
    }
}
