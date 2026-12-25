package com.github.stazxr.zblog.log.domain.vo;

/** 链路事件 */
public class LogTraceVo {
    /** 时间戳 */
    private Long stamp;

    /** 标题 */
    private String title;

    /** 详情 */
    private String detail;

    /** @return 时间戳 */
    public Long getStamp() {
        return stamp;
    }

    /** @param stamp 时间戳 */
    public void setStamp(Long stamp) {
        this.stamp = stamp;
    }

    /** @return 标题 */
    public String getTitle() {
        return title;
    }

    /** @param title 标题 */
    public void setTitle(String title) {
        this.title = title;
    }

    /** @return 详情 */
    public String getDetail() {
        return detail;
    }

    /** @param detail 详情 */
    public void setDetail(String detail) {
        this.detail = detail;
    }
}
