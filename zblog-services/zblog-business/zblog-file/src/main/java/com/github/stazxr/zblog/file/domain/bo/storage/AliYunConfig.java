package com.github.stazxr.zblog.file.domain.bo.storage;

import com.alibaba.fastjson2.JSON;
import com.github.stazxr.zblog.util.StringUtils;

/**
 * 云存储配置信息-阿里云
 *
 * @author SunTao
 * @since 2021-01-25
 */
public class AliYunConfig extends BaseStorageConfig {
    /**
     * 绑定的域名
     */
    private String domain = "";

    /**
     * 上传路径
     */
    private String pathPrefix = "";

    /**
     * 不同区域对应的访问端点
     */
    private String endpoint = "";

    /**
     * accessKeyId
     */
    private String accessKeyId = "";

    /**
     * accessKeySecret
     */
    private String accessKeySecret = "";

    /**
     * Bucket
     */
    private String bucketName = "";

    @Override
    public String toString() {
        return "AliYunConfig{" +
                "domain='" + domain + '\'' +
                ", pathPrefix='" + pathPrefix + '\'' +
                ", endpoint='" + endpoint + '\'' +
                ", accessKeyId='" + accessKeyId + '\'' +
                ", accessKeySecret='" + accessKeySecret + '\'' +
                ", bucketName='" + bucketName + '\'' +
                '}';
    }

    /**
     * 从 JSON 字符串中实例化对象
     *
     * @param jsonStr JSON 字符串
     * @return BaseStorageConfig
     */
    public static AliYunConfig instanceFromJson(String jsonStr) {
        if (StringUtils.isNotBlank(jsonStr)) {
            return JSON.parseObject(jsonStr, AliYunConfig.class);
        }

        return new AliYunConfig();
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

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getAccessKeyId() {
        return accessKeyId;
    }

    public void setAccessKeyId(String accessKeyId) {
        this.accessKeyId = accessKeyId;
    }

    public String getAccessKeySecret() {
        return accessKeySecret;
    }

    public void setAccessKeySecret(String accessKeySecret) {
        this.accessKeySecret = accessKeySecret;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }
}
