package com.github.stazxr.zblog.base.service;

import java.util.Map;

/** 由应用层连接内容模块，避免基础模块循环依赖。 */
public interface HomeContentProvider {
    Map<String, Object> myArticles();

    int pendingArticles();

    long comments(Integer status);

    Map<String, Object> visits();
}
