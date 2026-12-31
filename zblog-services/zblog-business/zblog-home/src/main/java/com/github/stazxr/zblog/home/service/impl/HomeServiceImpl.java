package com.github.stazxr.zblog.home.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.article.domain.dto.query.ArticleQueryDto;
import com.github.stazxr.zblog.article.domain.vo.ArticleVo;
import com.github.stazxr.zblog.article.service.ArticleService;
import com.github.stazxr.zblog.user.api.UserApi;
import com.github.stazxr.zblog.comment.domain.dto.query.CommentQueryDto;
import com.github.stazxr.zblog.comment.service.CommentService;
import com.github.stazxr.zblog.home.service.HomeService;
import com.github.stazxr.zblog.visitor.api.VisitorApi;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 管理端首页统计，按面板分别查询 */
@Service
@Transactional(readOnly = true)
public class HomeServiceImpl implements HomeService {
    private final ArticleService articleService;
    private final CommentService commentService;
    private final VisitorApi visitorApi;
    private final UserApi userApi;

    public HomeServiceImpl(ArticleService articleService, CommentService commentService,
            VisitorApi visitorApi, UserApi userApi) {
        this.userApi = userApi;
        this.articleService = articleService;
        this.commentService = commentService;
        this.visitorApi = visitorApi;
    }

    @Override
    public Map<String, Object> myArticles() {
        ArticleQueryDto query = new ArticleQueryDto();
        query.setPage(1);
        query.setPageSize(5);
        query.setTagStatus("1");
        Map<String, Object> result = new LinkedHashMap<>();
        IPage<ArticleVo> page = articleService.queryMyArticleListByPage(query);
        result.put("total", page.getTotal());
        result.put("records", page.getRecords().stream().map(article -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", article.getId());
            row.put("title", article.getTitle());
            row.put("articleStatus", article.getArticleStatus());
            row.put("deleteFlag", article.getDeleteFlag());
            row.put("updateTime", article.getUpdateTime() == null ? null : article.getUpdateTime().toString());
            return row;
        }).collect(Collectors.toList()));
        return result;
    }

    private long countComments(Integer status) {
        CommentQueryDto query = new CommentQueryDto();
        query.setPage(1);
        query.setPageSize(1);
        query.setStatus(status);
        return commentService.queryCommentListByPage(query).getTotal();
    }

    @Override
    public Map<String, Object> visits() {
        // 多取一条判断是否截断，避免统计整张日志表
        List<LocalDateTime> times = visitorApi.recentVisits(101);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dates", times.stream().limit(100).map(time -> time.toLocalDate().toString())
                .collect(Collectors.toList()));
        result.put("partial", times.size() > 100);
        return result;
    }

    @Override
    public Map<String, Object> articleReview() {
        return Collections.singletonMap("pendingAuditCount", articleService.queryAuditAndPublishCountInfo().getPendingAuditCount());
    }

    @Override
    public Map<String, Object> comments() {
        return Collections.singletonMap("total", countComments(null));
    }

    @Override
    public Map<String, Object> pendingComments() {
        return Collections.singletonMap("total", countComments(0));
    }

    @Override
    public Map<String, Object> users() {
        return Collections.singletonMap("total", userApi.countUsers());
    }
}
