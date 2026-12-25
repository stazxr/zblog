package com.github.stazxr.zblog.log.domain.vo;

/** 最近失败记录。 */
public class LogFailureVo {
    /** 操作名称 */
    private String title;

    /** 错误码 */
    private String errorCode;

    /** 流水号 */
    private String traceId;

    /** 发生时间 */
    private String eventTime;

    /** @return 操作名称 */
    public String getTitle() {
        return title;
    }

    /** @param title 操作名称 */
    public void setTitle(String title) {
        this.title = title;
    }

    /** @return 错误码 */
    public String getErrorCode() {
        return errorCode;
    }

    /** @param errorCode 错误码 */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /** @return 流水号 */
    public String getTraceId() {
        return traceId;
    }

    /** @param traceId 流水号 */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /** @return 发生时间 */
    public String getEventTime() {
        return eventTime;
    }

    /** @param eventTime 发生时间 */
    public void setEventTime(String eventTime) {
        this.eventTime = eventTime;
    }
}
