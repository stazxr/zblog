package com.github.stazxr.zblog.portal.service.impl;

import com.github.stazxr.zblog.policy.api.SystemPolicy;

import com.github.stazxr.zblog.core.base.BaseErrorCode;

import com.github.stazxr.zblog.comment.domain.entity.Comment;
import com.github.stazxr.zblog.comment.domain.entity.CommentLike;
import com.github.stazxr.zblog.comment.domain.enums.CommentStatus;
import com.github.stazxr.zblog.comment.api.CommentApi;
import com.github.stazxr.zblog.file.api.FileApi;
import com.github.stazxr.zblog.file.api.model.FileMetadata;
import com.github.stazxr.zblog.recommend.api.RecommendApi;
import com.github.stazxr.zblog.portal.domain.entity.ArticleReaction;
import com.github.stazxr.zblog.portal.mapper.ArticleReactionMapper;
import com.github.stazxr.zblog.portal.domain.dto.ArticleReactionDto;
import com.github.stazxr.zblog.portal.domain.vo.ArticleReactionVo;
import com.github.stazxr.zblog.portal.domain.dto.query.CollectionQueryDto;
import com.github.stazxr.zblog.portal.domain.vo.CollectionItemVo;
import com.github.stazxr.zblog.visitor.api.VisitorApi;
import com.github.stazxr.zblog.visitor.api.model.VisitorIdentity;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.site.api.SiteApi;
import com.github.stazxr.zblog.site.api.model.SiteConfig;
import com.github.stazxr.zblog.site.api.model.CommentEmojiVo;
import com.github.stazxr.zblog.audit.api.AuditService;
import com.github.stazxr.zblog.audit.enums.AuditScene;
import com.github.stazxr.zblog.audit.model.AuditContext;
import com.github.stazxr.zblog.audit.model.AuditResult;
import com.github.stazxr.zblog.foundation.context.Context;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.user.domain.entity.User;
import com.github.stazxr.zblog.core.audit.AuditOperatorProvider;
import com.github.stazxr.zblog.article.domain.enums.ServiceUploadBusinessType;
import com.github.stazxr.zblog.article.domain.vo.ArticleCoverImageVo;
import com.github.stazxr.zblog.article.domain.vo.ArticleTagNameVo;
import com.github.stazxr.zblog.article.api.ArticleApi;
import com.github.stazxr.zblog.portal.domain.bo.SaveCommentResBo;
import com.github.stazxr.zblog.portal.domain.bo.UserBaseInfo;
import com.github.stazxr.zblog.portal.domain.bo.WebLoginUser;
import com.github.stazxr.zblog.portal.domain.dto.CommentDto;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalArticleQueryDto;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalCommentQueryDto;
import com.github.stazxr.zblog.portal.domain.error.PortalErrorCode;
import com.github.stazxr.zblog.portal.domain.vo.ArticleIndexVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleDetailVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalCommentVo;
import com.github.stazxr.zblog.portal.mapper.PortalMapper;
import com.github.stazxr.zblog.portal.service.CommentObjectService;
import com.github.stazxr.zblog.portal.service.PortalService;
import com.github.stazxr.zblog.portal.util.CommentContentParser;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.net.IpRegionUtils;
import com.github.stazxr.zblog.util.net.IpUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import java.util.concurrent.TimeUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 门户管理业务实现层
 *
 * @author SunTao
 * @since 2026-07-07
 */
@Service
public class PortalServiceImpl implements PortalService {

    private final RecommendApi editorial;

    private final SystemPolicy policies;

    private final PortalMapper portalMapper;

    private final ArticleReactionMapper reactionMapper;

    private final SiteApi siteApi;

    private final VisitorApi visitorApi;

    private final AuditService auditService;

    private final CommentApi commentApi;


    private final CommentObjectService commentObjectService;

    private final ArticleApi articleApi;

    private final FileApi fileApi;


