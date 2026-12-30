package com.github.stazxr.zblog.portal.service.impl;

import com.github.stazxr.zblog.base.operations.EditorialService;
import com.github.stazxr.zblog.base.operations.PolicyService;
import com.github.stazxr.zblog.portal.domain.entity.ArticleReaction;
import com.github.stazxr.zblog.portal.mapper.ArticleReactionMapper;
import com.github.stazxr.zblog.portal.domain.dto.ArticleReactionDto;
import com.github.stazxr.zblog.portal.domain.vo.ArticleReactionVo;
import com.github.stazxr.zblog.portal.domain.dto.query.CollectionQueryDto;
import com.github.stazxr.zblog.portal.domain.vo.CollectionItemVo;
import com.github.stazxr.zblog.portal.domain.vo.ReleaseVo;
import com.github.stazxr.zblog.portal.domain.dto.query.ReleaseQueryDto;
import cn.hutool.http.useragent.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.audit.api.AuditService;
import com.github.stazxr.zblog.audit.enums.AuditScene;
import com.github.stazxr.zblog.audit.model.AuditContext;
import com.github.stazxr.zblog.audit.model.AuditResult;
import com.github.stazxr.zblog.foundation.context.Context;
import com.github.stazxr.zblog.foundation.encryption.util.Md5Utils;
import com.github.stazxr.zblog.foundation.exception.ServiceException;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.base.domain.entity.FileRelation;
import com.github.stazxr.zblog.base.domain.entity.User;
import com.github.stazxr.zblog.base.domain.vo.FileVo;
import com.github.stazxr.zblog.base.mapper.FileMapper;
import com.github.stazxr.zblog.base.mapper.FileRelationMapper;
import com.github.stazxr.zblog.base.util.Constants;
import com.github.stazxr.zblog.content.domain.enums.ServiceUploadBusinessType;
import com.github.stazxr.zblog.content.domain.vo.ArticleCoverImageVo;
import com.github.stazxr.zblog.content.domain.vo.ArticleTagNameVo;
import com.github.stazxr.zblog.content.ext.domain.entity.*;
import com.github.stazxr.zblog.content.ext.domain.enums.*;
import com.github.stazxr.zblog.content.ext.domain.error.FriendLinkErrorCode;
import com.github.stazxr.zblog.content.ext.domain.vo.*;
import com.github.stazxr.zblog.content.ext.mapper.*;
import com.github.stazxr.zblog.content.mapper.ArticleVersionMapper;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.portal.domain.bo.SaveCommentResBo;
import com.github.stazxr.zblog.portal.domain.bo.UserBaseInfo;
import com.github.stazxr.zblog.portal.domain.bo.WebInitInfo;
import com.github.stazxr.zblog.portal.domain.bo.WebLoginUser;
import com.github.stazxr.zblog.portal.domain.dto.ApplyFriendLinkDto;
import com.github.stazxr.zblog.portal.domain.dto.BarrageMessageDto;
import com.github.stazxr.zblog.portal.domain.dto.CommentDto;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalArticleQueryDto;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalCommentQueryDto;
import com.github.stazxr.zblog.portal.domain.error.PortalErrorCode;
import com.github.stazxr.zblog.portal.domain.vo.ArticleIndexVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleDetailVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleVo;
import com.github.stazxr.zblog.portal.domain.vo.PortalCommentVo;
import com.github.stazxr.zblog.portal.mapper.PortalMapper;
import com.github.stazxr.zblog.portal.publisher.BarrageMessagePublisher;
import com.github.stazxr.zblog.portal.service.CommentObjectService;
import com.github.stazxr.zblog.portal.service.PortalService;
import com.github.stazxr.zblog.portal.util.CommentContentParser;
import com.github.stazxr.zblog.portal.util.VisitorUtil;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.http.UrlUtils;
import com.github.stazxr.zblog.util.net.IpRegion;
import com.github.stazxr.zblog.util.net.IpRegionUtils;
import com.github.stazxr.zblog.util.net.IpUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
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
@RequiredArgsConstructor
public class PortalServiceImpl implements PortalService {
    private static final Logger log = LoggerFactory.getLogger(PortalServiceImpl.class);

    private final EditorialService editorial;

    private final PolicyService policies;

    private final PortalMapper portalMapper;

    private final ArticleReactionMapper reactionMapper;

