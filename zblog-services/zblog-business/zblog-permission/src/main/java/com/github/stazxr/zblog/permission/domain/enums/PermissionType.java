package com.github.stazxr.zblog.permission.domain.enums;

/**
 * 权限类型
 *
 * @author SunTao
 * @since 2020-11-15
 */
public enum PermissionType {
    /**
     * 目录
     */
    DIR(1),

    /**
     * 菜单
     */
    MENU(2),

    /**
     * 按钮
     */
    BTN(3),

    /**
     * 外链
     */
    LINK(4);

    private final Integer type;

    PermissionType(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }
}
