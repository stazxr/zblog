package com.github.stazxr.zblog.log.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 离线日志历史，常规列表不查询。 */
@TableName("log_history")
public class LogHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 来源表 */
    private String sourceTable;

    /** 原始主键 */
    private Long sourceId;

    /** 原始日期 */
    private java.time.LocalDate sourceDay;

    /** 发生时间 */
    private java.time.LocalDateTime eventTime;

    /** 请求流水号 */
    private String traceId;

    /** 原始行 JSON */
    private String payload;

    /** 归档时间 */
    private java.time.LocalDateTime archivedAt;

    /** @return 来源表 */
    public String getSourceTable() {
        return sourceTable;
    }

    /** @param sourceTable 来源表 */
    public void setSourceTable(String sourceTable) {
        this.sourceTable = sourceTable;
    }

    /** @return 原始主键 */
    public Long getSourceId() {
        return sourceId;
    }

    /** @param sourceId 原始主键 */
    public void setSourceId(Long sourceId) {
        this.sourceId = sourceId;
    }

    /** @return 原始日期 */
    public java.time.LocalDate getSourceDay() {
        return sourceDay;
    }

    /** @param sourceDay 原始日期 */
    public void setSourceDay(java.time.LocalDate sourceDay) {
        this.sourceDay = sourceDay;
    }

    /** @return 发生时间 */
    public java.time.LocalDateTime getEventTime() {
        return eventTime;
    }

    /** @param eventTime 发生时间 */
    public void setEventTime(java.time.LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }

    /** @return 请求流水号 */
    public String getTraceId() {
        return traceId;
    }

    /** @param traceId 请求流水号 */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /** @return 原始行 JSON */
    public String getPayload() {
        return payload;
    }

    /** @param payload 原始行 JSON */
    public void setPayload(String payload) {
        this.payload = payload;
    }

    /** @return 归档时间 */
    public java.time.LocalDateTime getArchivedAt() {
        return archivedAt;
    }

    /** @param archivedAt 归档时间 */
    public void setArchivedAt(java.time.LocalDateTime archivedAt) {
        this.archivedAt = archivedAt;
    }
}
