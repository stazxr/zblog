package com.github.stazxr.zblog.permission.service.impl;

import com.github.stazxr.zblog.foundation.security.cache.SecurityCacheInvalidation;

import com.github.stazxr.zblog.log.annotation.AuditChange;
import com.github.stazxr.zblog.log.context.LogContext;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.router.Resource;
import com.github.stazxr.zblog.foundation.security.authz.metadata.ResourceCacheService;
import com.github.stazxr.zblog.foundation.security.cache.SecurityUserCache;
import com.github.stazxr.zblog.permission.converter.PermissionConverter;
import com.github.stazxr.zblog.permission.domain.dto.PermissionDto;
import com.github.stazxr.zblog.permission.domain.dto.query.PermissionQueryDto;
import com.github.stazxr.zblog.permission.domain.entity.Permission;
import com.github.stazxr.zblog.permission.domain.enums.PermissionType;
import com.github.stazxr.zblog.permission.error.PermErrorCode;
import com.github.stazxr.zblog.permission.domain.vo.*;
import com.github.stazxr.zblog.permission.mapper.PermissionMapper;
import com.github.stazxr.zblog.role.api.RoleApi;
import com.github.stazxr.zblog.permission.service.PermissionService;
import com.github.stazxr.zblog.permission.constant.PermissionConstants;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.util.RegexUtils;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.math.MathUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 权限管理业务实现层
 *
 * @author SunTao
 * @since 2020-11-16
 */
@Service
public class PermissionServiceImpl extends BaseServiceImpl<PermissionMapper, Permission> implements PermissionService {
    private final PermissionConverter permissionConverter;
    private final RoleApi roleApi;
    private final ResourceCacheService resourceCacheService;

    public PermissionServiceImpl(PermissionConverter permissionConverter, RoleApi roleApi,
            ResourceCacheService resourceCacheService) {
        this.permissionConverter = permissionConverter;
        this.roleApi = roleApi;
        this.resourceCacheService = resourceCacheService;
    }

    /**
     * 查询权限树列表
     *
     * @param queryDto 查询参数
     * @return List<PermissionVo>
     */
    @Override
    public List<PermissionVo> queryPermTree(PermissionQueryDto queryDto) {
        // 参数检查
        if (StringUtils.isNotBlank(queryDto.getBlurry())) {
            queryDto.setBlurry(queryDto.getBlurry().trim());
        }

        // 查询权限列表
        List<PermissionVo> permissionVos = baseMapper.selectPermList(queryDto);

        // 按 PID 对权限进行分组
        Map<Long, List<PermissionVo>> permPidGroupMap = permissionVos.stream().collect(
            Collectors.groupingBy(v -> v.getPid() == null ? PermissionConstants.TOP_PERM_ID : v.getPid())
        );

        // 构建权限树
        List<PermissionVo> result = new ArrayList<>();
        Map<Long, Set<Long>> pidIdsMap = parsePermPidGroupMap(permPidGroupMap);
        Set<Long> firstPid = MathUtils.calculateFirstPid(pidIdsMap);
        for (Long pid : firstPid) {
            List<PermissionVo> permList = permPidGroupMap.get(pid);
            fetchPermVoChildren(permList, permPidGroupMap);
            result.addAll(permList);
        }

        // 返回权限树
        return queryDto.getNeedTop() != null && queryDto.getNeedTop() ? putTopPerm(result) : result;
    }

    /**
     * 查询权限详情
     *
     * @param permId 权限ID
     * @return PermissionVo
     */
    @Override
    public PermissionVo queryPermDetail(Long permId) {
        // 查询权限信息
        PermissionVo permissionVo = baseMapper.selectPermDetail(permId);
        ThrowUtils.throwIfNull(permissionVo, BaseErrorCode.ECOREA001);
        // 查询角色编码列表
        permissionVo.setRoleCodeList(baseMapper.selectRoleCodesByPermId(permId));
        return permissionVo;
    }

