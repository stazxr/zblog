package com.github.stazxr.zblog.recommend.service;

import com.github.stazxr.zblog.recommend.api.RecommendApi;

import com.fasterxml.jackson.databind.node.ObjectNode;

/** 文章推荐服务 */
public interface EditorialService extends RecommendApi {
    /** 读取推荐配置 */
    ObjectNode position();

    /** 保存推荐配置 */
    ObjectNode savePosition(ObjectNode input);
}
