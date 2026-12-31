package com.github.stazxr.zblog.governance.domain.dto;

/** 日志详情查询条件。 */
public class LogDetailQueryDto {
    /** 日志编号 */
    private Long logId;

    /** @return 日志编号 */
    public Long getLogId() {
        return logId;
    }

    /** @param logId 日志编号 */
    public void setLogId(Long logId) {
        this.logId = logId;
    }
}
