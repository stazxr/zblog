package com.github.stazxr.zblog.log.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 已采集请求的阶段时间与语句统计。 */
@TableName("log_request_stage")
public class LogRequestStage implements Serializable {
    private static final long serialVersionUID = 1L;

    /** TRACE_ID */
    @com.baomidou.mybatisplus.annotation.TableId(value = "TRACE_ID", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private String traceId;

    /** RECEIVED */
    private Long received;

    /** AUTHENTICATED */
    private Long authenticated;

    /** AUTHORIZED */
    private Long authorized;

    /** HANDLED */
    private Long handled;

    /** SQL_COUNT */
    private Integer sqlCount;

    /** SQL_MS */
    private Long sqlMs;

    /** REPEATED */
    private Integer repeated;

    /** @return TRACE_ID */
    public String getTraceId() {
        return traceId;
    }

    /** @param traceId TRACE_ID */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /** @return RECEIVED */
    public Long getReceived() {
        return received;
    }

    /** @param received RECEIVED */
    public void setReceived(Long received) {
        this.received = received;
    }

    /** @return AUTHENTICATED */
    public Long getAuthenticated() {
        return authenticated;
    }

    /** @param authenticated AUTHENTICATED */
    public void setAuthenticated(Long authenticated) {
        this.authenticated = authenticated;
    }

    /** @return AUTHORIZED */
    public Long getAuthorized() {
        return authorized;
    }

    /** @param authorized AUTHORIZED */
    public void setAuthorized(Long authorized) {
        this.authorized = authorized;
    }

    /** @return HANDLED */
    public Long getHandled() {
        return handled;
    }

    /** @param handled HANDLED */
    public void setHandled(Long handled) {
        this.handled = handled;
    }

    /** @return SQL_COUNT */
    public Integer getSqlCount() {
        return sqlCount;
    }

    /** @param sqlCount SQL_COUNT */
    public void setSqlCount(Integer sqlCount) {
        this.sqlCount = sqlCount;
    }

    /** @return SQL_MS */
    public Long getSqlMs() {
        return sqlMs;
    }

    /** @param sqlMs SQL_MS */
    public void setSqlMs(Long sqlMs) {
        this.sqlMs = sqlMs;
    }

    /** @return REPEATED */
    public Integer getRepeated() {
        return repeated;
    }

    /** @param repeated REPEATED */
    public void setRepeated(Integer repeated) {
        this.repeated = repeated;
    }
}
