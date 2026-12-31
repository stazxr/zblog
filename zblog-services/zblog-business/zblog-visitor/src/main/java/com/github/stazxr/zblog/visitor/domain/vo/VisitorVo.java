package com.github.stazxr.zblog.visitor.domain.vo;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 访客信息
 *
 * @author SunTao
 * @since 2026-07-21
 */
@ApiModel("访客VO")
public class VisitorVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 访客id
     */
    @ApiModelProperty("访客id")
    private String visitorId;

    /**
     * 访客昵称
     */
    @ApiModelProperty("访客昵称")
    private String visitorNickname;

    /**
     * 访客头像
     */
    @ApiModelProperty("访客头像")
    private String visitorAvatar;

    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    private Long userId;

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String username;

    /**
     * 访问IP
     */
    @ApiModelProperty("访问IP")
    private String ip;

    /**
     * IP归属地
     */
    @ApiModelProperty("IP归属地")
    private String ipRegion;

    /**
     * IP归属地-国家
     */
    @ApiModelProperty("IP归属地-国家")
    private String country;

    /**
     * IP归属地-省份
     */
    @ApiModelProperty("IP归属地-省份")
    private String province;

    /**
     * IP归属地-城市
     */
    @ApiModelProperty("IP归属地-城市")
    private String city;

    /**
     * IP归属地-区县
     */
    @ApiModelProperty("IP归属地-区县")
    private String district;

    /**
     * IP归属地-运营商
     */
    @ApiModelProperty("IP归属地-运营商")
    private String isp;

    /**
     * 用户代理
     */
    @ApiModelProperty("用户代理")
    private String userAgent;

    /**
     * 浏览器名称
     */
    @ApiModelProperty("浏览器名称")
    private String browser;

    /**
     * 浏览器版本
     */
    @ApiModelProperty("浏览器版本")
    private String browserVersion;

    /**
     * 操作系统
     */
    @ApiModelProperty("操作系统")
    private String os;

    /**
     * 设备类型
     */
    @ApiModelProperty("设备类型")
    private String deviceType;

    /**
     * 首次访问时间
     */
    @ApiModelProperty("首次访问时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime firstVisitTime;

    /**
     * 最后访问日期
     */
    @ApiModelProperty("最后访问日期")
    @JSONField(format = "yyyy-MM-dd")
    private LocalDate lastVisitDate;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    public String getVisitorId() {
        return visitorId;
    }

    public void setVisitorId(String visitorId) {
        this.visitorId = visitorId;
    }

    public String getVisitorNickname() {
        return visitorNickname;
    }

    public void setVisitorNickname(String visitorNickname) {
        this.visitorNickname = visitorNickname;
    }

    public String getVisitorAvatar() {
        return visitorAvatar;
    }

    public void setVisitorAvatar(String visitorAvatar) {
        this.visitorAvatar = visitorAvatar;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getIpRegion() {
        return ipRegion;
    }

    public void setIpRegion(String ipRegion) {
        this.ipRegion = ipRegion;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getIsp() {
        return isp;
    }

    public void setIsp(String isp) {
        this.isp = isp;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }

    public String getBrowserVersion() {
        return browserVersion;
    }

    public void setBrowserVersion(String browserVersion) {
        this.browserVersion = browserVersion;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public LocalDateTime getFirstVisitTime() {
        return firstVisitTime;
    }

    public void setFirstVisitTime(LocalDateTime firstVisitTime) {
        this.firstVisitTime = firstVisitTime;
    }

    public LocalDate getLastVisitDate() {
        return lastVisitDate;
    }

    public void setLastVisitDate(LocalDate lastVisitDate) {
        this.lastVisitDate = lastVisitDate;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
