package com.github.stazxr.zblog.recommend.api;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.Map;

/** 门户推荐查询接口 */
public interface RecommendApi {
    /**
     * 按配置顺序获取当前访客可见的推荐文章
     *
     * @param authenticated 是否已登录
     * @return 文章编号与推荐信息的有序映射
     */
    Map<Long, JsonNode> featured(boolean authenticated);
}
