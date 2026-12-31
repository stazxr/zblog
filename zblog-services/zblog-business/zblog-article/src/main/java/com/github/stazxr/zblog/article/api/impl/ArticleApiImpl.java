package com.github.stazxr.zblog.article.api.impl;

import com.github.stazxr.zblog.article.api.ArticleApi;
import com.github.stazxr.zblog.article.mapper.ArticleVersionMapper;
import com.github.stazxr.zblog.article.service.ArticleService;
import org.springframework.stereotype.Service;
import com.github.stazxr.zblog.article.domain.vo.ArticleCoverImageVo;
import com.github.stazxr.zblog.article.domain.vo.ArticleTagNameVo;
import java.util.List;

/** 文章模块对内服务 */
@Service
public class ArticleApiImpl implements ArticleApi {
    private final ArticleVersionMapper versions;
    private final ArticleService articles;

    public ArticleApiImpl(ArticleVersionMapper versions, ArticleService articles) {
        this.versions = versions;
        this.articles = articles;
    }

    @Override
    public List<ArticleTagNameVo> tags(List<Long> ids) {
        return versions.selectArticleTagNamesByArticleVersionIds(ids);
    }

    @Override
    public List<ArticleCoverImageVo> covers(List<Long> ids) {
        return versions.selectArticleCoverImagesByArticleVersionIds(ids);
    }

    @Override
    public void publishScheduled(Long articleId, Integer version) {
        articles.publishScheduled(articleId, version);
    }
}
