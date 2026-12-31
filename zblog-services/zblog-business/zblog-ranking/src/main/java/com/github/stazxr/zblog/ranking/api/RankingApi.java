package com.github.stazxr.zblog.ranking.api;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;

/** 文章排行服务 */
public interface RankingApi {
    /** 保存每日统计快照 */
    void snapshot();

    /**
     * 查询文章和分类排行
     *
     * @param range 统计周期
     * @param start 自定义开始日期
     * @param end 自定义结束日期
     * @return 文章指标及分类排名
     */
    List<ObjectNode> stats(String range, String start, String end);
}
