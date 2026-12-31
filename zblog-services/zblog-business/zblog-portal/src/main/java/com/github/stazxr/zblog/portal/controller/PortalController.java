package com.github.stazxr.zblog.portal.controller;

import com.github.stazxr.zblog.portal.domain.dto.ArticleReactionDto;
import com.github.stazxr.zblog.portal.domain.vo.ArticleReactionVo;
import com.github.stazxr.zblog.portal.domain.dto.query.CollectionQueryDto;
import com.github.stazxr.zblog.portal.domain.vo.CollectionItemVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.validation.group.Group1;
import com.github.stazxr.zblog.foundation.validation.group.Group2;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.log.annotation.Log;
import com.github.stazxr.zblog.portal.domain.bo.SaveCommentResBo;
import com.github.stazxr.zblog.portal.domain.bo.WebLoginUser;
import com.github.stazxr.zblog.portal.domain.dto.CommentDto;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalArticleQueryDto;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalCommentQueryDto;
import com.github.stazxr.zblog.portal.domain.vo.ArticleIndexVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleDetailVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalCommentVo;
import com.github.stazxr.zblog.portal.service.PortalService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 门户管理
 *
 * @author SunTao
 * @since 2026-07-07
 */
@RestController
@RequestMapping("/api/portal")
@Api(value = "PortalController", tags = { "门户管理" })
public class PortalController {
    private final PortalService portalService;

    public PortalController(PortalService portalService) {
        this.portalService = portalService;
    }

