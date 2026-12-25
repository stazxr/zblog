package com.github.stazxr.zblog.log.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 慢 SQL 和执行异常。 */
@TableName("log_sql_sample")
public class LogSqlSample implements Serializable {
    private static final long serialVersionUID = 1L;

    /** ID */
    @com.baomidou.mybatisplus.annotation.TableId(value = "ID", type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    private Long id;

    /** TRACE_ID */
    private String traceId;

    /** MAPPER_ID */
    private String mapperId;

    /** TEMPLATE */
    private String template;

    /** COST_MS */
    private Long costMs;

    /** SUCCESS */
    private Integer success;

    /** EVENT_TIME */
    private java.time.LocalDateTime eventTime;

    /** @return ID */
    public Long getId() {
        return id;
    }

    /** @param id ID */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return TRACE_ID */
    public String getTraceId() {
        return traceId;
    }

    /** @param traceId TRACE_ID */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /** @return MAPPER_ID */
    public String getMapperId() {
        return mapperId;
    }

    /** @param mapperId MAPPER_ID */
    public void setMapperId(String mapperId) {
        this.mapperId = mapperId;
    }

    /** @return TEMPLATE */
    public String getTemplate() {
        return template;
    }

    /** @param template TEMPLATE */
    public void setTemplate(String template) {
        this.template = template;
    }

    /** @return COST_MS */
    public Long getCostMs() {
        return costMs;
    }

    /** @param costMs COST_MS */
    public void setCostMs(Long costMs) {
        this.costMs = costMs;
    }

    /** @return SUCCESS */
    public Integer getSuccess() {
        return success;
    }

    /** @param success SUCCESS */
    public void setSuccess(Integer success) {
        this.success = success;
    }

    /** @return EVENT_TIME */
    public java.time.LocalDateTime getEventTime() {
        return eventTime;
    }

    /** @param eventTime EVENT_TIME */
    public void setEventTime(java.time.LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }
}
