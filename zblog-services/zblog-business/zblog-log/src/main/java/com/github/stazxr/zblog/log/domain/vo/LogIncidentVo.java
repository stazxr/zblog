package com.github.stazxr.zblog.log.domain.vo;

/** 按接口及错误码汇总的异常。 */
public class LogIncidentVo {
    /** 最新日志编号 */
    private String logId;

    /** 接口编码 */
    private String code;

    /** 操作名称 */
    private String title;

    /** 错误码 */
    private String errorCode;

    /** 出现次数 */
    private Long hits;

    /** 涉及账号数 */
    private Long users;

    /** 首次出现 */
    private String firstTime;

    /** 最近出现 */
    private String lastTime;

    /** 当前状态 */
    private String state;

    /** 上次备注 */
    private String note;

    /** 处理人 */
    private String owner;

    /** @return 最新日志编号 */
    public String getLogId() {
        return logId;
    }

    /** @param logId 最新日志编号 */
    public void setLogId(String logId) {
        this.logId = logId;
    }

    /** @return 接口编码 */
    public String getCode() {
        return code;
    }

    /** @param code 接口编码 */
    public void setCode(String code) {
        this.code = code;
    }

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

    /** @return 出现次数 */
    public Long getHits() {
        return hits;
    }

    /** @param hits 出现次数 */
    public void setHits(Long hits) {
        this.hits = hits;
    }

    /** @return 涉及账号数 */
    public Long getUsers() {
        return users;
    }

    /** @param users 涉及账号数 */
    public void setUsers(Long users) {
        this.users = users;
    }

    /** @return 首次出现 */
    public String getFirstTime() {
        return firstTime;
    }

    /** @param firstTime 首次出现 */
    public void setFirstTime(String firstTime) {
        this.firstTime = firstTime;
    }

    /** @return 最近出现 */
    public String getLastTime() {
        return lastTime;
    }

    /** @param lastTime 最近出现 */
    public void setLastTime(String lastTime) {
        this.lastTime = lastTime;
    }

    /** @return 当前状态 */
    public String getState() {
        return state;
    }

    /** @param state 当前状态 */
    public void setState(String state) {
        this.state = state;
    }

    /** @return 上次备注 */
    public String getNote() {
        return note;
    }

    /** @param note 上次备注 */
    public void setNote(String note) {
        this.note = note;
    }

    /** @return 处理人 */
    public String getOwner() {
        return owner;
    }

    /** @param owner 处理人 */
    public void setOwner(String owner) {
        this.owner = owner;
    }
}