    private final WebsiteConfigMapper websiteConfigMapper;

    private final WebsiteLinkConfigMapper websiteLinkConfigMapper;

    private final ThemeMapper themeMapper;

    private final ThemePageMapper themePageMapper;

    private final VisitorMapper visitorMapper;

    private final VisitorProfileMapper visitorProfileMapper;

    private final VisitorLogMapper visitorLogMapper;

    private final AuditService auditService;

    private final BarrageMessageMapper barrageMessageMapper;

    private final BarrageMessageLikeMapper barrageMessageLikeMapper;

    private final BarrageMessagePublisher barrageMessagePublisher;

    private final FriendLinkMapper friendLinkMapper;

    private final FriendLinkStatMapper friendLinkStatMapper;

    private final FriendLinkClickLogMapper friendLinkClickLogMapper;

    private final CommentEmojiMapper commentEmojiMapper;

    private final CommentMapper commentMapper;

    private final CommentLikeMapper commentLikeMapper;

    private final CommentObjectService commentObjectService;

    private final ArticleVersionMapper articleVersionMapper;

    private final FileMapper fileMapper;

    private final FileRelationMapper fileRelationMapper;

    /**
     * 获取网站初始化信息
     *
     * @return WebInitInfo
     */
    @Override
    public WebInitInfo init() {
        WebInitInfo webInitInfo = new WebInitInfo();
        WebsiteConfig config = websiteConfigMapper.selectById(1L);
        webInitInfo.setConfig(config);
        Map<String, List<ThemePageVo>> pages = queryPageInfo();
        webInitInfo.setPages(pages);
        List<WebsiteLinkConfigVo> websiteLinks = websiteLinkConfigMapper.selectPortalWebsiteLinks();
        Map<String, String> links = new LinkedHashMap<>();
        for (WebsiteLinkConfigVo websiteLink : websiteLinks) {
            if (StringUtils.isNotBlank(websiteLink.getLinkUrl())) {
                links.put(websiteLink.getLinkType(), websiteLink.getLinkUrl());
            }
        }
        webInitInfo.setLinks(links);
        return webInitInfo;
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
                VisitorProfile profile = visitorProfileMapper.selectById(visitorId);
                webLoginUser.setUser(new UserBaseInfo(profile));
            }
        }

        return webLoginUser;
    }

    /**
     * 查询博客页面信息
     *
     * @return Map<String, List<ThemePageVo>>
     *     K: pageLabel
     *     V: List<ThemePageVo>
     */
    @Override
    public Map<String, List<ThemePageVo>> queryPageInfo() {
        // 获取客户端类型
        String clientType = Context.get("x-client-type");
        ThemeType themeType = "01".equals(clientType) ? ThemeType.MOBILE : ThemeType.PC;

        ThemeVo themeVo = null; // 当前主题
        if (SecurityUtils.isAuthenticated()) { // 用户已登录，查询用户当前激活主题
            Long loginId = SecurityUtils.getLoginId();
            themeVo = themeMapper.selectUserCurrentTheme(loginId, themeType);
        }

        if (themeVo == null) { // 查询系统默认主题
            themeVo = themeMapper.selectDefaultTheme(themeType);
        }

        // 查询主题页面
        List<ThemePageVo> themePages = themePageMapper.selectPortalPages(themeVo == null ? null : themeVo.getId());
        Map<String, List<ThemePageVo>> themeMap = new LinkedHashMap<>();
        for (ThemePageVo themePage : themePages) {
            List<ThemePageVo> pages = themeMap.getOrDefault(themePage.getPageLabel(), new ArrayList<>());
            pages.add(themePage);
            themeMap.putIfAbsent(themePage.getPageLabel(), pages);
        }
        return themeMap;
    }

    /**
     * 记录访客信息
     *
     * @param request    请求信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordVisitor(HttpServletRequest request) {
        String visitorId = Context.get("x-visitor-id");
        if (StringUtils.isBlank(visitorId)) {
            return;
        }

        // 获取请求信息
        String ip = IpUtils.getTrustedIp(request);
        String ua = IpUtils.getUserAgent(request);
        LocalDateTime now = LocalDateTime.now();
        Long userId = SecurityUtils.isAuthenticated() ? SecurityUtils.getLoginId() : null;

        // 查询访客信息
        Visitor visitor = visitorMapper.selectById(visitorId);
        if (visitor == null) {
            visitor = new Visitor();
            visitor.setVisitorId(visitorId);
            visitor.setUserId(userId);
            fillVisitorIpInfo(visitor, ip);
            fillVisitorUserAgent(visitor, ua);
            visitor.setFirstVisitTime(now);
            visitor.setLastVisitDate(LocalDate.now());
            visitor.setCreateTime(now);
            visitorMapper.insert(visitor);

            VisitorProfile profile = new VisitorProfile();
            profile.setVisitorId(visitorId);
            profile.setNickname(generateVisitorNickname(visitorId));
            profile.setAvatar(generateVisitorAvatar(visitorId));
            visitorProfileMapper.insert(profile);
        } else {
            boolean change = false;
            if (StringUtils.isNotBlank(ip) && !ip.equals(visitor.getIp())) {
                change = true;
                fillVisitorIpInfo(visitor, ip);
            }
            if (StringUtils.isNotBlank(ua) && !ua.equals(visitor.getUserAgent())) {
                change = true;
                fillVisitorUserAgent(visitor, ua);
            }
            if (visitor.getUserId() == null && userId != null) {
                // 访客ID只能绑定一次用户ID，不能切绑
                change = true;
                visitor.setUserId(userId);
            }
            if (!LocalDate.now().equals(visitor.getLastVisitDate())) {
                change = true;
                visitor.setLastVisitDate(LocalDate.now());
                visitor.setUpdateTime(now);
            }

            if (change) {
                visitorMapper.updateById(visitor);
            }
        }
    }

    /**
     * 记录访客日志
     *
     * @param request 请求信息
     */
    @Override
    public void recordVisitorLog(HttpServletRequest request) {
        try {
            String visitorId = Context.get("x-visitor-id");
            String path = Context.get("x-page-path");
            String title = Context.get("x-page-title");
            String type = Context.get("x-page-type");
            if (StringUtils.hasBlank(visitorId, path, title, type)) {
                return;
            }

            try {
                title = URLDecoder.decode(title, StandardCharsets.UTF_8.name());
            } catch (Exception e) {
                log.error("decode title error: {}", title, e);
            }

            VisitorLog visitorLog = new VisitorLog();
            visitorLog.setId(SequenceUtils.getId());
            visitorLog.setVisitorId(visitorId);
            visitorLog.setUserId(SecurityUtils.isAuthenticated() ? SecurityUtils.getLoginId() : null);
            visitorLog.setPath(path);
            visitorLog.setTitle(title);
            visitorLog.setType(type);
            visitorLog.setReferer(request.getHeader("Referer"));
            fillVisitorLogIpInfo(visitorLog, IpUtils.getTrustedIp(request));
            fillVisitorLogUserAgent(visitorLog, IpUtils.getUserAgent(request));
            visitorLog.setVisitTime(LocalDateTime.now());
            visitorLogMapper.insert(visitorLog);
        } catch (Exception e) {
            log.error("记录访客日志失败", e);
        }
    }

    /**
     * 查询最新弹幕列表
     *
     * @return List<BarrageMessageVo>
     */
    @Override
    public List<BarrageMessageVo> queryBarrageMessageList() {
        WebsiteConfig websiteConfig = websiteConfigMapper.selectById(1L);
        return barrageMessageMapper.selectLastedBarrageMessageList(websiteConfig.getBarrageMessageLoadSize());
    }

    /**
     * 新增弹幕
     *
     * @param request           请求信息
     * @param barrageMessageDto 弹幕信息
     */
    @Override
    public void addBarrageMessage(HttpServletRequest request, BarrageMessageDto barrageMessageDto) {
        // 生成弹幕id
        Long messageId = SequenceUtils.getId();

        // 1.审核
        String content = barrageMessageDto.getContent().trim();
        if (content.length() > 200) {
            throw new IllegalArgumentException("弹幕不能超过 200 个字符");
        }
        AuditResult auditResult = auditBarrageMessage(messageId, content);

        // 2.入库
        BarrageMessage message = buildBarrageMessage(request, content, messageId, auditResult);
        ThrowUtils.when(barrageMessageMapper.insert(message) != 1).system(BaseErrorCode.SCOREA001);

        // 3.广播
        if (BarrageMessageAuditStatus.APPROVED.getStatus().equals(message.getAuditStatus())) {
            // 公开频道只发送展示字段，避免暴露 IP、访客标识、设备和审核记录。
            BarrageMessageVo published = new BarrageMessageVo();
            published.setId(messageId);
            published.setContent(message.getContent());
            published.setNickname(message.getNickname());
            published.setAvatar(message.getAvatar());
            published.setColor(message.getColor());
            published.setLikeCount(0);
            barrageMessagePublisher.send(published);
        }
    }

    /**
     * 点赞弹幕
     *
     * @param request 请求信息
     * @param barrageMessageId 弹幕id
     * @return boolean true:点赞成功 false:已点赞
     */
    @Override
    public boolean likeBarrageMessage(HttpServletRequest request, Long barrageMessageId) {
        boolean authenticated = SecurityUtils.isAuthenticated();
        BarrageMessageLike newLike = null;
        if (authenticated) {
            Long userId = SecurityUtils.getLoginId();
            BarrageMessageLike like = barrageMessageLikeMapper.selectOneByUserId(barrageMessageId, userId);
            if (like == null) {
                newLike = new BarrageMessageLike();
                newLike.setUserId(userId);
            }
        } else {
            String visitorId = Context.get("x-visitor-id");
            if (StringUtils.isBlank(visitorId)) {
                return false;
            }
            BarrageMessageLike like = barrageMessageLikeMapper.selectOneByVisitorId(barrageMessageId, visitorId);
            if (like == null) {
                newLike = new BarrageMessageLike();
                newLike.setVisitorId(visitorId);
            }
        }

        if (newLike != null) {
            newLike.setId(SequenceUtils.getId());
            newLike.setBarrageMessageId(barrageMessageId);
            newLike.setIp(IpUtils.getTrustedIp(request));
            newLike.setUserAgent(IpUtils.getUserAgent(request));
            newLike.setCreateTime(LocalDateTime.now());
            barrageMessageLikeMapper.insert(newLike);
            return true;
        }

        return false;
    }

    /**
     * 查询前台友链列表
     *
     * @return Map<String, List<FriendLinkVo>>
     */
    @Override
    public Map<String, List<FriendLinkVo>> queryFriendLinkList() {
        List<FriendLinkVo> friendLinks = friendLinkMapper.selectWebFriendLinkList();
        return friendLinks.stream().collect(Collectors.groupingBy(
            f -> f.getLinkType().toString(),
            LinkedHashMap::new,
            Collectors.collectingAndThen(
                Collectors.toList(),
                list -> list.stream().sorted(
                    Comparator.comparing(FriendLinkVo::getSort).reversed()
                            .thenComparing(FriendLinkVo::getCreateTime)
                ).collect(Collectors.toList())
            )
        ));
    }

    /**
     * 友链申请
     *
     * @param friendLinkDto 友链信息
     */
    @Override
    public void applyFriendLink(ApplyFriendLinkDto friendLinkDto) {
        WebsiteConfig websiteConfig = websiteConfigMapper.selectById(1L);
        ThrowUtils.throwIf(!websiteConfig.getFriendLinkApplySwitch(), PortalErrorCode.EPORTA001);

        // 获取友链信息
        FriendLink friendLink = new FriendLink();
        friendLink.setId(SequenceUtils.getId());
        friendLink.setName(friendLinkDto.getName().trim());
        try {
            friendLink.setUrl(UrlUtils.normalize(friendLinkDto.getUrl()));
        } catch (Exception e) {
            throw new ServiceException(FriendLinkErrorCode.ELINKA002, e);
        }
        try {
            friendLink.setLogo(UrlUtils.normalize(friendLinkDto.getLogo()));
        } catch (Exception e) {
            throw new ServiceException(FriendLinkErrorCode.ELINKA003, e);
        }
        friendLink.setDescription(friendLinkDto.getDescription().trim());
        friendLink.setEmail(friendLinkDto.getEmail()); // 暂不使用
        friendLink.setContact(friendLinkDto.getContact()); // 暂不使用
        friendLink.setLinkType(FriendLinkType.NORMAL.getType());
        friendLink.setStatus(FriendLinkStatus.PENDING.getStatus());
        friendLink.setIsVisible(true);
        friendLink.setAllowFollow(false);
        friendLink.setCheckEnabled(false);
        friendLink.setSort(0);
        // 友链信息检查
        ThrowUtils.throwIf(checkFriendLinkUrlExist(friendLink), FriendLinkErrorCode.ELINKA001);
        // 新增友链
        ThrowUtils.when(friendLinkMapper.insert(friendLink) != 1).system(BaseErrorCode.SCOREA001);
    }

    /**
     * 记录友链点击日志
     *
     * @param request      请求信息
     * @param friendLinkId 友链id
     */
    @Override
    public void recordFriendLinkClickLog(HttpServletRequest request, Long friendLinkId) {
        try {
            // 查询友链信息
            FriendLink friendLink = friendLinkMapper.selectById(friendLinkId);
            ThrowUtils.throwIfNull(friendLink, BaseErrorCode.ECOREA001);

            // 记录点击日志
            FriendLinkClickLog clickLog = new FriendLinkClickLog();
            clickLog.setId(SequenceUtils.getId());
            clickLog.setLinkId(friendLinkId);
            clickLog.setVisitorId(Context.get("x-visitor-id"));
            clickLog.setIp(IpUtils.getTrustedIp(request));
            clickLog.setCreateTime(LocalDateTime.now());
            friendLinkClickLogMapper.insert(clickLog);
            friendLinkStatMapper.incrementClickCount(friendLinkId);
        } catch (Exception e) {
            log.error("记录友链访问日志失败", e);
        }
    }

    /**
     * 查询评论表情包
     *
     * @return List<CommentEmojiVo>
     */
    @Override
    public List<CommentEmojiVo> queryCommentImageList() {
        return commentEmojiMapper.selectCommentEmojis();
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
        Comment parent = commentMapper.selectById(queryDto.getParentId());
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
            WebsiteConfig websiteConfig = websiteConfigMapper.selectById(1L);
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
            Comment parentComment = commentMapper.selectById(commentDto.getParentId());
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
                replyComment = commentMapper.selectById(commentDto.getReplyCommentId());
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
                comment.setAuditUser(Constants.SYSTEM_USER_ID);
                comment.setContent(auditResult.getContent());
                comment.setAuditTime(now);
                break;
            case REJECT:
                comment.setStatus(CommentStatus.REJECTED.getValue());
                comment.setAuditReason(auditResult.getReason());
                comment.setAuditUser(Constants.SYSTEM_USER_ID);
                comment.setAuditTime(now);
                break;
            case MANUAL:
                comment.setStatus(CommentStatus.MANUAL.getValue());
                comment.setAuditReason(auditResult.getReason());
                comment.setAuditUser(Constants.SYSTEM_USER_ID);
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
                    List<CommentEmojiVo> commentEmojiVos = commentEmojiMapper.selectCommentEmojisNames(emojiNames);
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
                        FileVo fileVo = fileMapper.selectFileDetailById(imageId);
                        if (fileVo != null && comment.getUserId() != null && comment.getUserId().equals(fileVo.getCreateUser())
                                && fileVo.getFileType() != null && fileVo.getFileType().matches("image/(jpeg|png|webp|gif)")) {
                            FileRelation fileRelation = new FileRelation();
                            fileRelation.setFileId(imageId);
                            fileRelation.setBusinessId(commentId);
                            fileRelation.setBusinessType(ServiceUploadBusinessType.COMMENT_IMG);
                            fileRelationMapper.insert(fileRelation);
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
        commentMapper.insert(comment);

        // 更新一级评论回复数量
        if (comment.getParentId() != 0 && CommentStatus.NORMAL.getValue().equals(comment.getStatus())) {
            commentMapper.incrementReplyCount(comment.getParentId());
        }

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
        Comment target = commentMapper.selectById(commentId);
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

        if (commentLikeMapper.isLiked(commentLike)) {
            // 取消点赞
            commentLikeMapper.deleteCommentLike(commentLike);
            commentMapper.decrementLikeCount(commentId);
        } else {
            // 点赞
            commentLike.setId(SequenceUtils.getId());
            String ip = IpUtils.getTrustedIp(request);
            commentLike.setIpAddress(ip);
            commentLike.setIpSource(IpRegionUtils.getRegion(ip));
            commentLike.setCreateTime(LocalDateTime.now());
            commentLikeMapper.insert(commentLike);
            commentMapper.incrementLikeCount(commentId);
        }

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
        Comment comment = commentMapper.selectById(commentId);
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
        ThrowUtils.throwIf(commentMapper.deleteComment(commentId, comment.getStatus()) != 1, BaseErrorCode.ECOREA005);
        if (comment.getParentId() != 0 && CommentStatus.NORMAL.getValue().equals(comment.getStatus())) {
            commentMapper.decrementReplyCount(comment.getParentId());
        }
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
        if (queryDto.getPage() < 1 || queryDto.getPageSize() < 1 || queryDto.getPageSize() > 100) {
            throw new IllegalArgumentException("每页数量应为 1 至 100，页码从 1 开始");
        }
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
            List<ArticleTagNameVo> tagRows = articleVersionMapper.selectArticleTagNamesByArticleVersionIds(articleVersionIds);
            Map<Long, List<String>> tagMap = tagRows.stream().collect(Collectors.groupingBy(
                ArticleTagNameVo::getArticleId, Collectors.mapping(ArticleTagNameVo::getTagName, Collectors.toList())
            ));

            // 批量查询封面
            List<ArticleCoverImageVo> imageRows = articleVersionMapper.selectArticleCoverImagesByArticleVersionIds(articleVersionIds);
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

    // 留言审核
    private AuditResult auditBarrageMessage(Long messageId, String content) {
        AuditContext auditContext = new AuditContext(content, AuditScene.BARRAGE);
        auditContext.setOid(String.valueOf(messageId));
        if (SecurityUtils.isAuthenticated()) {
            auditContext.setUid(String.valueOf(SecurityUtils.getLoginId()));
        } else {
            String visitorId = Context.get("x-visitor-id");
            if (StringUtils.isNotBlank(visitorId)) {
                auditContext.setUid(visitorId);
            }
        }
        return auditService.audit(auditContext);
    }

    private BarrageMessage buildBarrageMessage(HttpServletRequest request,
            String content, Long messageId, AuditResult auditResult) {
        BarrageMessage message = new BarrageMessage();
        message.setId(messageId);
        message.setContent(content);
        if (SecurityUtils.isAuthenticated()) {
            User user = SecurityUtils.getLoginUser();
            message.setUserId(user.getId());
            message.setNickname(user.getNickname());
            message.setAvatar(user.getHeadImgUrl());
        } else {
            String visitorId = Context.get("x-visitor-id");
            VisitorProfile profile = null;
            if (StringUtils.isNotBlank(visitorId)) {
                message.setVisitorId(visitorId);
                profile = visitorProfileMapper.selectById(visitorId);
            }

            if (profile != null) {
                message.setNickname(profile.getNickname());
                message.setAvatar(profile.getAvatar());
            } else {
                message.setNickname("游客" + RandomStringUtils.randomAlphanumeric(4).toUpperCase());
            }
        }

        LocalDateTime now = LocalDateTime.now();
        switch (auditResult.getDecision()) {
            case PASS:
                message.setAuditStatus(BarrageMessageAuditStatus.APPROVED.getStatus());
                message.setAuditReason("自动审核通过");
                message.setContent(auditResult.getContent());
                message.setAuditUserId(Constants.SYSTEM_USER_ID);
                message.setAuditTime(now);
                break;
            case REJECT:
                message.setAuditStatus(BarrageMessageAuditStatus.REJECTED.getStatus());
                message.setAuditReason(auditResult.getReason());
                message.setAuditUserId(Constants.SYSTEM_USER_ID);
                message.setAuditTime(now);
                break;
            case MANUAL:
                message.setAuditStatus(BarrageMessageAuditStatus.MANUAL.getStatus());
                message.setAuditReason(auditResult.getReason());
                message.setAuditUserId(Constants.SYSTEM_USER_ID);
                message.setAuditTime(now);
                break;
            default:
                // 如果存在修改内容，则人为审核
                message.setAuditStatus(BarrageMessageAuditStatus.PENDING.getStatus());
        }

        String ip = IpUtils.getTrustedIp(request);
        String userAgent = IpUtils.getUserAgent(request);
        message.setIp(ip);
        message.setIpRegion(IpRegionUtils.getRegion(ip));
        message.setUserAgent(userAgent);
        message.setDeviceId(Md5Utils.md5(ip + userAgent));
        message.setColor("#FFFFFF");
        message.setCreateTime(now);
        return message;
    }

    private void fillVisitorIpInfo(Visitor visitor, String ip) {
        if (StringUtils.isBlank(ip) || visitor == null) {
            return;
        }

        visitor.setIp(ip);
        IpRegion search = IpRegionUtils.search(ip);
        visitor.setCountry(search.getCountry());
        visitor.setProvince(search.getProvince());
        visitor.setCity(search.getCity());
        visitor.setDistrict(null);
        visitor.setIsp(search.getIsp());
    }

    private void fillVisitorUserAgent(Visitor visitor, String ua) {
        if (StringUtils.isBlank(ua) || visitor == null) {
            return;
        }

        try {
            visitor.setUserAgent(ua);
            UserAgent userAgent = UserAgentUtil.parse(ua);
            if (userAgent == null) {
                return;
            }

            Browser browser = userAgent.getBrowser();
            if (browser != null) {
                visitor.setBrowser(browser.getName());
                visitor.setBrowserVersion(browser.getVersion(ua));
            }

            OS os = userAgent.getOs();
            if (os != null) {
                visitor.setOs(os.getName());
            }

            Platform platform = userAgent.getPlatform();
            if (platform != null) {
                visitor.setDeviceType(detectDeviceType(platform));
            }
        } catch (Exception e) {
            log.error("parse user agent error: {}", ua, e);
        }
    }

    private void fillVisitorLogIpInfo(VisitorLog visitorLog, String ip) {
        if (StringUtils.isNotBlank(ip) && visitorLog != null) {
            visitorLog.setIp(ip);
            IpRegion search = IpRegionUtils.search(ip);
            visitorLog.setCountry(search.getCountry());
            visitorLog.setProvince(search.getProvince());
            visitorLog.setCity(search.getCity());
            visitorLog.setDistrict(null);
            visitorLog.setIsp(search.getIsp());
        }
    }

    private void fillVisitorLogUserAgent(VisitorLog visitorLog, String ua) {
        if (StringUtils.isBlank(ua) || visitorLog == null) {
            return;
        }

        try {
            visitorLog.setUserAgent(ua);
            UserAgent userAgent = UserAgentUtil.parse(ua);
            if (userAgent == null) {
                return;
            }

            Browser browser = userAgent.getBrowser();
            if (browser != null) {
                visitorLog.setBrowser(browser.getName());
                visitorLog.setBrowserVersion(browser.getVersion(ua));
            }

            OS os = userAgent.getOs();
            if (os != null) {
                visitorLog.setOs(os.getName());
            }

            Platform platform = userAgent.getPlatform();
            if (platform != null) {
                visitorLog.setDeviceType(detectDeviceType(platform));
            }
        } catch (Exception e) {
            log.error("parse user agent error: {}", ua, e);
        }
    }

    private String detectDeviceType(Platform platform) {
        return platform.getName();
    }

    private String generateVisitorNickname(String visitorId) {
        return VisitorUtil.getNickname(visitorId);
    }

    private String generateVisitorAvatar(String visitorId) {
        return VisitorUtil.getAvatar(visitorId);
    }

    private boolean checkFriendLinkUrlExist(FriendLink friendLink) {
        if (friendLink.getUrl() != null) {
            LambdaQueryWrapper<FriendLink> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FriendLink::getUrl, friendLink.getUrl());
            if (friendLink.getId() != null) {
                queryWrapper.ne(FriendLink::getId, friendLink.getId());
            }
            return friendLinkMapper.exists(queryWrapper);
        }
        return false;
    }

    /** 分页限制先于配图查询，只有公开内容可以返回到门户。 */
    @Override
    public IPage<CollectionItemVo> queryCollection(CollectionQueryDto query) {
        query.checkPage();
        if (!java.util.Arrays.asList("journal", "album", "photos").contains(query.getSection())
                || query.getPage() < 1 || query.getPageSize() < 1 || query.getPageSize() > 48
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

    /** 限制单次读取的更新说明数量。 */
    @Override
    public IPage<ReleaseVo> queryReleases(ReleaseQueryDto query) {
        query.checkPage();
        if (query.getPage() < 1 || query.getPageSize() < 1 || query.getPageSize() > 30) {
            throw new IllegalArgumentException("分页参数超出范围");
        }
        return portalMapper.selectReleases(new Page<>(query.getPage(), query.getPageSize()));
    }
}
