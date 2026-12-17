package com.github.stazxr.zblog.content.mapper;

import com.github.stazxr.zblog.content.domain.entity.ArticleColumn;
import com.github.stazxr.zblog.content.domain.vo.ArticleColumnVo;
import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 文章专栏管理数据层
 *
 * @author SunTao
 * @since 2026-12-16
 */
public interface ArticleColumnMapper extends BaseMapper<ArticleColumn> {
    /**
     * 按目录顺序查询专栏文章
     *
     * @param columnId 专栏id
     * @return List<ArticleColumnVo>
     */
    List<ArticleColumnVo> selectColumnArticles(@Param("columnId") Long columnId);

    /**
     * 批量保存专栏选文
     *
     * @param articles 专栏选文
     * @return 影响行数
     */
    int insertRelations(@Param("items") List<ArticleColumn> articles);

    /**
     * 删除专栏选文
     *
     * @param columnId 专栏id
     */
    void deleteByColumnId(@Param("columnId") Long columnId);
}
