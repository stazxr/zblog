package com.github.stazxr.zblog.role.constant;

/** 系统保留角色编码 */
public final class RoleCodes {
    private RoleCodes() {
    }

    /**
     * 角色：ROLE_OPEN（权限包含该角色，代表权限可以匿名访问）
     */
    public static final String OPEN = "ROLE_OPEN";

    /**
     * 角色：ROLE_PUBLIC（权限包含该角色，代表权限登录后就可以访问）
     */
    public static final String PUBLIC = "ROLE_PUBLIC";

    /**
     * 角色：ROLE_FORBIDDEN（权限包含该角色，代表权限被禁止访问，只有内置管理员可以访问）
     */
    public static final String FORBIDDEN = "ROLE_FORBIDDEN";

    /**
     * 角色：ROLE_NONE（不存在角色可以访问该接口）
     */
    public static final String NONE = "ROLE_NONE";

    /**
     * 角色：ROLE_NULL（接口不存在，不允许访问）
     */
    public static final String NULL = "ROLE_NULL";

    /**
     * 角色：ROLE_NO_TEST（此角色标记的资源不允许测试用户访问）
     */
    public static final String NO_TEST = "ROLE_NO_TEST";
}