    /**
     * 查询权限编码列表
     *
     * @param searchKey 查询条件
     * @return List<PermCodeVo>
     */
    @Override
    public List<PermCodeVo> queryPermCodes(String searchKey) {
        return baseMapper.selectPermCodes(searchKey);
    }

    /**
     * 根据权限编码查询资源信息
     *
     * @param permCode 权限编码
     * @return Resource
     */
    @Override
    public Resource queryResourceByPermCode(String permCode) {
        return baseMapper.selectResourceByPermCode(permCode);
    }

    /**
     * 新增权限
     *
     * @param permissionDto 权限信息
     */
    @Override
    @AuditChange(module = "permission", action = "新增", create = true)
    public void addPermission(PermissionDto permissionDto) {
        // 获取新增权限信息
        Permission permission = permissionConverter.dtoToEntity(permissionDto);
        // 新增时，不允许传入 PermissionId
        ThrowUtils.when(permission.getId() != null).system(BaseErrorCode.SCOREB001);
        // 权限信息检查
        checkPermission(permission);
        // 新增权限
        ThrowUtils.when(!save(permission)).system(BaseErrorCode.SCOREA001);
        LogContext.created(permission.getId());
        // 删除相关缓存
        if (StringUtils.isNotBlank(permission.getPermCode())) {
            removeCache(null, permission.getPermCode());
        }
    }

    /**
     * 编辑权限
     *
     * @param permissionDto 权限信息
     */
    @Override
    @AuditChange(module = "permission", action = "编辑")
    public void editPermission(PermissionDto permissionDto) {
        // 获取编辑权限信息
        Permission permission = permissionConverter.dtoToEntity(permissionDto);
        // 判断权限是否存在
        Permission dbPermission = baseMapper.selectById(permission.getId());
        ThrowUtils.throwIfNull(dbPermission, BaseErrorCode.ECOREA001);
        // 权限类型不允许编辑
        boolean permTypeIsSame = dbPermission.getPermType().equals(permission.getPermType());
        ThrowUtils.throwIf(!permTypeIsSame, PermErrorCode.EPERMA016);
        // 权限信息检查
        checkPermission(permission);
        // 编辑权限
        ThrowUtils.throwIf(permission.getVersion() == null || !updateById(permission), BaseErrorCode.ECOREA005);
        // 删除相关缓存
        if (StringUtils.isNotBlank(dbPermission.getPermCode()) || StringUtils.isNotBlank(permission.getPermCode())) {
            removeCache(dbPermission.getPermCode(), permission.getPermCode());
        }
    }

