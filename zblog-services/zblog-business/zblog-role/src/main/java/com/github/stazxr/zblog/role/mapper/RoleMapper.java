package com.github.stazxr.zblog.role.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.stazxr.zblog.core.base.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.foundation.router.Resource;
import com.github.stazxr.zblog.role.domain.dto.query.RoleQueryDto;
import com.github.stazxr.zblog.role.domain.entity.Role;
import com.github.stazxr.zblog.role.domain.vo.RoleVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 角色管理数据层
 *
 * @author SunTao
 * @since 2020-11-15
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
    /**
     * 分页查询角色列表
     *
     * @param page     分页参数
     * @param queryDto 查询参数
     * @return IPage<RoleVo>
     */
    IPage<RoleVo> selectRoleList(@Param("page") Page<RoleVo> page, @Param("query") RoleQueryDto queryDto);

    /**
     * 查询角色详情
     *
     * @param roleId 角色序列
     * @return RoleVo
     */
    RoleVo selectRoleDetail(@Param("roleId") Long roleId);

    /**
     * 获取指定资源的允许访问角色集合。
     *
     * @param requestUri    请求的 URL 路径，表示要访问的资源地址。
     * @param requestMethod 请求的 HTTP 方法类型（例如 GET、POST 等）
     * @return Set<String> 角色编码集合。
     */
    Set<String> selectResourceRoles(@Param("requestUri") String requestUri, @Param("requestMethod") String requestMethod);

    /**
     * 查询角色对应的资源清单
     *
     * @param roleId 角色序列
     * @return List<Resource>
     */
    List<Resource> selectResourceByRoleId(@Param("roleId") Long roleId);

    /**
     * 判断是否存在，忽略逻辑删除
     *
     * @param queryWrapper 查询条件
     * @return boolean
     */
    boolean existsIgnoreDeleted(@Param(Constants.WRAPPER) LambdaQueryWrapper<Role> queryWrapper);

    /**
     * 校验并递增角色版本，防止覆盖其他管理员的授权。
     *
     * @param roleId 角色编号
     * @param version 提交的版本号
     * @return 更新行数
     */
    int advanceVersion(@Param("roleId") Long roleId, @Param("version") Integer version);

    /**
     * 根据 {@code userId} 查询用户角色信息。
     *
     * @param userId 用户 ID
     * @return List<Role> 用户角色列表
     */
    List<Role> selectRolesByUserId(@Param("userId") Long userId);
}