    public PortalServiceImpl(RecommendApi editorial,
            SystemPolicy policies,
            PortalMapper portalMapper,
            ArticleReactionMapper reactionMapper,
            SiteApi siteApi,
            VisitorApi visitorApi,
            AuditService auditService,
            CommentApi commentApi,
            CommentObjectService commentObjectService,
            ArticleApi articleApi,
            FileApi fileApi) {
        this.editorial = editorial;
        this.policies = policies;
        this.portalMapper = portalMapper;
        this.reactionMapper = reactionMapper;
        this.siteApi = siteApi;
        this.visitorApi = visitorApi;
        this.auditService = auditService;
        this.commentApi = commentApi;
        this.commentObjectService = commentObjectService;
        this.articleApi = articleApi;
        this.fileApi = fileApi;
    }

    /**
     * 获取Web端登录用户信息
     *
     * @return WebLoginUser
     */
    @Override
    public WebLoginUser currentWebUserDetail() {
        WebLoginUser webLoginUser = new WebLoginUser();

        boolean authenticated = SecurityUtils.isAuthenticated();
        webLoginUser.setAuthenticated(authenticated);
        if (authenticated) {
            // 查询用户信息
            User loginUser = SecurityUtils.getLoginUser();
            webLoginUser.setUser(new UserBaseInfo(loginUser));
        } else {
            // 获取访客信息
            String visitorId = Context.get("x-visitor-id");
            if (StringUtils.isNotBlank(visitorId)) {
                VisitorIdentity profile = visitorApi.findIdentity(visitorId);
                webLoginUser.setUser(new UserBaseInfo(profile));
            }
        }

        return webLoginUser;
    }

    /**
     * 查询前台评论总数
     *
     * @param queryDto 查询参数
     * @return Long 评论总数
     */
    @Override
    public Long queryCommentTotal(PortalCommentQueryDto queryDto) {
        commentObjectService.checkExists(queryDto.getType(), queryDto.getObjectId());
        return portalMapper.selectCommentTotal(queryDto);
    }

    /**
     * 查询前台评论列表
     *
     * @param queryDto 查询参数
     * @return IPage<PortalCommentVo>
     */
    @Override
    public IPage<PortalCommentVo> queryCommentList(PortalCommentQueryDto queryDto) {
        commentObjectService.checkExists(queryDto.getType(), queryDto.getObjectId());
        // 读者身份只取自当前请求。
        queryDto.setUserId(null);
        queryDto.setVisitorId(null);
        if (SecurityUtils.isAuthenticated()) {
            queryDto.setUserId(SecurityUtils.getLoginId());
        } else {
            String visitorId = Context.get("x-visitor-id");
            ThrowUtils.throwIfBlank(visitorId, PortalErrorCode.EPORTA006);
            queryDto.setVisitorId(visitorId);
        }

        // 分页查询
        queryDto.checkPage();
        Page<PortalCommentVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return portalMapper.selectCommentList(page, queryDto);
    }

    /**
     * 查询前台评论回复列表
     *
     * @param queryDto 查询参数
     * @return IPage<PortalCommentVo>
     */
    @Override
    public IPage<PortalCommentVo> queryCommentReplyList(PortalCommentQueryDto queryDto) {
        Comment parent = commentApi.find(queryDto.getParentId());
        ThrowUtils.throwIf(parent == null || !CommentStatus.NORMAL.getValue().equals(parent.getStatus()), PortalErrorCode.EPORTA008);
        commentObjectService.checkExists(parent.getType(), parent.getObjectId());
        // 读者身份只取自当前请求。
        queryDto.setUserId(null);
        queryDto.setVisitorId(null);
        if (SecurityUtils.isAuthenticated()) {
            queryDto.setUserId(SecurityUtils.getLoginId());
        } else {
            String visitorId = Context.get("x-visitor-id");
            ThrowUtils.throwIfBlank(visitorId, PortalErrorCode.EPORTA006);
            queryDto.setVisitorId(visitorId);
        }

        // 分页查询
        queryDto.checkPage();
        Page<PortalCommentVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return portalMapper.selectReplyCommentList(page, queryDto);
    }

