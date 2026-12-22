package com.github.stazxr.zblog.base.service;

import java.util.Map;

/**
 * 首页面板管理服务层
 *
 * @author SunTao
 * @since 2022-07-19
 */
public interface HomeService {
    /** 我的文章 */
    Map<String, Object> myArticles();

    /** 待审核文章 */
    Map<String, Object> articleReview();

    /** 评论总数 */
    Map<String, Object> comments();

    /** 待审核评论 */
    Map<String, Object> pendingComments();

    /** 访问趋势 */
    Map<String, Object> visits();

    /** 用户总数 */
    Map<String, Object> users();

}
