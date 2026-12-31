package com.github.stazxr.zblog.policy.service;

import com.github.stazxr.zblog.policy.api.PolicyApi;

import com.fasterxml.jackson.databind.node.ObjectNode;

/** 配置策略服务 */
public interface PolicyService extends PolicyApi {
    /** 获取系统配置详情 */
    ObjectNode detail();

    /** 保存管理端策略 */
    ObjectNode saveAdmin(ObjectNode input);

    /** 保存系统策略 */
    ObjectNode saveSystem(ObjectNode input);
}
