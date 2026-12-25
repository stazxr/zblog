package com.github.stazxr.zblog.log.domain.dto;

/** 异常状态更新参数。 */
public class LogIncidentDto {
    /** 该组最近一条日志编号 */
    private Long logId;

    /** 处理状态 */
    private String state;

    /** 处理备注 */
    private String note;

    /** @return 该组最近一条日志编号 */
    public Long getLogId() {
        return logId;
    }

    /** @param logId 该组最近一条日志编号 */
    public void setLogId(Long logId) {
        this.logId = logId;
    }

    /** @return 处理状态 */
    public String getState() {
        return state;
    }

    /** @param state 处理状态 */
    public void setState(String state) {
        this.state = state;
    }

    /** @return 处理备注 */
    public String getNote() {
        return note;
    }

    /** @param note 处理备注 */
    public void setNote(String note) {
        this.note = note;
    }
}
