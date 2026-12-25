package com.github.stazxr.zblog.log.domain.vo;

/** 归档日志 */
public class LogHistoryVo {
    /** 事件时间 */
    private String time;

    /** 来源 */
    private String origin;

    /** 原始编号 */
    private String originalId;

    /** 流水号 */
    private String traceId;

    /** 归档内容 */
    private String content;

    /** @return 事件时间 */
    public String getTime() {
        return time;
    }

    /** @param time 事件时间 */
    public void setTime(String time) {
        this.time = time;
    }

    /** @return 来源 */
    public String getOrigin() {
        return origin;
    }

    /** @param origin 来源 */
    public void setOrigin(String origin) {
        this.origin = origin;
    }

    /** @return 原始编号 */
    public String getOriginalId() {
        return originalId;
    }

    /** @param originalId 原始编号 */
    public void setOriginalId(String originalId) {
        this.originalId = originalId;
    }

    /** @return 流水号 */
    public String getTraceId() {
        return traceId;
    }

    /** @param traceId 流水号 */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /** @return 归档内容 */
    public String getContent() {
        return content;
    }

    /** @param content 归档内容 */
    public void setContent(String content) {
        this.content = content;
    }
}