    /**
     * 获取Web端登录用户信息
     *
     * @return WebLoginUser
     */
    @GetMapping("/webLoginId")
    @ApiOperation(value = "获取Web端登录用户信息")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "获取Web端登录用户信息", code = "PORTQ001", level = RouterLevel.OPEN)
    public WebLoginUser currentWebUserDetail() {
        return portalService.currentWebUserDetail();
    }

    /**
     * 查询前台评论总数
     *
     * @param queryDto 查询参数
     * @return Long 评论总数
     */
    @GetMapping("/queryCommentTotal")
    @ApiOperation(value = "查询前台评论总数")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询前台评论总数", code = "PORTQ006", level = RouterLevel.OPEN)
    public Long queryCommentTotal(@Validated(Group1.class) PortalCommentQueryDto queryDto) {
        return portalService.queryCommentTotal(queryDto);
    }

    /**
     * 查询前台评论列表
     *
     * @param queryDto 查询参数
     * @return PageInfo<PortalCommentVo>
     */
    @GetMapping("/queryCommentList")
    @ApiOperation(value = "查询前台评论列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询前台评论列表", code = "PORTQ007", level = RouterLevel.OPEN)
    public IPage<PortalCommentVo> queryCommentList(@Validated(Group1.class) PortalCommentQueryDto queryDto) {
        return portalService.queryCommentList(queryDto);
    }

    /**
     * 查询前台评论回复列表
     *
     * @param queryDto 查询参数
     * @return PageInfo<PortalCommentVo>
     */
    @GetMapping("/queryCommentReplyList")
    @ApiOperation(value = "查询前台评论回复列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询前台评论回复列表", code = "PORTQ008", level = RouterLevel.OPEN)
    public IPage<PortalCommentVo> queryCommentReplyList(@Validated(Group2.class) PortalCommentQueryDto queryDto) {
        return portalService.queryCommentReplyList(queryDto);
    }

    /**
     * 新增评论
     *
     * @param request    请求信息
     * @param commentDto 评论信息
     * @return SaveCommentResBo 新增结果
     */
    @PostMapping(value = "/saveComment")
    @ApiOperation(value = "新增评论")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "新增评论", code = "PORTA006", level = RouterLevel.OPEN)
    @RateLimit(count = 10, time = 60, enableApi = false, enableIp = true)
    public SaveCommentResBo saveComment(HttpServletRequest request, @RequestBody CommentDto commentDto) {
        return portalService.saveComment(request, commentDto);
    }

    /**
     * 点赞评论
     *
     * @param request   请求信息
     * @param commentId 评论id
     * @return true: 点赞/取消点赞成功; false: 点赞/取消点赞失败
     */
    @Log
    @PostMapping(value = "/likeComment")
    @ApiOperation(value = "点赞评论")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "commentId", value = "评论id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "点赞评论", code = "PORTU002", level = RouterLevel.OPEN)
    @RateLimit(count = 60, time = 120, enableApi = false, enableIp = true)
    public boolean saveComment(HttpServletRequest request, @RequestParam Long commentId) {
        return portalService.likeComment(request, commentId);
    }

    /**
     * 删除评论
     *
     * @param commentId 评论id
     */
    @Log
    @PostMapping(value = "/deleteComment")
    @ApiOperation(value = "删除评论")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "commentId", value = "评论id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "删除评论", code = "PORTD001", level = RouterLevel.OPEN)
    @RateLimit(count = 60, time = 120, enableApi = false, enableIp = true)
    public void deleteComment(@RequestParam Long commentId) {
        portalService.deleteComment(commentId);
    }

    /**
     * 查询前台文章列表
     *
     * @param queryDto 查询参数
     * @return IPage<PortalArticleVo>
     */
    @GetMapping("/queryArticleList")
    @ApiOperation(value = "查询前台文章列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询前台文章列表", code = "PORTQ009", level = RouterLevel.OPEN)
    public IPage<PortalArticleVo> queryArticleList(PortalArticleQueryDto queryDto) {
        return portalService.queryArticleList(queryDto);
    }

    /**
     * 查询精选文章列表
     *
     * @return List<PortalArticleVo>
     */
    @GetMapping("/queryFeaturedArticleList")
    @ApiOperation(value = "查询精选文章列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询精选文章列表", code = "PORTQ010", level = RouterLevel.OPEN)
    public List<PortalArticleVo> queryFeaturedArticleList() {
        return portalService.queryFeaturedArticleList();
    }

    /** 查询文章分类、标签、归档及侧栏。 */
    @GetMapping("/queryArticleIndex")
    @ApiOperation(value = "查询文章分类、标签、归档及侧栏")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询文章分类、标签、归档及侧栏", code = "PORTQ011", level = RouterLevel.OPEN)
    public ArticleIndexVo queryArticleIndex() {
        return portalService.queryArticleIndex();
    }

    /** 查询文章详情。 */
    @GetMapping("/queryArticleDetail")
    @ApiOperation(value = "查询文章详情")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询文章详情", code = "PORTQ012", level = RouterLevel.OPEN)
    public PortalArticleDetailVo queryArticleDetail(@RequestParam Long articleId) {
        return portalService.queryArticleDetail(articleId);
    }

    /** 记录文章阅读。 */
    @PostMapping("/viewArticle")
    @ApiOperation(value = "记录文章阅读")
    @ApiVersion(value = BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "记录文章阅读", code = "PORTA007", level = RouterLevel.OPEN)
    public boolean viewArticle(@RequestParam Long articleId) {
        return portalService.viewArticle(articleId);
    }

    /** 查询公开随笔和相册。 */
    @GetMapping("/collection")
    @ApiOperation("查询公开随笔和相册")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询公开随笔和相册", code = "PORTQ013", level = RouterLevel.OPEN)
    public IPage<CollectionItemVo> queryCollection(CollectionQueryDto query) {
        return portalService.queryCollection(query);
    }

    /** 设置当前登录用户的文章点赞或收藏。 */
    @PostMapping("/reaction")
    @ApiOperation("点赞或收藏文章")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "点赞或收藏文章", code = "PORTU003", level = RouterLevel.PUBLIC)
    public ArticleReactionVo react(@RequestBody ArticleReactionDto dto) {
        return portalService.react(dto);
    }

}
