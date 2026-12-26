package com.github.stazxr.zblog.portal.domain.vo;

import java.io.Serializable;

/**
 * 阅读导航中的文章链接。
 */
public class ArticleLinkVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 文章编号。 */
    private String id;

    /** 文章标题。 */
    private String title;

    /** 获取文章编号。 */
    public String getId() {
        return id;
    }

    /** 设置文章编号。 */
    public void setId(String id) {
        this.id = id;
    }

    /** 获取文章标题。 */
    public String getTitle() {
        return title;
    }

    /** 设置文章标题。 */
    public void setTitle(String title) {
        this.title = title;
    }
}
