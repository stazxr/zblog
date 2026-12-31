package com.github.stazxr.zblog.article.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.file.api.model.UploadFileVo;
import com.github.stazxr.zblog.article.domain.dto.*;
import com.github.stazxr.zblog.article.domain.dto.query.ArticleAutoSaveQueryDto;
import com.github.stazxr.zblog.article.domain.dto.query.ArticleOperationLogQueryDto;
import com.github.stazxr.zblog.article.domain.dto.query.ArticleQueryDto;
import com.github.stazxr.zblog.article.domain.dto.query.ArticleVersionQueryDto;
import com.github.stazxr.zblog.article.domain.vo.*;
import com.github.stazxr.zblog.article.service.ArticleService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.log.annotation.Log;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文章管理
 *
 * @author SunTao
 * @since 2020-11-19
 * @since 2026-04-12 代码重构
 */
@RestController
@RequestMapping("/api/articles")
@Api(value = "ArticleController", tags = { "文章管理" })
public class ArticleController {
    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /**
     * 分页查询我的文章列表
     *
     * @param queryDto 查询参数
     * @return IPage<ArticleVo>
     */
    @GetMapping(value = "/pageMyList")
    @ApiOperation(value = "分页查询我的文章列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "分页查询我的文章列表", code = "ARTIQ001")
    public IPage<ArticleVo> queryMyArticleListByPage(ArticleQueryDto queryDto) {
        return articleService.queryMyArticleListByPage(queryDto);
    }

    /**
     * 查询我的文章数量统计信息
     *
     * @return ArticleCountVo
     */
    @GetMapping(value = "/queryMyArticleCountInfo")
    @ApiOperation(value = "查询我的文章数量统计信息")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询我的文章数量统计信息", code = "ARTIQ002", level = RouterLevel.PUBLIC)
    public ArticleCountVo queryMyArticleCountInfo() {
        return articleService.queryMyArticleCountInfo();
    }

    /**
     * 查询我的文章详情
     *
     * @param articleId 文章id
     * @return ArticleVo
     */
    @GetMapping(value = "/queryMyArticleDetail")
    @ApiOperation(value = "查询我的文章详情")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "articleId", value = "文章id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询我的文章详情", code = "ARTIQ003")
    public ArticleVo queryMyArticleDetail(@RequestParam Long articleId) {
        return articleService.queryMyArticleDetail(articleId);
    }

