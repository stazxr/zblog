package com.github.stazxr.zblog.dict.api;

import java.util.List;

/** 供业务模块读取启用的字典项 */
public interface DictApi {
    /**
     * 读取单值配置
     *
     * @param key 字典键
     * @return 配置值，未配置时返回 null
     */
    String value(String key);

    /**
     * 按字典排序读取多值配置
     *
     * @param key 字典键
     * @return 配置值列表
     */
    List<String> values(String key);
}
