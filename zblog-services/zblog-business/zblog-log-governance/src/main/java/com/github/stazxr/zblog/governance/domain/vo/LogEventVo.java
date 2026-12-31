package com.github.stazxr.zblog.governance.domain.vo;

/** 告警历史 */
public class LogEventVo {
    /** 时间 */
    private String time;

    /** 事件 */
    private String title;

    /** 详情 */
    private String detail;

    /** 站内通知 */
    private String station;

    /** 邮件提交 */
    private String mail;

    /** @return 时间 */
    public String getTime() {
        return time;
    }

    /** @param time 时间 */
    public void setTime(String time) {
        this.time = time;
    }

    /** @return 事件 */
    public String getTitle() {
        return title;
    }

    /** @param title 事件 */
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

    /** @return 站内通知 */
    public String getStation() {
        return station;
    }

    /** @param station 站内通知 */
    public void setStation(String station) {
        this.station = station;
    }

    /** @return 邮件提交 */
    public String getMail() {
        return mail;
    }

    /** @param mail 邮件提交 */
    public void setMail(String mail) {
        this.mail = mail;
    }
}
