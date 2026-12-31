package com.github.stazxr.zblog.friendlink.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 友链健康检测信息
 *
 * @author SunTao
 * @since 2026-08-31
 */
@TableName("friend_link_health")
public class FriendLinkHealth implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 友链id
     */
    @TableId
    private Long linkId;

    /**
     * 检测状态
     */
    private Boolean status;

    /**
     * 连续失败次数
     */
    private Integer failCount;

    /**
     * 最后检测时间
     */
    private LocalDateTime lastCheckTime;

    /**
     * 最后成功时间
     */
    private LocalDateTime lastSuccessTime;

    /**
     * 最后失败时间
     */
    private LocalDateTime lastFailTime;

    /**
     * 响应耗时ms
     */
    private Long responseTime;

    /**
     * HTTP状态码
     */
    private Integer httpStatus;

    /**
     * 错误信息
     */
    private String errorMsg;

    public Long getLinkId() {
        return linkId;
    }

    public void setLinkId(Long linkId) {
        this.linkId = linkId;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public Integer getFailCount() {
        return failCount;
    }

    public void setFailCount(Integer failCount) {
        this.failCount = failCount;
    }

    public LocalDateTime getLastCheckTime() {
        return lastCheckTime;
    }

    public void setLastCheckTime(LocalDateTime lastCheckTime) {
        this.lastCheckTime = lastCheckTime;
    }

    public LocalDateTime getLastSuccessTime() {
        return lastSuccessTime;
    }

    public void setLastSuccessTime(LocalDateTime lastSuccessTime) {
        this.lastSuccessTime = lastSuccessTime;
    }

    public LocalDateTime getLastFailTime() {
        return lastFailTime;
    }

    public void setLastFailTime(LocalDateTime lastFailTime) {
        this.lastFailTime = lastFailTime;
    }

    public Long getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Long responseTime) {
        this.responseTime = responseTime;
    }

    public Integer getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(Integer httpStatus) {
        this.httpStatus = httpStatus;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }
}