    /**
     * 新增评论
     *
     * @param request    请求信息
     * @param commentDto 评论信息
     * @return SaveCommentResBo 新增结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SaveCommentResBo saveComment(HttpServletRequest request, CommentDto commentDto) {
        // 判断用户是否登录
        boolean isAuthenticated = SecurityUtils.isAuthenticated();

        if (StringUtils.isBlank(commentDto.getContent()) || commentDto.getContent().length() > 1000
                || (commentDto.getParentId() != null && commentDto.getParentId() < 0)) {
            throw new IllegalArgumentException("评论内容应为 1 至 1000 个字符");
        }
        if (!isAuthenticated) {
            SiteConfig websiteConfig = siteApi.getConfig();
            boolean commentGuestSwitch = websiteConfig != null && Boolean.TRUE.equals(websiteConfig.getCommentGuestSwitch());
            ThrowUtils.throwIf(!commentGuestSwitch, PortalErrorCode.EPORTA009);
        }

        // 校验评论对象
        commentObjectService.checkExists(commentDto.getType(), commentDto.getObjectId());

        // 创建评论
        Long commentId = SequenceUtils.getId();
        Comment comment = new Comment();
        comment.setId(commentId);
        comment.setType(commentDto.getType());
        comment.setObjectId(commentDto.getObjectId());
        comment.setContent(commentDto.getContent());
        comment.setOriginContent(commentDto.getContent());
        comment.setParentId(commentDto.getParentId() == null ? 0L : commentDto.getParentId());
        if (isAuthenticated) {
            comment.setUserId(SecurityUtils.getLoginId());
        } else {
            String visitorId = Context.get("x-visitor-id");
            ThrowUtils.throwIfBlank(visitorId, PortalErrorCode.EPORTA006);
            comment.setVisitorId(visitorId);
        }

        // 校验父评论
        if (comment.getParentId() > 0) {
            // 存在父评论
            Comment parentComment = commentApi.find(commentDto.getParentId());
            boolean parentCommentNotExist = parentComment == null || !CommentStatus.NORMAL.getValue().equals(parentComment.getStatus());
            ThrowUtils.throwIf(parentCommentNotExist, PortalErrorCode.EPORTA008);

            // 一级评论才能作为回复归属
            ThrowUtils.throwIf(parentComment.getParentId() != 0L, PortalErrorCode.EPORTA004);

            // 防止跨对象回复
            boolean sameObj = parentComment.getObjectId().equals(commentDto.getObjectId());
            boolean sameType = parentComment.getType().equals(commentDto.getType());
            ThrowUtils.throwIf(!(sameObj && sameType), PortalErrorCode.EPORTA005);

            // 回复评论 ID 默认为一级评论
            Comment replyComment = parentComment;
            if (commentDto.getReplyCommentId() != null) {
                replyComment = commentApi.find(commentDto.getReplyCommentId());
                boolean replyCommentNotExist = replyComment == null || !CommentStatus.NORMAL.getValue().equals(replyComment.getStatus());
                ThrowUtils.throwIf(replyCommentNotExist, PortalErrorCode.EPORTA003);
            }

            // 被回复评论必须属于当前一级评论
            boolean isBellowParent = !replyComment.getId().equals(parentComment.getId()) && !replyComment.getParentId().equals(parentComment.getId());
            ThrowUtils.throwIf(isBellowParent, PortalErrorCode.EPORTA004);

            // 防止跨对象回复
            boolean sameObj2 = replyComment.getObjectId().equals(commentDto.getObjectId());
            boolean sameType2 = replyComment.getType().equals(commentDto.getType());
            ThrowUtils.throwIf(!(sameObj2 && sameType2), PortalErrorCode.EPORTA005);

            // 保存实际回复的评论 ID
            comment.setReplyCommentId(replyComment.getId());

            // 设置回复用户ID
            if (replyComment.getUserId() != null) {
                comment.setReplyUserId(replyComment.getUserId());
            }
            if (StringUtils.isNotBlank(replyComment.getVisitorId())) {
                comment.setReplyVisitorId(replyComment.getVisitorId());
            }
        }

        // 审核评论内容
        LocalDateTime now = LocalDateTime.now();
        AuditResult auditResult = auditComment(comment.getId(), comment.getContent(), comment.getUserId(), comment.getVisitorId());
        switch (auditResult.getDecision()) {
            case PASS:
                if (policies.system().path("commentReview").asBoolean(false)) {
                    comment.setStatus(CommentStatus.PENDING.getValue());
                    break;
                }
                comment.setStatus(CommentStatus.NORMAL.getValue());
                comment.setAuditReason("自动审核通过");
                comment.setAuditUser(AuditOperatorProvider.SYSTEM_USER_ID);
                comment.setContent(auditResult.getContent());
                comment.setAuditTime(now);
                break;
            case REJECT:
                comment.setStatus(CommentStatus.REJECTED.getValue());
                comment.setAuditReason(auditResult.getReason());
                comment.setAuditUser(AuditOperatorProvider.SYSTEM_USER_ID);
                comment.setAuditTime(now);
                break;
            case MANUAL:
                comment.setStatus(CommentStatus.MANUAL.getValue());
                comment.setAuditReason(auditResult.getReason());
                comment.setAuditUser(AuditOperatorProvider.SYSTEM_USER_ID);
                comment.setAuditTime(now);
                break;
            default:
                // 如果存在修改内容，则人为审核
                comment.setStatus(CommentStatus.PENDING.getValue());
        }

        // 评论内容解析
        String content = CommentContentParser.parse(comment.getContent(),
            emojiNames -> {
                Map<String, String> result = new LinkedHashMap<>();
                if (emojiNames != null && !emojiNames.isEmpty()) {
                    List<CommentEmojiVo> commentEmojiVos = siteApi.findEmojis(emojiNames);
                    for (CommentEmojiVo commentEmojiVo : commentEmojiVos) {
                        result.put(commentEmojiVo.getName(), commentEmojiVo.getUrl());
                    }
                }
                return result;
            },
            imageIds -> {
                Map<Long, String> result = new LinkedHashMap<>();
                if (imageIds != null && !imageIds.isEmpty()) {
                    for (Long imageId : imageIds) {
                        FileMetadata fileVo = fileApi.find(imageId);
                        if (fileVo != null && comment.getUserId() != null && comment.getUserId().equals(fileVo.getCreateUser())
                                && fileVo.getFileType() != null && fileVo.getFileType().matches("image/(jpeg|png|webp|gif)")) {
                            fileApi.bind(imageId, commentId, ServiceUploadBusinessType.COMMENT_IMG);
                            result.put(imageId, fileVo.getFileAccessUrl());
                        }
                    }
                }
                return result;
            }
        );
        comment.setContent(content);

        // 设置其他信息并入库
        comment.setLikeCount(0);
        comment.setReplyCount(0);
        comment.setIpAddress(IpUtils.getTrustedIp(request));
        comment.setIpSource(IpRegionUtils.getRegion(comment.getIpAddress()));
        comment.setUserAgent(IpUtils.getUserAgent(request));
        comment.setCreateTime(now);
        commentApi.save(comment);

        SaveCommentResBo res = new SaveCommentResBo();
        res.setStatus(CommentStatus.of(comment.getStatus()));
        res.setCommentId(commentId);
        if (CommentStatus.NORMAL.getValue().equals(comment.getStatus())) {
            res.setComment(portalMapper.selectCommentById(commentId));
        }
        return res;
    }

    /**
     * 点赞评论
     *
     * @param request   请求信息
     * @param commentId 评论id
     * @return true: 点赞/取消点赞成功; false: 点赞/取消点赞失败
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likeComment(HttpServletRequest request, Long commentId) {
        Comment target = commentApi.find(commentId);
        ThrowUtils.throwIf(target == null || !CommentStatus.NORMAL.getValue().equals(target.getStatus()), PortalErrorCode.EPORTA008);
        commentObjectService.checkExists(target.getType(), target.getObjectId());
        CommentLike commentLike = new CommentLike();
        commentLike.setCommentId(commentId);
        if (SecurityUtils.isAuthenticated()) {
            // 登录用户
            Long userId = SecurityUtils.getLoginId();
            commentLike.setUserId(userId);
        } else {
            // 访客
            String visitorId = Context.get("x-visitor-id");
            ThrowUtils.throwIfBlank(visitorId, PortalErrorCode.EPORTA006);
            commentLike.setVisitorId(visitorId);
        }

        // 没有用户信息，跳过
        if (commentLike.getUserId() == null && StringUtils.isBlank(commentLike.getVisitorId())) {
            return false;
        }

        commentApi.toggleLike(commentLike, IpUtils.getTrustedIp(request));

        return true;
    }

    /**
     * 删除评论
     *
     * @param commentId 评论id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId) {
        Comment comment = commentApi.find(commentId);
        boolean commentNotExist = comment == null || CommentStatus.DELETED.getValue().equals(comment.getStatus());
        ThrowUtils.throwIf(commentNotExist, BaseErrorCode.ECOREA001);
        if (SecurityUtils.isAuthenticated()) {
            // 登录用户
            Long userId = SecurityUtils.getLoginId();
            ThrowUtils.throwIf(!userId.equals(comment.getUserId()), PortalErrorCode.EPORTA007);
        } else {
            // 访客
            String visitorId = Context.get("x-visitor-id");
            ThrowUtils.throwIfBlank(visitorId, PortalErrorCode.EPORTA006);
            ThrowUtils.throwIf(!visitorId.equals(comment.getVisitorId()), PortalErrorCode.EPORTA007);
        }
        commentApi.delete(comment);
    }

    /**
     * 查询前台文章列表
     *
     * @param queryDto 查询参数
     * @return IPage<PortalArticleVo>
     */
    @Override
    public IPage<PortalArticleVo> queryArticleList(PortalArticleQueryDto queryDto) {
        return pageArticles(queryDto, null);
    }

