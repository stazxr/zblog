package com.github.stazxr.zblog.site.api.impl;

import com.github.stazxr.zblog.site.api.SiteApi;
import com.github.stazxr.zblog.site.api.model.CommentEmojiVo;
import com.github.stazxr.zblog.site.api.model.SiteConfig;
import com.github.stazxr.zblog.site.domain.entity.WebsiteConfig;
import com.github.stazxr.zblog.site.domain.vo.WebsiteLinkConfigVo;
import com.github.stazxr.zblog.site.mapper.CommentEmojiMapper;
import com.github.stazxr.zblog.site.mapper.WebsiteConfigMapper;
import com.github.stazxr.zblog.site.mapper.WebsiteLinkConfigMapper;
import com.github.stazxr.zblog.util.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 站点公开配置查询实现 */
@Service
public class SiteApiImpl implements SiteApi {
    private final WebsiteConfigMapper configMapper;
    private final WebsiteLinkConfigMapper linkMapper;
    private final CommentEmojiMapper emojiMapper;

    public SiteApiImpl(WebsiteConfigMapper configMapper,
            WebsiteLinkConfigMapper linkMapper,
            CommentEmojiMapper emojiMapper) {
        this.configMapper = configMapper;
        this.linkMapper = linkMapper;
        this.emojiMapper = emojiMapper;
    }

    @Override
    public SiteConfig getConfig() {
        WebsiteConfig config = configMapper.selectById(1L);
        if (config == null) {
            return null;
        }
        SiteConfig result = new SiteConfig();
        BeanUtils.copyProperties(config, result);
        return result;
    }

    @Override
    public Map<String, String> getLinks() {
        Map<String, String> links = new LinkedHashMap<>();
        for (WebsiteLinkConfigVo link : linkMapper.selectPortalWebsiteLinks()) {
            if (StringUtils.isNotBlank(link.getLinkUrl())) {
                links.put(link.getLinkType(), link.getLinkUrl());
            }
        }
        return links;
    }

    @Override
    public List<CommentEmojiVo> getEmojis() {
        return emojiMapper.selectCommentEmojis();
    }

    @Override
    public List<CommentEmojiVo> findEmojis(Set<String> names) {
        return names == null || names.isEmpty() ? Collections.emptyList() : emojiMapper.selectCommentEmojisNames(names);
    }
}
