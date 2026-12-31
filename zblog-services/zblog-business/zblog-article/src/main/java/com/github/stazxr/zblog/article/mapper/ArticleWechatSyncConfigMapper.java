package com.github.stazxr.zblog.article.mapper;

import com.github.stazxr.zblog.core.base.BaseMapper;
import com.github.stazxr.zblog.article.domain.entity.ArticleWechatSyncConfig;
import org.apache.ibatis.annotations.Param;

/**
 * 文章微信公众号同步配置数据层
 *
 * @author SunTao
 * @since 2026-11-01
 */
public interface ArticleWechatSyncConfigMapper extends BaseMapper<ArticleWechatSyncConfig> {
    /**
     * 查询文章微信公众号同步配置信息
     *
     * @param articleId 文章id
     * @return ArticleWechatSyncConfig
     */
    ArticleWechatSyncConfig selectByArticleId(@Param("articleId") Long articleId);
}
