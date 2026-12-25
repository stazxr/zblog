package com.github.stazxr.zblog.log.domain.vo;

/** 语句性能 */
public class LogSqlVo {
    /** 执行时间 */
    private String time;

    /** 映射方法 */
    private String mapperId;

    /** 语句结构 */
    private String template;

    /** 耗时 */
    private Long costMs;

    /** 结果 */
    private Integer success;

    /** 流水号 */
    private String traceId;

    /** @return 执行时间 */
    public String getTime() {
        return time;
    }

    /** @param time 执行时间 */
    public void setTime(String time) {
        this.time = time;
    }

    /** @return 映射方法 */
    public String getMapperId() {
        return mapperId;
    }

    /** @param mapperId 映射方法 */
    public void setMapperId(String mapperId) {
        this.mapperId = mapperId;
    }

    /** @return 语句结构 */
    public String getTemplate() {
        return template;
    }

    /** @param template 语句结构 */
    public void setTemplate(String template) {
        this.template = template;
    }

    /** @return 耗时 */
    public Long getCostMs() {
        return costMs;
    }

    /** @param costMs 耗时 */
    public void setCostMs(Long costMs) {
        this.costMs = costMs;
    }

    /** @return 结果 */
    public Integer getSuccess() {
        return success;
    }

    /** @param success 结果 */
    public void setSuccess(Integer success) {
        this.success = success;
    }

    /** @return 流水号 */
    public String getTraceId() {
        return traceId;
    }

    /** @param traceId 流水号 */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }
}
