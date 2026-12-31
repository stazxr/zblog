package com.github.stazxr.zblog.policy.api;

import com.fasterxml.jackson.databind.node.ObjectNode;

/** 跨模块配置管理接口 */
public interface PolicyApi extends SystemPolicy {
    /**
     * 读取指定配置及其版本
     *
     * @param key 配置标识
     * @return 配置快照
     */
    ObjectNode read(String key);

    /**
     * 按预期版本保存已校验的配置
     *
     * @param key 配置标识
     * @param data 配置内容
     * @param version 预期版本
     * @return 更新后的版本信息
     */
    ObjectNode update(String key, ObjectNode data, int version);

    /**
     * 校验上传大小
     *
     * @param size 最大单文件字节数
     * @param total 请求文件总字节数
     */
    void checkUpload(long size, long total);

    /**
     * 在告警任务的事务中锁定告警策略，防止按旧版本发送通知
     *
     * @return 当前告警策略版本
     */
    int lockAlertVersion();
}
