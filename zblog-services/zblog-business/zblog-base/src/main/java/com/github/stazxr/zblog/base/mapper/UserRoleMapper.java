package com.github.stazxr.zblog.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.stazxr.zblog.base.domain.dto.UserRoleDto;
import com.github.stazxr.zblog.base.domain.entity.UserRoleRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户角色数据层
 *
 * @author SunTao
 * @since 2022-01-14
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRoleRelation> {
    /**
     * 根据角色序列删除中间数据
     *
     * @param roleId 角色序列
     */
    void deleteByRoleIdSoft(@Param("roleId") Long roleId);

    /**
     * 根据角色序列删除中间数据
     *
     * @param roleId 角色序列
     */
    void deleteByRoleIdHard(@Param("roleId") Long roleId);

    /**
     * 根据用户序列删除中间数据（软删除）
     *
     * @param userId 用户序列
     */
    void deleteByUserIdSoft(Long userId);

    /**
     * 根据用户序列删除中间数据（硬删除）
     *
     * @param userId 用户序列
     */
    void deleteByUserIdHard(Long userId);

    /**
     * 批量删除用户角色信息
     *
     * @param userRoleDto 角色 - 用户对应信息
     */
    void batchDeleteUserRole(UserRoleDto userRoleDto);

    /**
     * 根据roleId查询UserId列表
     *
     * @param roleId 角色id
     * @return 用户id列表
     */
    List<Long> selectUserIdsByRoleId(@Param("roleId") Long roleId);
}
