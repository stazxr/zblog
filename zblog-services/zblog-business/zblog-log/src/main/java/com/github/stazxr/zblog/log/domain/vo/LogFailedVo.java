package com.github.stazxr.zblog.log.domain.vo;

/** 失败日志元数据 */
public class LogFailedVo {
    /** 文件标识 */
    private String id;

    /** 最近错误类型 */
    private String reason;

    /** 请求流水号 */
    private String trace;

    /** 接口编码 */
    private String code;

    /** 上次尝试时间 */
    private long time;

    /** 自动重试次数 */
    private int attempts;

    /** @return 文件标识 */
    public String getId() {
        return id;
    }

    /** @param id 文件标识 */
    public void setId(String id) {
        this.id = id;
    }

    /** @return 最近错误类型 */
    public String getReason() {
        return reason;
    }

    /** @param reason 最近错误类型 */
    public void setReason(String reason) {
        this.reason = reason;
    }

    /** @return 请求流水号 */
    public String getTrace() {
        return trace;
    }

    /** @param trace 请求流水号 */
    public void setTrace(String trace) {
        this.trace = trace;
    }

    /** @return 接口编码 */
    public String getCode() {
        return code;
    }

    /** @param code 接口编码 */
    public void setCode(String code) {
        this.code = code;
    }

    /** @return 上次尝试时间 */
    public long getTime() {
        return time;
    }

    /** @param time 上次尝试时间 */
    public void setTime(long time) {
        this.time = time;
    }

    /** @return 自动重试次数 */
    public int getAttempts() {
        return attempts;
    }

    /** @param attempts 自动重试次数 */
    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }
}
