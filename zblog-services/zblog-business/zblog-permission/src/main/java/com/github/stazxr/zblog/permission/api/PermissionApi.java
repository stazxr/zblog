package com.github.stazxr.zblog.permission.api;

import com.github.stazxr.zblog.permission.domain.vo.MenuVo;

import java.util.List;
import java.util.Set;

/** 登录授权与菜单查询 */
public interface PermissionApi {
    /**
     * 查询用户有效权限编码
     *
     * @param userId 用户编号
     * @param admin 是否为系统最高管理员
     * @return 权限编码集合
     */
    Set<String> codesForUser(Long userId, boolean admin);

    /**
     * 构建当前用户的菜单树
     *
     * @return 可见菜单
     */
    List<MenuVo> queryUserMenuTree();
}
