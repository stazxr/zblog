package com.github.stazxr.zblog.user.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 用户密码更新记录
 *
 * @author SunTao
 * @since 2022-08-03
 */
@TableName("user_pass_log")
public class UserPassLog {
    /**
     * 主键
     */
    @TableId
    private Long id;

    /**
     * 用户编码
     */
    private Long userId;

    /**
     * 密码
     */
    private String password;

    /**
     * 密码修改时间
     */
    private LocalDateTime changePasswordTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getChangePasswordTime() {
        return changePasswordTime;
    }

    public void setChangePasswordTime(LocalDateTime changePasswordTime) {
        this.changePasswordTime = changePasswordTime;
    }
}
