package com.github.stazxr.zblog.portal.service;

import com.github.stazxr.zblog.portal.domain.dto.ArticleReactionDto;
import com.github.stazxr.zblog.portal.domain.vo.ArticleReactionVo;
import com.github.stazxr.zblog.portal.domain.dto.query.CollectionQueryDto;
import com.github.stazxr.zblog.portal.domain.vo.CollectionItemVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.portal.domain.bo.SaveCommentResBo;
import com.github.stazxr.zblog.portal.domain.bo.WebLoginUser;
import com.github.stazxr.zblog.portal.domain.dto.CommentDto;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalArticleQueryDto;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalCommentQueryDto;
import com.github.stazxr.zblog.portal.domain.vo.ArticleIndexVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleDetailVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalCommentVo;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 门户管理业务层
 *
 * @author SunTao
 * @since 2026-07-07
 */
public interface PortalService {
    /**
     * 获取Web端登录用户信息
     *
     * @return WebLoginUser
     */
    WebLoginUser currentWebUserDetail();

    /**
     * 查询前台评论总数
     *
     * @param queryDto 查询参数
     * @return Long 评论总数
     */
    Long queryCommentTotal(PortalCommentQueryDto queryDto);

    /**
     * 查询前台评论列表
     *
     * @param queryDto 查询参数
     * @return IPage<PortalCommentVo>
     */
    IPage<PortalCommentVo> queryCommentList(PortalCommentQueryDto queryDto);

    /**
     * 查询前台评论回复列表
     *
     * @param queryDto 查询参数
     * @return IPage<PortalCommentVo>
     */
    IPage<PortalCommentVo> queryCommentReplyList(PortalCommentQueryDto queryDto);

    /**
     * 新增评论
     *
     * @param request    请求信息
     * @param commentDto 评论信息
     * @return SaveCommentResBo 新增结果
     */
    SaveCommentResBo saveComment(HttpServletRequest request, CommentDto commentDto);

    /**
     * 点赞评论
     *
     * @param request   请求信息
     * @param commentId 评论id
     * @return true: 点赞/取消点赞成功; false: 点赞/取消点赞失败
     */
    boolean likeComment(HttpServletRequest request, Long commentId);

    /**
     * 删除评论
     *
     * @param commentId 评论id
     */
    void deleteComment(Long commentId);

    /**
     * 查询前台文章列表
     *
     * @param queryDto 查询参数
     * @return IPage<PortalArticleVo>
     */
    IPage<PortalArticleVo> queryArticleList(PortalArticleQueryDto queryDto);

    /**
     * 查询精选文章列表
     *
     * @return List<PortalArticleVo>
     */
    List<PortalArticleVo> queryFeaturedArticleList();

    /** 查询文章分类、标签、归档及侧栏。 */
    ArticleIndexVo queryArticleIndex();

    /** 查询文章详情。 */
    PortalArticleDetailVo queryArticleDetail(Long articleId);

    /** 记录文章阅读。 */
    boolean viewArticle(Long articleId);

    /** 查询公开随笔、相册、照片。 */
    IPage<CollectionItemVo> queryCollection(CollectionQueryDto query);

    /** 对可见文章设置当前登录用户的点赞或收藏。 */
    ArticleReactionVo react(ArticleReactionDto dto);
}
