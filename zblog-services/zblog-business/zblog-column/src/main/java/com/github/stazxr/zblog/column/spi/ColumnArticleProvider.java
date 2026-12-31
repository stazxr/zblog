package com.github.stazxr.zblog.column.spi;

import java.util.List;
import java.util.Set;

/** 由文章模块提供专栏候选文章 */
@FunctionalInterface
public interface ColumnArticleProvider {
    /**
     * 按文章模块的候选条件筛选可加入专栏的文章
     *
     * @param ids 待校验的文章编号
     * @return 允许加入专栏的文章编号
     */
    List<Long> selectColumnCandidateIds(Set<Long> ids);
}
