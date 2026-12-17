package com.github.stazxr.zblog.content.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 文章专栏
 *
 * @author SunTao
 * @since 2026-12-16
 */
@Getter
@Setter
@TableName("article_column_relation")
public class ArticleColumn implements Serializable {
    private static final long serialVersionUID = -6293842765807982790L;

    /**
     * 专栏文章关联id
     */
    @TableId
    private Long id;

    /**
     * 专栏id
     */
    private Long columnId;

    /**
     * 文章id
     */
    private Long articleId;

    /**
     * 文章标题
     */
    private String articleTitle;

    /**
     * 排序
     */
    private Integer sort;
}
