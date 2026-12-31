package com.github.stazxr.zblog.file.domain.bo.storage;

import com.alibaba.fastjson2.JSON;
import com.github.stazxr.zblog.util.StringUtils;

/**
 * 云存储配置信息-七牛云
 *
 * @author SunTao
 * @since 2021-01-25
 */
public class QiNiuYunConfig extends BaseStorageConfig {
    /**
     * 绑定的域名
     */
    private String domain = "";

    /**
     * 路径前缀
     */
    private String pathPrefix = "";

    /**
     * AK
     */
    private String ak = "";

    /**
     * SK
     */
    private String sk = "";

    /**
     * 存储区域
     */
    private String zone = "";

    /**
     * 存储空间
     */
    private String bucketName = "";

    @Override
    public String toString() {
        return "QiNiuYunConfig{" +
                "domain='" + domain + '\'' +
                ", pathPrefix='" + pathPrefix + '\'' +
                ", ak='" + ak + '\'' +
                ", sk='" + sk + '\'' +
                ", bucketName='" + bucketName + '\'' +
                '}';
    }

    /**
     * 从 JSON 字符串中实例化对象
     *
     * @param jsonStr JSON 字符串
     * @return BaseStorageConfig
     */
    public static QiNiuYunConfig instanceFromJson(String jsonStr) {
        if (StringUtils.isNotBlank(jsonStr)) {
            return JSON.parseObject(jsonStr, QiNiuYunConfig.class);
        }

        return new QiNiuYunConfig();
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getPathPrefix() {
        return pathPrefix;
    }

    public void setPathPrefix(String pathPrefix) {
        this.pathPrefix = pathPrefix;
    }

    public String getAk() {
        return ak;
    }

    public void setAk(String ak) {
        this.ak = ak;
    }

    public String getSk() {
        return sk;
    }

    public void setSk(String sk) {
        this.sk = sk;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }
}