    /** 访客返回空身份，所有文章查询均以服务端身份为准。 */
    private Long currentReader() {
        return SecurityUtils.isAuthenticated() ? SecurityUtils.getLoginId() : null;
    }

    /** 精选编号仅允许由后台推荐配置传入。 */
    private IPage<PortalArticleVo> pageArticles(PortalArticleQueryDto queryDto, List<Long> picks) {
        queryDto.checkPage();
        if (queryDto.getKeyword() != null) {
            queryDto.setKeyword(queryDto.getKeyword().trim());
            if (queryDto.getKeyword().length() > 80) {
                throw new IllegalArgumentException("搜索关键词不能超过 80 个字符");
            }
        }
        String month = queryDto.getMonth();
        if (month != null && !month.isEmpty() && !month.matches("[0-9]{4}-(0[1-9]|1[0-2])")) {
            throw new IllegalArgumentException("归档月份格式应为 yyyy-MM");
        }
        Page<PortalArticleVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        IPage<PortalArticleVo> result = portalMapper.selectArticleList(page, queryDto, currentReader(), picks);
        fillArticleCards(result.getRecords());
        return result;
    }

    /** 按文章版本批量装配标签与封面，避免逐条查询。 */
    private void fillArticleCards(List<PortalArticleVo> records) {
        List<Long> articleVersionIds = records.stream().map(PortalArticleVo::getVersionId).collect(Collectors.toList());
        if (!articleVersionIds.isEmpty()) {
            // 批量查询标签
            List<ArticleTagNameVo> tagRows = articleApi.tags(articleVersionIds);
            Map<Long, List<String>> tagMap = tagRows.stream().collect(Collectors.groupingBy(
                ArticleTagNameVo::getArticleId, Collectors.mapping(ArticleTagNameVo::getTagName, Collectors.toList())
            ));

            // 批量查询封面
            List<ArticleCoverImageVo> imageRows = articleApi.covers(articleVersionIds);
            Map<Long, List<String>> imageMap = imageRows.stream().collect(Collectors.groupingBy(
                ArticleCoverImageVo::getArticleId, Collectors.mapping(ArticleCoverImageVo::getCoverImage, Collectors.toList())
            ));

            // 回填文章标签和封面
            for (PortalArticleVo articleVo : records) {
                articleVo.setTagNames(tagMap.getOrDefault(articleVo.getVersionId(), Collections.emptyList()));
                articleVo.setCoverImageList(imageMap.getOrDefault(articleVo.getVersionId(), Collections.emptyList()));
            }
        }

    }

