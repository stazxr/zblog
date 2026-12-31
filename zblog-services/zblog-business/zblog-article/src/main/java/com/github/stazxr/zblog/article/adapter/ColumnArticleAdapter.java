package com.github.stazxr.zblog.article.adapter;

import com.github.stazxr.zblog.column.spi.ColumnArticleProvider;
import com.github.stazxr.zblog.article.mapper.ArticleMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/** 复用文章列表的专栏候选规则 */
@Component
public class ColumnArticleAdapter implements ColumnArticleProvider {
    private final ArticleMapper articleMapper;

    public ColumnArticleAdapter(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }

    @Override
    public List<Long> selectColumnCandidateIds(Set<Long> ids) {
        return articleMapper.selectColumnCandidateIds(ids);
    }
}
