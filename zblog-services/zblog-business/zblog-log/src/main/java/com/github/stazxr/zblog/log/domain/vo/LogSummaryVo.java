package com.github.stazxr.zblog.log.domain.vo;

/** 已采集请求统计。 */
public class LogSummaryVo {
    /** 请求次数 */
    private Long requests;

    /** 操作次数 */
    private Long operations;

    /** 失败次数 */
    private Long errors;

    /** 平均耗时 */
    private Long averageMs;

    /** 慢接口次数 */
    private Long slowCount;

    /** @return 请求次数 */
    public Long getRequests() {
        return requests;
    }

    /** @param requests 请求次数 */
    public void setRequests(Long requests) {
        this.requests = requests;
    }

    /** @return 操作次数 */
    public Long getOperations() {
        return operations;
    }

    /** @param operations 操作次数 */
    public void setOperations(Long operations) {
        this.operations = operations;
    }

    /** @return 失败次数 */
    public Long getErrors() {
        return errors;
    }

    /** @param errors 失败次数 */
    public void setErrors(Long errors) {
        this.errors = errors;
    }

    /** @return 平均耗时 */
    public Long getAverageMs() {
        return averageMs;
    }

    /** @param averageMs 平均耗时 */
    public void setAverageMs(Long averageMs) {
        this.averageMs = averageMs;
    }

    /** @return 慢接口次数 */
    public Long getSlowCount() {
        return slowCount;
    }

    /** @param slowCount 慢接口次数 */
    public void setSlowCount(Long slowCount) {
        this.slowCount = slowCount;
    }
}
