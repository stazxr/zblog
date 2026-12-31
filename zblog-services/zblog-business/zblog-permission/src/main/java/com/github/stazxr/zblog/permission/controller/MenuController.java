package com.github.stazxr.zblog.permission.controller;

import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.permission.domain.vo.MenuVo;
import com.github.stazxr.zblog.permission.service.MenuService;
import com.github.stazxr.zblog.core.base.BaseConst;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 菜单管理
 *
 * @author SunTao
 * @since 2024-12-01
 */
@RestController
@RequestMapping("/api/menu")
@Api(value = "MenuController", tags = { "菜单管理" })
public class MenuController {
    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    /**
     * 查询用户菜单列表（树）
     *
     * @return {@link List<MenuVo>} 返回构建后的用户菜单树
     * @see MenuService#queryUserMenuTree() 用于构建用户菜单树的业务逻辑方法
     */
    @Deprecated // 接口已下线，不在对外提供单独获取用户菜单的接口
    @GetMapping(value = "/queryUserMenuTree")
    @ApiOperation(value = "查询用户菜单列表（树）")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询用户菜单列表（树）", code = "MENUQ001", level = RouterLevel.PUBLIC, remark = "接口于5.0版本已下线，不在提供单独获取用户菜单的接口")
    public List<MenuVo> queryUserMenuTree() {
        return menuService.queryUserMenuTree();
    }
}
