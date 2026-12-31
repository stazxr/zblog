package com.github.stazxr.zblog.governance.domain.vo;

import com.github.stazxr.zblog.log.domain.vo.LogPartitionVo;


import java.util.List;

/** 日志管理页面数据。 */
public class LogSettingsVo {
    /** 当前配置 */
    private LogPolicyVo settings;

    /** 写入指标 */
    private LogWriterVo writer;

    /** 月分区 */
    private List<LogPartitionVo> partitions;

    /** 到期请求数 */
    private Long expiredLogs;

    /** 到期登录数 */
    private Long expiredLogin;

    /** @return 当前配置 */
    public LogPolicyVo getSettings() {
        return settings;
    }

    /** @param settings 当前配置 */
    public void setSettings(LogPolicyVo settings) {
        this.settings = settings;
    }

    /** @return 写入指标 */
    public LogWriterVo getWriter() {
        return writer;
    }

    /** @param writer 写入指标 */
    public void setWriter(LogWriterVo writer) {
        this.writer = writer;
    }

    /** @return 月分区 */
    public List<LogPartitionVo> getPartitions() {
        return partitions;
    }

    /** @param partitions 月分区 */
    public void setPartitions(List<LogPartitionVo> partitions) {
        this.partitions = partitions;
    }

    /** @return 到期请求数 */
    public Long getExpiredLogs() {
        return expiredLogs;
    }

    /** @param expiredLogs 到期请求数 */
    public void setExpiredLogs(Long expiredLogs) {
        this.expiredLogs = expiredLogs;
    }

    /** @return 到期登录数 */
    public Long getExpiredLogin() {
        return expiredLogin;
    }

    /** @param expiredLogin 到期登录数 */
    public void setExpiredLogin(Long expiredLogin) {
        this.expiredLogin = expiredLogin;
    }
}
