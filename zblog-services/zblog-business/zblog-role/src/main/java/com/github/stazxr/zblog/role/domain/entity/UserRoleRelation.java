package com.github.stazxr.zblog.role.domain.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * 用户角色
 *
 * @author SunTao
 * @since 2021-01-03
 */
@TableName("user_role_relation")
public class UserRoleRelation implements Serializable {
    private static final long serialVersionUID = 2721485954618944620L;

    /**
     * 用户序列
     */
    private Long userId;

    /**
     * 角色序列
     */
    private Long roleId;

    /**
     * 是否有效
     */
    @TableLogic
    private Boolean deleted;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}
