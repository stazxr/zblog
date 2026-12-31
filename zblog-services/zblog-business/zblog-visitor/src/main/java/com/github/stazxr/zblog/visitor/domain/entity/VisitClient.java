package com.github.stazxr.zblog.visitor.domain.entity;

/** 访客和访问日志共用的客户端信息写入接口 */
public interface VisitClient {
    void setIp(String ip);

    void setCountry(String country);

    void setProvince(String province);

    void setCity(String city);

    void setDistrict(String district);

    void setIsp(String isp);

    void setUserAgent(String userAgent);

    void setBrowser(String browser);

    void setBrowserVersion(String browserVersion);

    void setOs(String os);

    void setDeviceType(String deviceType);
}
