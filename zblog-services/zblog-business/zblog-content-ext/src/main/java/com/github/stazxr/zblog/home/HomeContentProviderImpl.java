package com.github.stazxr.zblog.home;

import com.github.stazxr.zblog.base.service.HomeContentProvider;
import com.github.stazxr.zblog.content.domain.dto.query.ArticleQueryDto;
import com.github.stazxr.zblog.content.service.ArticleService;
import com.github.stazxr.zblog.content.ext.domain.dto.query.CommentQueryDto;
import com.github.stazxr.zblog.content.ext.domain.dto.query.VisitorLogQueryDto;
import com.github.stazxr.zblog.content.ext.service.CommentService;
import com.github.stazxr.zblog.content.ext.service.VisitorLogService;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.content.domain.vo.ArticleVo;
import com.github.stazxr.zblog.content.ext.domain.vo.VisitorLogVo;

@Component
public class HomeContentProviderImpl implements HomeContentProvider {
    private final ArticleService articleService;
    private final CommentService commentService;
    private final VisitorLogService visitorLogService;

    public HomeContentProviderImpl(ArticleService articleService, CommentService commentService,
                                   VisitorLogService visitorLogService) {
        this.articleService = articleService;
        this.commentService = commentService;
        this.visitorLogService = visitorLogService;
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

    @Override
    public int pendingArticles() {
        return articleService.queryAuditAndPublishCountInfo().getPendingAuditCount();
    }

    @Override
    public long comments(Integer status) {
        CommentQueryDto query = new CommentQueryDto();
        query.setPage(1);
        query.setPageSize(1);
        query.setStatus(status);
        return commentService.queryCommentListByPage(query).getTotal();
    }

    @Override
    public Map<String, Object> visits() {
        VisitorLogQueryDto query = new VisitorLogQueryDto();
        query.setPage(1);
        query.setPageSize(100);
        Map<String, Object> result = new LinkedHashMap<>();
        IPage<VisitorLogVo> page = visitorLogService.queryVisitorLogListByPage(query);
        result.put("dates", page.getRecords().stream().filter(row -> row.getVisitTime() != null)
                .map(row -> row.getVisitTime().toLocalDate().toString()).collect(Collectors.toList()));
        result.put("partial", page.getTotal() > page.getRecords().size());
        return result;
    }
}
