package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.node.ObjectNode;

/** 配置策略服务。 */
public interface PolicyService {
    /** 读取指定配置。 */
    ObjectNode read(String key);

    /** 读取系统配置。 */
    ObjectNode system();

    /** 获取系统配置详情。 */
    ObjectNode detail();

    /** 按版本更新配置。 */
    ObjectNode update(String key, ObjectNode data, int version);

    /** 保存管理端策略。 */
    ObjectNode saveAdmin(ObjectNode input);

    /** 保存系统策略。 */
    ObjectNode saveSystem(ObjectNode input);

    /** 检查上传限制。 */
    void checkUpload(long size, long total);
}
