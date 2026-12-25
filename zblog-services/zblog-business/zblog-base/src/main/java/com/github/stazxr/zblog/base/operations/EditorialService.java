package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

/** 文章推荐服务。 */
public interface EditorialService {
    /** 读取推荐配置。 */
    ObjectNode position();

    /** 保存推荐配置。 */
    ObjectNode savePosition(ObjectNode input);

    /** 按访问权限获取推荐文章。 */
    Map<Long,JsonNode> featured(boolean authenticated);
}
