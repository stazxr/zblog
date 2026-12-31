package com.github.stazxr.zblog.permission.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.github.stazxr.zblog.core.base.BaseEntity;
import com.github.stazxr.zblog.foundation.router.Resource;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterExtLevel;
import com.github.stazxr.zblog.foundation.router.RouterLevel;

import java.util.List;
import java.util.Objects;

/**
 * 系统权限
 *
 * @author SunTao
 * @since 2020-11-15
 */
@TableName("permission")
public class Permission extends BaseEntity {
    private static final long serialVersionUID = 1439040306321618231L;

    /**
     * 权限ID
     */
    @TableId
    private Long id;

    /**
     * 上级权限ID
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Long pid;

    /**
     * 权限名称
     */
    private String permName;

    /**
     * 权限编码（应与路由中的编码保持一致，否则找不到权限可以访问的接口列表）
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#DIR},
     *  权限编码为 NULL
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#MENU},
     *  权限编码为路由编码或 NULL
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#BTN},
     *  权限编码则为路由编码
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#LINK},
     *  权限编码则为 NULL
     * </li>
     *
     * @see Router#code() 路由(接口)配置, 配置接口的访问规则
     * @see Resource#getResourceCode() 系统会将路由配置转为资源信息
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String permCode;

    /**
     * 权限类型
     *
     * <p>
     * 配置规则:
     * <li>目录: 目录的上级只能是目录或 NULL, 目录的下级只能是目录或菜单或外链</li>
     * <li>菜单: 菜单的上级只能是目录, 下级只能是按钮</li>
     * <li>按钮: 按钮上级只能是菜单 或 NULL, 没有下级</li>
     * <li>外链: 外链上级只能是目录 或 NULL, 没有下级</li>
     * </p>
     *
     * @see com.github.stazxr.zblog.permission.domain.enums.PermissionType
     */
    private Integer permType;

    /**
     * 权限访问级别（可在服务运行后动态修改权限的访问级别）
     *
     * @see RouterLevel
     * @see RouterExtLevel
     * @see Router#level()
     * @see Resource#getResourceLevel()
     */
    private Integer permLevel;

    /**
     * 组件名称
     *
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#DIR}:
     *  组件名称为 NULL
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#MENU}:
     *  组件名称为前端 Vue 组件的名称, 即 name 属性对应值，eg: User
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#BTN}:
     *  组件名称为 NULL
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#LINK}:
     *  组件名称为 NULL
     * </li>
     */
    private String componentName;

    /**
     * 路由地址 eg: xxx 或 xxx:${val} (非斜杠开头) TODO ${val} 待测试可行性 20250912
     *
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#DIR}
     *  浏览器访问地址中的路径
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#MENU}
     *  浏览器访问地址中的路径
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#BTN}
     *  前端路由地址为 NULL
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#LINK}
     *  前端路由地址为外链URL
     * </li>
     */
    private String routerPath;

    /**
     * 权限图标
     *
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#DIR}:
     *  图标名称, 跟前端一致
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#MENU}:
     *  图标名称, 跟前端一致
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#BTN}:
     *  权限图标为 NULL
     * </li>
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#LINK}:
     *  图标名称, 跟前端一致
     * </li>
     */
    private String icon;

    /**
     * 权限排序，默认99999
     */
    private Integer sort;

    /**
     * 是否缓存
     *
     * <li>前端缓存功能, 配置为 true, 重新访问打开的页面不会重新加载页面,
     *  只有菜单配置 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#MENU} 才会生效
     * </li>
     */
    private Boolean cacheable;

    /**
     * 是否隐藏
     *
     * <li>如果是 {@link com.github.stazxr.zblog.permission.domain.enums.PermissionType#BTN} 则为 NULL
     */
    private Boolean hidden;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 是否删除
     */
    @TableLogic
    private Boolean deleted;

    /**
     * 子集列表
     */
    @JsonIgnore
    @TableField(exist = false)
    private List<Permission> children;

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Permission other = (Permission) obj;
        return id != null && id.equals(other.getId());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPid() {
        return pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }

    public String getPermName() {
        return permName;
    }

    public void setPermName(String permName) {
        this.permName = permName;
    }

    public String getPermCode() {
        return permCode;
    }

    public void setPermCode(String permCode) {
        this.permCode = permCode;
    }

    public Integer getPermType() {
        return permType;
    }

    public void setPermType(Integer permType) {
        this.permType = permType;
    }

    public Integer getPermLevel() {
        return permLevel;
    }

    public void setPermLevel(Integer permLevel) {
        this.permLevel = permLevel;
    }

    public String getComponentName() {
        return componentName;
    }

    public void setComponentName(String componentName) {
        this.componentName = componentName;
    }

    public String getRouterPath() {
        return routerPath;
    }

    public void setRouterPath(String routerPath) {
        this.routerPath = routerPath;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Boolean getCacheable() {
        return cacheable;
    }

    public void setCacheable(Boolean cacheable) {
        this.cacheable = cacheable;
    }

    public Boolean getHidden() {
        return hidden;
    }

    public void setHidden(Boolean hidden) {
        this.hidden = hidden;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public List<Permission> getChildren() {
        return children;
    }

    public void setChildren(List<Permission> children) {
        this.children = children;
    }
}
