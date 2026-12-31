package com.github.stazxr.zblog.governance.domain.dto;

import javax.validation.constraints.Min;

import javax.validation.constraints.NotNull;

/** 接口异常告警策略 */
public class LogAlertDto {
    /** 策略版本 */
    @NotNull(message = "{LOCK_VERSION_REQUIRED}")
    @Min(value = 0, message = "{CONFIG_VERSION_INVALID}")
    private Integer version;

    /** 启用告警 */
    private boolean enabled;

    /** 发送恢复通知 */
    private boolean recovery;

    /** 单接口失败次数 */
    private int threshold;

    /** 同一错误码在统计窗口内的失败次数，零表示关闭。 */
    private int errorCodeThreshold = 10;

    /** 统计窗口分钟数 */
    private int minutes;

    /** 重复提醒间隔分钟数 */
    private int cooldown;

    /** 站内收件用户编号 */
    private String userId;

    /** 可选邮件地址 */
    private String email;

    /** @return 策略版本 */
    public Integer getVersion() {
        return version;
    }

    /** @param version 策略版本 */
    public void setVersion(Integer version) {
        this.version = version;
    }

    /** @return 启用告警 */
    public boolean getEnabled() {
        return enabled;
    }

    /** @param enabled 启用告警 */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** @return 发送恢复通知 */
    public boolean getRecovery() {
        return recovery;
    }

    /** @param recovery 发送恢复通知 */
    public void setRecovery(boolean recovery) {
        this.recovery = recovery;
    }

    /** @return 单接口失败次数 */
    public int getThreshold() {
        return threshold;
    }

    /** @param threshold 单接口失败次数 */
    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    /** @return 统计窗口分钟数 */
    public int getMinutes() {
        return minutes;
    }

    /** @param minutes 统计窗口分钟数 */
    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    /** @return 重复提醒间隔分钟数 */
    public int getCooldown() {
        return cooldown;
    }

    /** @param cooldown 重复提醒间隔分钟数 */
    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    /** @return 站内收件用户编号 */
    public String getUserId() {
        return userId;
    }

    /** @param userId 站内收件用户编号 */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /** @return 可选邮件地址 */
    public String getEmail() {
        return email;
    }

    /** @param email 可选邮件地址 */
    public void setEmail(String email) {
        this.email = email;
    }

    /** 慢接口次数 */
    private int slowThreshold;

    /** @return 慢接口次数 */
    public int getSlowThreshold() {
        return slowThreshold;
    }

    /** @param slowThreshold 慢接口次数 */
    public void setSlowThreshold(int slowThreshold) {
        this.slowThreshold = slowThreshold;
    }

    /** 单 IP 登录失败次数 */
    private int loginThreshold;

    /** @return 单 IP 登录失败次数 */
    public int getLoginThreshold() {
        return loginThreshold;
    }

    /** @param loginThreshold 单 IP 登录失败次数 */
    public void setLoginThreshold(int loginThreshold) {
        this.loginThreshold = loginThreshold;
    }

    /** 队列积压条数 */
    private int queueThreshold;

    /** @return 队列积压条数 */
    public int getQueueThreshold() {
        return queueThreshold;
    }

    /** @param queueThreshold 队列积压条数 */
    public void setQueueThreshold(int queueThreshold) {
        this.queueThreshold = queueThreshold;
    }

    /** 日志丢弃增量 */
    private int dropThreshold;

    /** @return 日志丢弃增量 */
    public int getDropThreshold() {
        return dropThreshold;
    }

    /** @param dropThreshold 日志丢弃增量 */
    public void setDropThreshold(int dropThreshold) {
        this.dropThreshold = dropThreshold;
    }

    /** 剩余磁盘低于（MB） */
    private int diskThreshold;

    /** @return 剩余磁盘低于（MB） */
    public int getDiskThreshold() {
        return diskThreshold;
    }

    /** @param diskThreshold 剩余磁盘低于（MB） */
    public void setDiskThreshold(int diskThreshold) {
        this.diskThreshold = diskThreshold;
    }

    /** 归档失败次数 */
    private int archiveThreshold;

    /** @return 归档失败次数 */
    public int getArchiveThreshold() {
        return archiveThreshold;
    }

    /** @param archiveThreshold 归档失败次数 */
    public void setArchiveThreshold(int archiveThreshold) {
        this.archiveThreshold = archiveThreshold;
    }

    /** @return 同一错误码告警阈值 */
    public int getErrorCodeThreshold() {
        return errorCodeThreshold;
    }

    /** @param errorCodeThreshold 同一错误码告警阈值 */
    public void setErrorCodeThreshold(int errorCodeThreshold) {
        this.errorCodeThreshold = errorCodeThreshold;
    }
}
