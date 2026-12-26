package com.github.stazxr.zblog.portal.domain.vo;

import java.io.Serializable;

/**
 * 分类、标签或归档月份的可见文章数。
 */
public class ArticleGroupVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 分组标识。 */
    private String id;

    /** 分组名称。 */
    private String name;

    /** 文章数。 */
    private Long articleCount;

    /** 获取分组标识。 */
    public String getId() {
        return id;
    }

    /** 设置分组标识。 */
    public void setId(String id) {
        this.id = id;
    }

    /** 获取分组名称。 */
    public String getName() {
        return name;
    }

    /** 设置分组名称。 */
    public void setName(String name) {
        this.name = name;
    }

    /** 获取文章数。 */
    public Long getArticleCount() {
        return articleCount;
    }

    /** 设置文章数。 */
    public void setArticleCount(Long articleCount) {
        this.articleCount = articleCount;
    }
}
