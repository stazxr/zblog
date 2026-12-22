package com.github.stazxr.zblog.foundation.security;

import com.github.stazxr.zblog.foundation.security.core.SecurityRole;
import com.github.stazxr.zblog.foundation.security.core.SecurityUser;
import com.github.stazxr.zblog.foundation.security.core.UserType;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Security 工具类
 *
 * @author SunTao
 * @since 2024-11-26
 */
public final class SecurityUtils {
    private SecurityUtils() {
    }

    /**
     * 获取 Authentication
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 判断是否已登录
     */
    public static boolean isAuthenticated() {
        Authentication authentication = getAuthentication();
        return authentication != null &&
                authentication.isAuthenticated() &&
                !(authentication instanceof AnonymousAuthenticationToken);
    }

    /**
     * 获取当前登录的用户信息
     * <p>
     * 该方法会从Spring Security的上下文中获取当前认证的用户信息（UserDetails）。如果用户未登录，
     * 会抛出InsufficientAuthenticationException异常。
     * </p>
     *
     * @param <T> 用户类型，必须是实现了 {@link SecurityUser} 的类型
     * @return 当前登录用户的UserDetails对象
     * @throws InsufficientAuthenticationException 如果用户未登录
     */
    @SuppressWarnings("unchecked")
    public static <T extends SecurityUser> T getLoginUser() {
        SecurityUser user = getAuthenticatedUser();
        if (user == null || user.getId() == null || user.getId() <= 0
                || user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new InsufficientAuthenticationException("登录状态已失效，请重新登录");
        }
        return (T) user;
    }

    /**
     * 获取当前登录用户的用户ID
     *
     * @return 当前登录用户的ID
     */
    public static Long getLoginId() {
        return getLoginUser().getId();
    }

    /**
     * 获取当前登录用户的用户名
     *
     * @return 当前登录用户的用户名
     */
    public static String getUserName() {
        return getLoginUser().getUsername();
    }

    /**
     * 系统最高管理员按用户类型判断，与角色编码无关
     *
     * @return 是否系统管理员
     */
    public static boolean isAdmin() {
        SecurityUser user = getAuthenticatedUser();
        return user != null && UserType.ADMIN_USER.getType().equals(user.getUserType());
    }

    /**
     * 判断用户是否拥有角色，支持 ADMIN 和 ROLE_ADMIN 两种写法
     *
     * @param role 角色编码
     * @return 是否拥有指定角色
     */
    public static boolean hasRole(String role) {
        SecurityUser user = getAuthenticatedUser();
        if (user == null || role == null || role.trim().isEmpty()) {
            return false;
        }
        if (isAdmin()) {
            return true;
        }
        String code = role.trim();
        String roleCode = code.startsWith("ROLE_") ? code : "ROLE_" + code;
        for (SecurityRole authority : user.getAuthorities()) {
            if (Boolean.TRUE.equals(authority.isEnabled()) && roleCode.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否具有任一角色
     *
     * @param roles 角色编码清单
     * @return 是否拥有任一角色
     */
    public static boolean hasAnyRole(String... roles) {
        if (roles != null) {
            for (String role : roles) {
                if (hasRole(role)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 判断是否具有指定权限，最高管理员无需授权
     *
     * @param permission 权限编码
     * @return 是否具有指定权限
     */
    public static boolean hasPermission(String permission) {
        SecurityUser user = getAuthenticatedUser();
        return user != null && permission != null && !permission.trim().isEmpty()
                && (isAdmin() || user.getPerms().contains(permission.trim()));
    }

    /**
     * 判断是否具有任一权限
     *
     * @param permissions 权限编码清单
     * @return 是否具有任一权限
     */
    public static boolean hasAnyPermission(String... permissions) {
        if (permissions != null) {
            for (String permission : permissions) {
                if (hasPermission(permission)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 判断是否具有全部权限，空列表不放行
     *
     * @param permissions 权限编码清单
     * @return 是否具有全部权限
     */
    public static boolean hasAllPermissions(String... permissions) {
        if (permissions == null || permissions.length == 0) {
            return false;
        }
        for (String permission : permissions) {
            if (!hasPermission(permission)) {
                return false;
            }
        }
        return true;
    }

    private static SecurityUser getAuthenticatedUser() {
        if (!isAuthenticated()) {
            return null;
        }
        Object principal = getAuthentication().getPrincipal();
        return principal instanceof SecurityUser ? (SecurityUser) principal : null;
    }
}
