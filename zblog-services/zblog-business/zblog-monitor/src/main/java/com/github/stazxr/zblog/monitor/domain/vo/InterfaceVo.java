package com.github.stazxr.zblog.monitor.domain.vo;

import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 接口信息
 *
 * @author SunTao
 * @since 2025-11-03
 */
@ApiModel("接口VO")
public class InterfaceVo extends BaseVo {
    private static final long serialVersionUID = -6011107531417391695L;

    /**
     * 接口名称
     */
    @ApiModelProperty("接口名称")
    private String interfaceName;

    /**
     * 接口编码
     */
    @ApiModelProperty("接口编码")
    private String interfaceCode;

    /**
     * 请求地址
     */
    @ApiModelProperty("请求地址")
    private String interfaceUri;

    /**
     * 请求方式
     */
    @ApiModelProperty("请求方式")
    private String interfaceMethod;

    /**
     * 接口级别
     */
    @ApiModelProperty("接口级别")
    private Integer interfaceLevel;

    /**
     * 接口状态
     */
    @ApiModelProperty("接口状态")
    private Integer interfaceStatus;

    /**
     * 当天调用次数
     */
    @ApiModelProperty("当天调用次数")
    private Integer dailyCallCount;

    /**
     * 累计调用次数
     */
    @ApiModelProperty("累计调用次数")
    private Integer totalCallCount;

    /**
     * 失败请求次数
     */
    @ApiModelProperty("失败请求次数")
    private Integer totalFailureCount;

    /**
     * 调用成功率
     */
    @ApiModelProperty("调用成功率")
    private Double callSuccessRate;

    /**
     * 平均响应时间（单位：毫秒）
     */
    @ApiModelProperty("平均响应时间（单位：毫秒）")
    private Double avgResponseTime;

    /**
     * 最大响应时间（单位：毫秒）
     */
    @ApiModelProperty("最大响应时间（单位：毫秒）")
    private Double maxResponseTime;

    /**
     * P95 响应时间（95% 请求在此时间内完成）
     */
    @ApiModelProperty("P95 响应时间（95% 请求在此时间内完成）")
    private Double p95ResponseTime;

    /**
     * P99 响应时间（99% 请求在此时间内完成）
     */
    @ApiModelProperty("P99 响应时间（99% 请求在此时间内完成）")
    private Double p99ResponseTime;

    /**
     * 历史峰值 QPS（最近 30 天）
     */
    @ApiModelProperty("最近 30 天的历史峰值 QPS（每秒最大请求数）")
    private Double historyMaxQps;

    /**
     * 当天峰值 QPS（每秒最大请求数）
     */
    @ApiModelProperty("当天峰值 QPS（每秒最大请求数）")
    private Double todayMaxQps;

    /**
     * 当天平均 QPS（每秒平均请求数）
     */
    @ApiModelProperty("当天平均 QPS（每秒平均请求数）")
    private Double todayAvgQps;

    public String getInterfaceName() {
        return interfaceName;
    }

    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    public String getInterfaceCode() {
        return interfaceCode;
    }

    public void setInterfaceCode(String interfaceCode) {
        this.interfaceCode = interfaceCode;
    }

    public String getInterfaceUri() {
        return interfaceUri;
    }

    public void setInterfaceUri(String interfaceUri) {
        this.interfaceUri = interfaceUri;
    }

    public String getInterfaceMethod() {
        return interfaceMethod;
    }

    public void setInterfaceMethod(String interfaceMethod) {
        this.interfaceMethod = interfaceMethod;
    }

    public Integer getInterfaceLevel() {
        return interfaceLevel;
    }

    public void setInterfaceLevel(Integer interfaceLevel) {
        this.interfaceLevel = interfaceLevel;
    }

    public Integer getInterfaceStatus() {
        return interfaceStatus;
    }

    public void setInterfaceStatus(Integer interfaceStatus) {
        this.interfaceStatus = interfaceStatus;
    }

    public Integer getDailyCallCount() {
        return dailyCallCount;
    }

    public void setDailyCallCount(Integer dailyCallCount) {
        this.dailyCallCount = dailyCallCount;
    }

    public Integer getTotalCallCount() {
        return totalCallCount;
    }

    public void setTotalCallCount(Integer totalCallCount) {
        this.totalCallCount = totalCallCount;
    }

    public Integer getTotalFailureCount() {
        return totalFailureCount;
    }

    public void setTotalFailureCount(Integer totalFailureCount) {
        this.totalFailureCount = totalFailureCount;
    }

    public Double getCallSuccessRate() {
        return callSuccessRate;
    }

    public void setCallSuccessRate(Double callSuccessRate) {
        this.callSuccessRate = callSuccessRate;
    }

    public Double getAvgResponseTime() {
        return avgResponseTime;
    }

    public void setAvgResponseTime(Double avgResponseTime) {
        this.avgResponseTime = avgResponseTime;
    }

    public Double getMaxResponseTime() {
        return maxResponseTime;
    }

    public void setMaxResponseTime(Double maxResponseTime) {
        this.maxResponseTime = maxResponseTime;
    }

    public Double getP95ResponseTime() {
        return p95ResponseTime;
    }

    public void setP95ResponseTime(Double p95ResponseTime) {
        this.p95ResponseTime = p95ResponseTime;
    }

    public Double getP99ResponseTime() {
        return p99ResponseTime;
    }

    public void setP99ResponseTime(Double p99ResponseTime) {
        this.p99ResponseTime = p99ResponseTime;
    }

    public Double getHistoryMaxQps() {
        return historyMaxQps;
    }

    public void setHistoryMaxQps(Double historyMaxQps) {
        this.historyMaxQps = historyMaxQps;
    }

    public Double getTodayMaxQps() {
        return todayMaxQps;
    }

    public void setTodayMaxQps(Double todayMaxQps) {
        this.todayMaxQps = todayMaxQps;
    }

    public Double getTodayAvgQps() {
        return todayAvgQps;
    }

    public void setTodayAvgQps(Double todayAvgQps) {
        this.todayAvgQps = todayAvgQps;
    }
}
