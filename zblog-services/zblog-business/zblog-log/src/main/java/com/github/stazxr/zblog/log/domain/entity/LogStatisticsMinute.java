package com.github.stazxr.zblog.log.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 采样前分钟汇总。 */
@TableName("log_statistics_minute")
public class LogStatisticsMinute implements Serializable {
    private static final long serialVersionUID = 1L;

    /** BUCKET */
    private java.time.LocalDateTime bucket;

    /** CODE */
    private String code;

    /** TITLE */
    private String title;

    /** CALLS */
    private Long calls;

    /** ERRORS */
    private Long errors;

    /** OPERATIONS */
    private Long operations;

    /** TOTAL_MS */
    private Long totalMs;

    /** SLOW_COUNT */
    private Long slowCount;

    /** @return BUCKET */
    public java.time.LocalDateTime getBucket() {
        return bucket;
    }

    /** @param bucket BUCKET */
    public void setBucket(java.time.LocalDateTime bucket) {
        this.bucket = bucket;
    }

    /** @return CODE */
    public String getCode() {
        return code;
    }

    /** @param code CODE */
    public void setCode(String code) {
        this.code = code;
    }

    /** @return TITLE */
    public String getTitle() {
        return title;
    }

    /** @param title TITLE */
    public void setTitle(String title) {
        this.title = title;
    }

    /** @return CALLS */
    public Long getCalls() {
        return calls;
    }

    /** @param calls CALLS */
    public void setCalls(Long calls) {
        this.calls = calls;
    }

    /** @return ERRORS */
    public Long getErrors() {
        return errors;
    }

    /** @param errors ERRORS */
    public void setErrors(Long errors) {
        this.errors = errors;
    }

    /** @return OPERATIONS */
    public Long getOperations() {
        return operations;
    }

    /** @param operations OPERATIONS */
    public void setOperations(Long operations) {
        this.operations = operations;
    }

    /** @return TOTAL_MS */
    public Long getTotalMs() {
        return totalMs;
    }

    /** @param totalMs TOTAL_MS */
    public void setTotalMs(Long totalMs) {
        this.totalMs = totalMs;
    }

    /** @return SLOW_COUNT */
    public Long getSlowCount() {
        return slowCount;
    }

    /** @param slowCount SLOW_COUNT */
    public void setSlowCount(Long slowCount) {
        this.slowCount = slowCount;
    }
}
