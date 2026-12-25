package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;

/** 文章排行服务。 */
public interface RankingService {
    /** 保存每日统计快照。 */
    void snapshot();

    /** 查询文章排行。 */
    List<ObjectNode> stats(String range,String start,String end);
}
