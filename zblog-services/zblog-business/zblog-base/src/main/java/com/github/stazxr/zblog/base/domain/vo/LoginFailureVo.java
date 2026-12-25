package com.github.stazxr.zblog.base.domain.vo;

/** 告警窗口内同一来源的失败登录次数。 */
public class LoginFailureVo {
    /** 登录来源地址。 */
    private String ip;

    /** 失败次数。 */
    private long failures;

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public long getFailures() {
        return failures;
    }

    public void setFailures(long failures) {
        this.failures = failures;
    }
}
