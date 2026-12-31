package com.github.stazxr.zblog.policy.api;

import com.fasterxml.jackson.databind.node.ObjectNode;

/** 账号锁定和密码规则的配置来源 */
public interface SystemPolicy {
    /**
     * 读取当前系统策略
     *
     * @return 系统配置
     */
    ObjectNode system();
}
