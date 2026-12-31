package com.github.stazxr.zblog.site.api;

import com.github.stazxr.zblog.site.api.model.CommentEmojiVo;
import com.github.stazxr.zblog.site.api.model.SiteConfig;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** 站点公开配置查询 */
public interface SiteApi {
    /** 获取站点配置，未初始化时返回 null */
    SiteConfig getConfig();

    /** 按链接类型返回门户展示地址 */
    Map<String, String> getLinks();

    /** 按展示顺序查询评论表情 */
    List<CommentEmojiVo> getEmojis();

    /** 按名称批量解析评论中实际使用的表情 */
    List<CommentEmojiVo> findEmojis(Set<String> names);
}