    /**
     * 查询精选文章列表
     *
     * @return List<PortalArticleVo>
     */
    @Override
    public List<PortalArticleVo> queryFeaturedArticleList() {
        java.util.Map<Long,com.fasterxml.jackson.databind.JsonNode> picks = editorial.featured(SecurityUtils.isAuthenticated());
        if (picks.isEmpty()) return java.util.Collections.emptyList();
        PortalArticleQueryDto query = new PortalArticleQueryDto();
        query.setPage(1);
        query.setPageSize(picks.size());
        java.util.Map<Long,PortalArticleVo> available = new java.util.HashMap<>();
        for (PortalArticleVo row : pageArticles(query, new ArrayList<>(picks.keySet())).getRecords()) available.put(row.getId(),row);
        List<PortalArticleVo> result = new java.util.ArrayList<>();
        picks.forEach((id,item) -> {
            PortalArticleVo row = available.get(id);
            if (row == null) return;
            if (!item.path("title").asText().isEmpty()) row.setTitle(item.get("title").asText());
            if (!item.path("summary").asText().isEmpty()) row.setSummary(item.get("summary").asText());
            if (!item.path("cover").asText().isEmpty()) row.setCoverImageList(java.util.Collections.singletonList(item.get("cover").asText()));
            result.add(row);
        });
        return result;
    }