    /**
     * 删除权限
     *
     * @param permId 权限ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @AuditChange(module = "permission", action = "删除", id = "")
    public void deletePermission(Long permId) {
        // 判断权限是否存在
        Permission dbPermission = baseMapper.selectById(permId);
        ThrowUtils.throwIfNull(dbPermission, BaseErrorCode.ECOREA001);
        // 判断是否存在子节点
        Integer permType = dbPermission.getPermType();
        boolean dirOrMenu = PermissionType.DIR.getType().equals(permType) ||
                PermissionType.MENU.getType().equals(permType);
        if (dirOrMenu) {
            Long childCount = baseMapper.selectCount(queryBuild().eq(Permission::getPid, permId));
            ThrowUtils.throwIf(childCount > 0, PermErrorCode.EPERMA017);
        }
        // 删除权限
        ThrowUtils.when(!removeById(permId)).system(BaseErrorCode.SCOREA003);
        roleApi.revokePermission(permId);
        // 删除相关缓存
        if (StringUtils.isNotBlank(dbPermission.getPermCode())) {
            removeCache(dbPermission.getPermCode(), null);
        }
    }

    private List<PermissionVo> putTopPerm(List<PermissionVo> permissionVos) {
        PermissionVo top = new PermissionVo();
        top.setId(PermissionConstants.TOP_PERM_ID);
        top.setPermName(PermissionConstants.TOP_PERM_NAME);
        top.setPermType(PermissionType.DIR.getType());
        top.setChildren(permissionVos == null ? Collections.emptyList() : permissionVos);

        List<PermissionVo> result = new ArrayList<>();
        result.add(top);
        return result;
    }

    private void checkPermission(Permission permission) {
        // 获取上级权限信息
        int parentType = PermissionType.DIR.getType();
        if (permission.getPid() == null || PermissionConstants.TOP_PERM_ID.equals(permission.getPid())) {
            permission.setPid(null);
        } else {
            Permission parentPermission = baseMapper.selectById(permission.getPid());
            ThrowUtils.throwIfNull(parentPermission, PermErrorCode.EPERMA015);
            parentType = parentPermission.getPermType();
            // 移动目录时禁止将自身或子孙节点设为上级。
            Set<Long> visited = new java.util.HashSet<>();
            while (parentPermission != null) {
                Long parentId = parentPermission.getId();
                ThrowUtils.throwIf(parentId.equals(permission.getId()) || !visited.add(parentId), PermErrorCode.EPERMA011);
                Long pid = parentPermission.getPid();
                parentPermission = pid == null ? null : baseMapper.selectById(pid);
            }
        }

        // 赋默认值
        if (PermissionType.DIR.getType().equals(permission.getPermType())) {
            // 目录
            permission.setPermCode(null);
            permission.setCacheable(null);
            permission.setComponentName(null);
            permission.setRouterPath(null);
            ThrowUtils.throwIfNull(permission.getHidden(), PermErrorCode.EPERMA000);
            // 上级信息校验，要求上级只能是目录
            ThrowUtils.throwIf(!PermissionType.DIR.getType().equals(parentType), PermErrorCode.EPERMA011);
        } else if (PermissionType.MENU.getType().equals(permission.getPermType())) {
            // 菜单
            permission.setPermCode(StringUtils.isBlank(permission.getPermCode()) ? null : permission.getPermCode());
            // 参数校验
            ThrowUtils.throwIfNull(permission.getHidden(), PermErrorCode.EPERMA000);
            ThrowUtils.throwIfNull(permission.getCacheable(), PermErrorCode.EPERMA001);

            String routerPath = permission.getRouterPath();
            ThrowUtils.throwIfBlank(routerPath, PermErrorCode.EPERMA002);
            ThrowUtils.throwIf(java.util.Arrays.asList("/", "/login", "/dashboard", "/403", "/404", "/forceUpdatePass", "/user/center", "/user/search").contains(routerPath)
                || routerPath.startsWith("/redirect/") || !routerPath.startsWith("/") || !routerPath.substring(1).matches(RegexUtils.Regex.ROUTE_REGEX), PermErrorCode.EPERMA003);
            ThrowUtils.throwIf(checkRouterPathExist(permission), PermErrorCode.EPERMA004);
            if (permission.getPermCode() != null) {
                ThrowUtils.throwIf(checkPermCodeExist(permission), PermErrorCode.EPERMA008);
            }
            ThrowUtils.throwIfBlank(permission.getComponentName(), PermErrorCode.EPERMA009);
            ThrowUtils.throwIf(baseMapper.exists(queryBuild().eq(Permission::getComponentName, permission.getComponentName())
                .ne(permission.getId() != null, Permission::getId, permission.getId())), PermErrorCode.EPERMA010);
            // 上级信息校验，要求上级只能是目录或空
            ThrowUtils.throwIf(!PermissionType.DIR.getType().equals(parentType), PermErrorCode.EPERMA013);
        } else if (PermissionType.LINK.getType().equals(permission.getPermType())) {
            // 外链
            permission.setPermCode(null);
            permission.setCacheable(null);
            permission.setComponentName(null);
            // 参数校验
            String routerPath = permission.getRouterPath();
            ThrowUtils.throwIfBlank(routerPath, PermErrorCode.EPERMA005);
            ThrowUtils.throwIf(!routerPath.matches("^https?://.+$"), PermErrorCode.EPERMA006);
            ThrowUtils.throwIfNull(permission.getHidden(), PermErrorCode.EPERMA000);
            // 上级信息校验，要求上级只能是目录
            ThrowUtils.throwIf(!PermissionType.DIR.getType().equals(parentType), PermErrorCode.EPERMA012);
        } else if (PermissionType.BTN.getType().equals(permission.getPermType())) {
            // 按钮
            permission.setIcon(null);
            permission.setHidden(null);
            permission.setCacheable(null);
            permission.setRouterPath(null);
            permission.setComponentName(null);
            // 参数校验，权限编码校验，权限编码不能重复
            ThrowUtils.throwIfBlank(permission.getPermCode(), PermErrorCode.EPERMA007);
            ThrowUtils.throwIf(checkPermCodeExist(permission), PermErrorCode.EPERMA008);
            // 上级信息校验，要求上级只能是菜单或目录或空
            boolean dirOrMenu = PermissionType.DIR.getType().equals(parentType) ||
                    PermissionType.MENU.getType().equals(parentType);
            ThrowUtils.throwIf(!dirOrMenu, PermErrorCode.EPERMA014);
        } else {
            ThrowUtils.system(BaseErrorCode.SCOREB003);
        }
    }

    private boolean checkPermCodeExist(Permission permission) {
        if (permission.getPermCode() != null) {
            LambdaQueryWrapper<Permission> queryWrapper = queryBuild().eq(Permission::getPermCode, permission.getPermCode());
            if (permission.getId() != null) {
                queryWrapper.ne(Permission::getId, permission.getId());
            }
            return baseMapper.exists(queryWrapper);
        }
        return false;
    }

    private boolean checkRouterPathExist(Permission permission) {
        if (permission.getRouterPath() != null) {
            LambdaQueryWrapper<Permission> queryWrapper = queryBuild().eq(Permission::getRouterPath, permission.getRouterPath());
            if (permission.getId() != null) {
                queryWrapper.ne(Permission::getId, permission.getId());
            }
            return baseMapper.exists(queryWrapper);
        }
        return false;
    }

    private Map<Long, Set<Long>> parsePermPidGroupMap(Map<Long, List<PermissionVo>> permPidGroupMap) {
        Map<Long, Set<Long>> result = new HashMap<>(permPidGroupMap.size());
        for (Long pid : permPidGroupMap.keySet()) {
            Set<Long> ids = new HashSet<>();
            for (PermissionVo permissionVo : permPidGroupMap.get(pid)) {
                ids.add(permissionVo.getId());
            }
            result.put(pid, ids);
        }
        return result;
    }

    private void fetchPermVoChildren(List<PermissionVo> permList, Map<Long, List<PermissionVo>> permPidGroupMap) {
        if (permList != null && !permList.isEmpty()) {
            for (PermissionVo perm : permList) {
                List<PermissionVo> childrenList = permPidGroupMap.get(perm.getId());
                fetchPermVoChildren(childrenList, permPidGroupMap);
                perm.setChildren(childrenList);
            }
        }
    }

    private void removeCache(String oldPermCode, String newPermCode) {
        SecurityUserCache.invalidateAll();
        for (String code : new HashSet<>(Arrays.asList(oldPermCode, newPermCode))) {
            if (StringUtils.isBlank(code)) {
                continue;
            }
            Resource resource = baseMapper.selectResourceByPermCode(code);
            if (resource != null) {
                String uri = resource.getResourceUri();
                String method = resource.getResourceMethod();
                SecurityCacheInvalidation.afterCommit(() -> clearResourceCache(uri, method));
            }
        }
    }

    private void clearResourceCache(String uri, String method) {
        try {
            resourceCacheService.clearCache(uri, method);
            GlobalCache.remove(String.format(BaseConst.GlobalCacheKey.resourceRoles.getKey(), uri, method));
        } catch (RuntimeException ex) {
            log.error("清理权限缓存失败 " + method + " " + uri, ex);
        }
    }
}
