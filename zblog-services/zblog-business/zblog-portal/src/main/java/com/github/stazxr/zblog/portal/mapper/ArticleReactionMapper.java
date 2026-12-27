package com.github.stazxr.zblog.portal.mapper;

import com.github.stazxr.zblog.portal.domain.entity.ArticleReaction;
import com.github.stazxr.zblog.portal.domain.vo.ArticleReactionVo;
import org.apache.ibatis.annotations.Param;

/** 维护文章互动关系和计数。 */
public interface ArticleReactionMapper {
    /** 串行化同一文章的互动更新。 */
    Long lockArticle(@Param("id") Long id);

    /** 新增点赞或收藏。 */
    int insert(ArticleReaction reaction);

    /** 取消当前用户的互动。 */
    int delete(ArticleReaction reaction);

    /** 按实际变更的行数调整统计。 */
    int adjust(@Param("id") Long id, @Param("kind") String kind, @Param("delta") int delta);

    /** 查询当前用户选中状态和文章统计。 */
    ArticleReactionVo state(@Param("id") Long id, @Param("reader") Long reader);
}
