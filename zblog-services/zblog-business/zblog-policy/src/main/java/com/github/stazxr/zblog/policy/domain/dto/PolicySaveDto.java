package com.github.stazxr.zblog.policy.domain.dto;

import java.util.LinkedHashMap;

/**
 * 动态策略提交参数。保留布尔、数字、数组等原始 JSON 类型，
 * 由各策略服务校验字段白名单、取值范围及版本号。
 */
public class PolicySaveDto extends LinkedHashMap<String, Object> {
    private static final long serialVersionUID = 1L;
}