    /** 汇总当前读者可见的文章导航。 */
    @Override
    public ArticleIndexVo queryArticleIndex() {
        Long reader = currentReader();
        ArticleIndexVo index = new ArticleIndexVo();
        index.setColumns(portalMapper.selectColumns(reader));
        index.setCategories(portalMapper.selectCategories(reader));
        index.setTags(portalMapper.selectTags(reader, null));
        index.setMonths(portalMapper.selectMonths(reader));
        index.setPopular(portalMapper.selectPopular(reader));
        index.setComments(portalMapper.selectLatestComments(reader));
        return index;
    }

    /** 不可见和不存在的文章返回相同结果，避免暴露受限内容。 */
    @Override
    public PortalArticleDetailVo queryArticleDetail(Long articleId) {
        Long reader = currentReader();
        PortalArticleDetailVo article = portalMapper.selectArticleDetail(reader, articleId);
        if (article == null) {
            return null;
        }
        fillArticleCards(Collections.singletonList(article));
        if (reader != null) {
            article.setReaction(reactionMapper.state(articleId, reader));
        }
        article.setLabels(portalMapper.selectTags(reader, article.getVersionId()));
        article.setPrevious(portalMapper.selectNeighbor(reader, article, true));
        article.setNext(portalMapper.selectNeighbor(reader, article, false));
        article.setRelated(portalMapper.selectRelated(reader, articleId, article.getCategoryId()));
        return article;
    }

