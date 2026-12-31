package com.github.stazxr.zblog.tag.api;

import java.util.List;
import java.util.Set;

/** 标签模块对内接口 */
public interface TagApi {
    /**
     * 按编号或名称解析标签，自动创建不存在的自定义标签
     *
     * @param tags 标签编号或名称列表
     * @return 去重后的标签编号
     */
    Set<Long> resolveTagIds(List<String> tags);
}
