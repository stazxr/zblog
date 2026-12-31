package com.github.stazxr.zblog.permission.mapper;

import com.github.stazxr.zblog.foundation.router.Resource;
import com.github.stazxr.zblog.permission.domain.dto.query.PermissionQueryDto;
import com.github.stazxr.zblog.permission.domain.entity.Permission;
import com.github.stazxr.zblog.permission.domain.vo.PermCodeVo;
import com.github.stazxr.zblog.permission.domain.vo.PermissionVo;
import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 权限管理数据层
 *
 * @author SunTao
 * @since 2020-11-15
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {
    /**
     * 查询权限列表
     *
     * @param queryDto 查询参数
     * @return List<PermissionVo>
     */
    List<PermissionVo> selectPermList(PermissionQueryDto queryDto);

    /**
     * 查询权限详情
     *
     * @param permId 权限id
     * @return PermissionVo
     */
    PermissionVo selectPermDetail(@Param("permId") Long permId);

    /**
     * 查询权限编码列表
     *
     * @param searchKey 查询条件
     * @return List<PermCodeVo>
     */
    List<PermCodeVo> selectPermCodes(@Param("searchKey") String searchKey);

    /**
     * 根据权限编码查询资源信息
     *
     * @param permCode 权限编码
     * @return Resource
     */
    Resource selectResourceByPermCode(@Param("permCode") String permCode);

    /**
     * 根据权限id查询角色编码列表
     *
     * @param permId 权限id
     * @return List<String> 角色编码列表
     */
    List<String> selectRoleCodesByPermId(@Param("permId") Long permId);

    /**
     * 查询用户有效权限编码，系统最高管理员包含全部资源及独立权限
     *
     * @param userId 用户 ID
     * @param admin 是否为系统最高管理员
     * @return 权限编码集合
     */
    Set<String> selectPermCodesByUserId(@Param("userId") Long userId, @Param("admin") boolean admin);
}
