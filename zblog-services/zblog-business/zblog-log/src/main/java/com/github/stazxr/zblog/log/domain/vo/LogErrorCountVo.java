package com.github.stazxr.zblog.log.domain.vo;

/** 统计窗口内跨接口和操作汇总的失败次数。 */
public class LogErrorCountVo {
    /** 错误码。 */
    private String errorCode;

    /** 失败次数。 */
    private long failures;

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public long getFailures() {
        return failures;
    }

    public void setFailures(long failures) {
        this.failures = failures;
    }
}
