package com.github.stazxr.zblog.portal.mapper;

import com.github.stazxr.zblog.portal.domain.dto.query.CollectionQueryDto;
import com.github.stazxr.zblog.portal.domain.vo.CollectionItemVo;
import com.github.stazxr.zblog.portal.domain.vo.ReleaseVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalArticleQueryDto;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalCommentQueryDto;
import com.github.stazxr.zblog.portal.domain.vo.ArticleGroupVo;
import com.github.stazxr.zblog.portal.domain.vo.ArticleLinkVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleDetailVo;
import com.github.stazxr.zblog.portal.domain.vo.LatestCommentVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalCommentVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 门户管理数据持久层
 *
 * @author SunTao
 * @since 2026-09-07
 */
public interface PortalMapper {
    /**
     * 查询前台评论总数
     *
     * @param queryDto 查询参数
     * @return Long 评论总数
     */
    Long selectCommentTotal(@Param("query") PortalCommentQueryDto queryDto);

    /**
     * 查询前台评论列表
     *
     * @param page     分页参数
     * @param queryDto 查询参数
     * @return IPage<PortalCommentVo>
     */
    IPage<PortalCommentVo> selectCommentList(@Param("page") Page<PortalCommentVo> page, @Param("query") PortalCommentQueryDto queryDto);

    /**
     * 查询前台评论回复列表
     *
     * @param page     分页参数
     * @param queryDto 查询参数
     * @return IPage<PortalCommentVo>
     */
    IPage<PortalCommentVo> selectReplyCommentList(@Param("page") Page<PortalCommentVo> page, @Param("query") PortalCommentQueryDto queryDto);

    /**
     * 根据评论id查询评论信息
     *
     * @param commentId 评论id
     * @return PortalCommentVo
     */
    PortalCommentVo selectCommentById(@Param("commentId") Long commentId);

    /**
     * 查询前台文章列表
     *
     * @param page     分页参数
     * @param queryDto 查询参数
     * @param reader 当前读者，游客为空
     * @param picks 后台配置的精选文章编号
     * @return IPage<PortalArticleVo>
     */
    IPage<PortalArticleVo> selectArticleList(@Param("page") Page<PortalArticleVo> page,
                                             @Param("query") PortalArticleQueryDto queryDto,
                                             @Param("reader") Long reader, @Param("picks") List<Long> picks);

    /** 查询读者可见的文章正文。 */
    PortalArticleDetailVo selectArticleDetail(@Param("reader") Long reader, @Param("id") Long id);

    /** 按分类统计文章。 */
    List<ArticleGroupVo> selectCategories(@Param("reader") Long reader);

    /** 查询热门标签或指定文章版本的标签。 */
    List<ArticleGroupVo> selectTags(@Param("reader") Long reader, @Param("versionId") Long versionId);

    /** 按发布时间统计文章归档。 */
    List<ArticleGroupVo> selectMonths(@Param("reader") Long reader);

    /** 查询热门文章。 */
    List<ArticleLinkVo> selectPopular(@Param("reader") Long reader);

    /** 查询可读文章的已审核一级评论。 */
    List<LatestCommentVo> selectLatestComments(@Param("reader") Long reader);

    /** 按分类推荐其他文章。 */
    List<ArticleLinkVo> selectRelated(@Param("reader") Long reader, @Param("id") Long id, @Param("categoryId") Long categoryId);

    /** 按发布时间与编号查询相邻文章。 */
    ArticleLinkVo selectNeighbor(@Param("reader") Long reader, @Param("article") PortalArticleVo article, @Param("older") boolean older);

    /** 读取可见版本号，计数和评论校验无需加载正文。 */
    Integer selectVisibleVersion(@Param("reader") Long reader, @Param("id") Long id,
                                 @Param("comment") boolean comment);

    /** 原子累加当前发布版本的阅读量。 */
    int incrementViews(@Param("id") Long id, @Param("version") Integer version);

    /** 统计启用专栏内当前读者可以访问的文章。 */
    List<ArticleGroupVo> selectColumns(@Param("reader") Long reader);

    /** 分页查询可公开展示的随笔、相册或照片。 */
    IPage<CollectionItemVo> selectCollection(@Param("page") Page<CollectionItemVo> page,
                                             @Param("query") CollectionQueryDto query);

    /** 批量读取本页随笔配图。 */
    List<CollectionItemVo> selectEssayImages(@Param("ids") List<Long> ids);

    /** 按发布时间查询已公开的版本说明。 */
    IPage<ReleaseVo> selectReleases(Page<ReleaseVo> page);
}