    /** 同一账号或访客半小时内只计一次，独立于正文加载。 */
    @Override
    public boolean viewArticle(Long articleId) {
        Long reader = currentReader();
        String visitor = Context.get("x-visitor-id");
        if (reader == null && (visitor == null || !visitor.matches("[a-fA-F0-9]{32}"))) {
            return false;
        }
        Integer version = portalMapper.selectVisibleVersion(reader, articleId, false);
        if (version == null) {
            return false;
        }
        String key = "PORTAL:VIEW:" + articleId + ":" + (reader == null ? "v" + visitor : "u" + reader);
        if (!Boolean.TRUE.equals(GlobalCache.setIfAbsent(key, "1", 30, TimeUnit.MINUTES))) {
            return false;
        }
        try {
            return portalMapper.incrementViews(articleId, version) == 1;
        } catch (RuntimeException ex) {
            GlobalCache.remove(key);
            throw ex;
        }
    }

    // 评论审核
    private AuditResult auditComment(Long commentId, String content, Long userId, String visitorId) {
        AuditContext auditContext = new AuditContext(content, AuditScene.COMMENT);
        auditContext.setOid(String.valueOf(commentId));
        if (SecurityUtils.isAuthenticated()) {
            auditContext.setUid(String.valueOf(userId));
        } else {
            auditContext.setUid(visitorId);
        }
        return auditService.audit(auditContext);
    }

    /** 分页限制先于配图查询，只有公开内容可以返回到门户。 */
    @Override
    public IPage<CollectionItemVo> queryCollection(CollectionQueryDto query) {
        query.checkPage(48);
        if (!java.util.Arrays.asList("journal", "album", "photos").contains(query.getSection())
                || ("photos".equals(query.getSection()) && query.getAlbumId() == null)) {
            throw new IllegalArgumentException("内容类型或分页参数无效");
        }
        IPage<CollectionItemVo> result = portalMapper.selectCollection(new Page<>(query.getPage(), query.getPageSize()), query);
        if ("journal".equals(query.getSection()) && !result.getRecords().isEmpty()) {
            List<Long> ids = result.getRecords().stream().map(CollectionItemVo::getId).collect(Collectors.toList());
            Map<Long, List<String>> images = portalMapper.selectEssayImages(ids).stream()
                    .collect(Collectors.groupingBy(CollectionItemVo::getId,
                            Collectors.mapping(CollectionItemVo::getImage, Collectors.toList())));
            result.getRecords().forEach(item -> item.setImages(images.getOrDefault(item.getId(), Collections.emptyList())));
        }
        return result;
    }

    /** 在同一事务内按期望状态更新，重复提交不会重复计数。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleReactionVo react(ArticleReactionDto dto) {
        Long reader = SecurityUtils.getLoginId();
        Long id = dto.getArticleId();
        boolean like = "like".equals(dto.getKind());
        if (id == null || dto.getActive() == null || (!like && !"save".equals(dto.getKind()))) {
            throw new IllegalArgumentException("文章互动参数无效");
        }
        ThrowUtils.throwIf(reactionMapper.lockArticle(id) == null
                || portalMapper.selectVisibleVersion(reader, id, false) == null, PortalErrorCode.EPORTA005);
        ArticleReactionVo state = reactionMapper.state(id, reader);
        if (dto.getActive().equals(like ? state.getLiked() : state.getSaved())) {
            return state;
        }
        ArticleReaction reaction = new ArticleReaction();
        reaction.setUserId(reader);
        reaction.setArticleId(id);
        reaction.setKind(dto.getKind());
        int delta = dto.getActive() ? reactionMapper.insert(reaction) : -reactionMapper.delete(reaction);
        reactionMapper.adjust(id, dto.getKind(), delta);
        return reactionMapper.state(id, reader);
    }
}
