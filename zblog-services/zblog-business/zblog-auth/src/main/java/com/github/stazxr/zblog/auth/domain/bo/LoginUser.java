package com.github.stazxr.zblog.auth.domain.bo;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.user.domain.entity.User;
import com.github.stazxr.zblog.permission.domain.vo.MenuVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

/**
 * 登录用户信息
 *
 * @author SunTao
 * @since 2026-05-23
 */
@ApiModel("登录用户信息")
public class LoginUser implements Serializable {
    private static final long serialVersionUID = 7908166496446814773L;

    /**
     * 用户基础信息
     */
    @ApiModelProperty("用户基础信息")
    private User user;

    /**
     * 用户权限列表
     */
    @ApiModelProperty("用户权限列表")
    private List<String> perms;

    /**
     * 用户菜单列表
     */
    @ApiModelProperty("用户菜单列表")
    private List<MenuVo> menus;

    private ObjectNode adminConfig;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<String> getPerms() {
        return perms;
    }

    public void setPerms(List<String> perms) {
        this.perms = perms;
    }

    public List<MenuVo> getMenus() {
        return menus;
    }

    public void setMenus(List<MenuVo> menus) {
        this.menus = menus;
    }

    public ObjectNode getAdminConfig() {
        return adminConfig;
    }

    public void setAdminConfig(ObjectNode adminConfig) {
        this.adminConfig = adminConfig;
    }
}