    /**
     * 初始化文章
     */
    @Log
    @PostMapping(value = "/initArticle")
    @ApiOperation(value = "初始化文章")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "初始化文章", code = "ARTIA001")
    public ArticleVo initArticle() {
        return articleService.initArticle();
    }

    /**
     * 保存文章
     *
     * @param articleDto 文章信息
     * @return 保存后的编辑版本号
     */
    @Log
    @PostMapping(value = "/saveArticle")
    @ApiOperation(value = "保存文章")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存文章", code = "ARTIU001")
    public Integer saveArticle(@RequestBody @Validated ArticleDraftDto articleDto) {
        return articleService.saveArticle(articleDto);
    }

    /**
     * 发布文章
     *
     * @param articleDto 文章信息
     * @return ArticleVo 发布文章信息
     */
    @Log
    @PostMapping(value = "/publishArticle")
    @ApiOperation(value = "发布文章")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "发布文章", code = "ARTIU002")
    public ArticleVo publishArticle(@RequestBody @Validated ArticleDto articleDto) {
        return articleService.publishArticle(articleDto);
    }

    /**
     * 定时发布文章
     *
     * @param articleDto 文章信息
     */
    @Log
    @PostMapping(value = "/autoPublishArticle")
    @ApiOperation(value = "定时发布文章")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "定时发布文章", code = "ARTIU003")
    public void autoPublishArticle(@RequestBody @Validated ArticleDto articleDto) {
        articleService.autoPublishArticle(articleDto);
    }

    /**
     * 删除文章（移动到回收站）
     *
     * @param articleId 文章id
     */
    @Log
    @PostMapping(value = "/deleteArticle")
    @ApiOperation(value = "删除文章（移动到回收站）")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "articleId", value = "文章id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "删除文章（移动到回收站）", code = "ARTID001")
    public void deleteArticle(@RequestParam Long articleId) {
        articleService.deleteArticle(articleId);
    }

    /**
     * 删除文章（彻底删除）
     *
     * @param articleId 文章id
     */
    @Log
    @PostMapping(value = "/deleteArticle2")
    @ApiOperation(value = "删除文章（彻底删除）")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "articleId", value = "文章id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "删除文章（彻底删除）", code = "ARTID002")
    public void deleteArticle2(@RequestParam Long articleId) {
        articleService.deleteArticle2(articleId);
    }

    /**
     * 删除文章（清空回收站）
     */
    @Log
    @PostMapping(value = "/deleteArticle3")
    @ApiOperation(value = "删除文章（清空回收站）")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "删除文章（清空回收站）", code = "ARTID003")
    public void deleteArticle3() {
        articleService.deleteArticle3();
    }

    /**
     * 恢复文章
     *
     * @param articleId 文章id
     */
    @Log
    @PostMapping(value = "/resetArticle")
    @ApiOperation(value = "恢复文章")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "articleId", value = "文章id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "恢复文章", code = "ARTIU004")
    public void resetArticle(@RequestParam Long articleId) {
        articleService.resetArticle(articleId);
    }

    /**
     * 文章内容自动保存
     *
     *   <p>建议接口等级为 OPEN, 可以在用户会话过期时，自动保存文章未保存内容，防止编辑内容丢失
     *
     * @param autoSaveDto 文章自动保存信息
     * @return 自动保存时间
     */
    @PostMapping(value = "/autoSaveArticleContent")
    @ApiOperation(value = "文章内容自动保存")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "文章内容自动保存", code = "ARTIA002", level = RouterLevel.OPEN)
    public String autoSaveArticleContent(@RequestBody ArticleAutoSaveDto autoSaveDto) {
        return articleService.autoSaveArticleContent(autoSaveDto);
    }

    /**
     * 分页查询文章内容自动保存列表
     *
     * @param queryDto 查询参数
     * @return IPage<ArticleAutoSaveVo>
     */
    @GetMapping(value = "/queryAutoSaveArticleContentByPage")
    @ApiOperation(value = "分页查询文章内容自动保存列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "分页查询文章内容自动保存列表", code = "ARTIQ004", level = RouterLevel.PUBLIC)
    public IPage<ArticleAutoSaveVo> queryAutoSaveArticleContentByPage(ArticleAutoSaveQueryDto queryDto) {
        return articleService.queryAutoSaveArticleContentByPage(queryDto);
    }

    /**
     * 查询文章内容自动保存详情
     *
     * @param recordId 保存记录id
     * @return ArticleAutoSaveVo
     */
    @GetMapping(value = "/queryAutoSaveArticleContentById")
    @ApiOperation(value = "查询文章内容自动保存信息")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "recordId", value = "保存记录id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询文章内容自动保存详情", code = "ARTIQ005", level = RouterLevel.PUBLIC)
    public ArticleAutoSaveVo queryAutoSaveArticleContentById(@RequestParam Long recordId) {
        return articleService.queryAutoSaveArticleContentById(recordId);
    }

    /**
     * 查询最新的文章草稿
     *
     * @return ArticleVo
     */
    @GetMapping(value = "/queryLastArticleDraft")
    @ApiOperation(value = "查询最新的文章草稿")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询最新的文章草稿", code = "ARTIQ006", level = RouterLevel.PUBLIC)
    public ArticleVo queryLastArticleDraft() {
        return articleService.queryLastArticleDraft();
    }

    /**
     * 分页查询文章操作日志列表
     *
     * @param queryDto 查询参数
     * @return IPage<ArticleOperationLogVo>
     */
    @GetMapping(value = "/pageArticleOperationLogList")
    @ApiOperation(value = "分页查询文章操作日志列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "分页查询文章操作日志列表", code = "ARTIQ007")
    public IPage<ArticleOperationLogVo> queryArticleOperationLogListByPage(@Validated ArticleOperationLogQueryDto queryDto) {
        return articleService.queryArticleOperationLogListByPage(queryDto);
    }

    /**
     * 分页查询文章发布版本列表
     *
     * @param queryDto 查询参数
     * @return IPage<ArticleVersionVo>
     */
    @GetMapping(value = "/pageArticleVersionList")
    @ApiOperation(value = "分页查询文章发布版本列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "分页查询文章发布版本列表", code = "ARTIQ008")
    public IPage<ArticleVersionVo> queryArticleVersionByPage(@Validated ArticleVersionQueryDto queryDto) {
        return articleService.queryArticleVersionByPage(queryDto);
    }

    /**
     * 查询文章发布版本列表
     *
     * @param articleId 文章id
     * @return List<Integer>
     */
    @GetMapping(value = "/queryArticleVersionList")
    @ApiOperation(value = "查询文章发布版本列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询文章发布版本列表", code = "ARTIQ010", level = RouterLevel.PUBLIC)
    public List<Integer> queryArticleVersionList(@RequestParam Long articleId) {
        return articleService.queryArticleVersionList(articleId);
    }

    /**
     * 查询文章微信公众号同步配置信息
     *
     * @param articleId 文章id
     * @return ArticleWechatSyncConfigVo
     */
    @GetMapping(value = "/queryWeChatSyncConfig")
    @ApiOperation(value = "查询文章微信公众号同步配置信息")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询文章微信公众号同步配置信息", code = "ARTIQ009")
    public ArticleWechatSyncConfigVo queryWeChatSyncConfig(@RequestParam Long articleId) {
        return articleService.queryWeChatSyncConfig(articleId);
    }

    /**
     * 保存文章微信公众号同步配置信息
     *
     * @param wechatSyncConfigDto 文章微信公众号同步配置信息
     */
    @Log
    @PostMapping(value = "/saveWeChatSyncConfig")
    @ApiOperation(value = "保存文章微信公众号同步配置信息")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存文章微信公众号同步配置信息", code = "ARTIA005")
    public void saveWeChatSyncConfig(@RequestBody ArticleWechatSyncConfigDto wechatSyncConfigDto) {
        articleService.saveWeChatSyncConfig(wechatSyncConfigDto);
    }

    /**
     * 微信公众号推送文章
     *
     * @param articleId 文章id
     */
    @Log
    @PostMapping(value = "/publishWeChat")
    @ApiOperation(value = "微信公众号推送文章")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "微信公众号推送文章", code = "ARTIA003")
    public void publishWeChat(@RequestParam Long articleId) {
        articleService.publishWeChat(articleId);
    }

    /**
     * 文章内容上传
     *
     * @param multipartFile 上传文件
     * @param articleId     文章id
     * @param type          上传类型
     * @return UploadFileVo
     */
    @PostMapping("/uploadFile")
    @ApiOperation(value = "文章内容上传")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "文章内容上传", code = "ARTIA004")
    public UploadFileVo uploadFile(@RequestPart(value = "file") MultipartFile multipartFile, @RequestParam Long articleId, @RequestParam String type) {
        return articleService.uploadFile(multipartFile, articleId, type);
    }

    /**
     * 分页查询待审核和已发布文章列表
     *
     * @param queryDto 查询参数
     * @return IPage<ArticleVo>
     */
    @GetMapping(value = "/pageAuditAndPublishList")
    @ApiOperation(value = "分页查询待审核和已发布文章列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "分页查询待审核和已发布文章列表", code = "ARTIQ011")
    public IPage<ArticleVo> queryAuditAndPublishListByPage(ArticleQueryDto queryDto) {
        return articleService.queryAuditAndPublishListByPage(queryDto);
    }

    /**
     * 查询文章管理页文章数量统计信息
     *
     * @return ArticleCountVo
     */
    @GetMapping(value = "/queryAuditAndPublishCountInfo")
    @ApiOperation(value = "查询文章管理页文章数量统计信息")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询文章管理页文章数量统计信息", code = "ARTIQ012", level = RouterLevel.PUBLIC)
    public ArticleCountVo queryAuditAndPublishCountInfo() {
        return articleService.queryAuditAndPublishCountInfo();
    }

    /**
     * 审核文章
     *
     * @param reviewDto 审核信息
     */
    @Log
    @PostMapping(value = "/reviewArticle")
    @ApiOperation(value = "审核文章")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "审核文章", code = "ARTIU005")
    public void reviewArticle(@RequestBody @Validated ArticleReviewDto reviewDto) {
        articleService.reviewArticle(reviewDto);
    }
}
