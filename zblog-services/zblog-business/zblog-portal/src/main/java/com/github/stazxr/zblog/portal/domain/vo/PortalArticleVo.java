package com.github.stazxr.zblog.portal.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章信息
 *
 * @author SunTao
 * @since 2026-11-21
 */
@Getter
@Setter
@ApiModel(value = "PortalArticleVo", description = "文章信息")
public class PortalArticleVo implements Serializable {
    private static final long serialVersionUID = -2046641597319606611L;

    /**
     * 文章id
     */
    @ApiModelProperty(value = "文章id")
    private Long id;

    /**
     * 版本id
     */
    @ApiModelProperty(value = "版本id")
    private Long versionId;

    /**
     * 文章标题
     */
    @ApiModelProperty(value = "文章标题")
    private String title;

    /**
     * 路径标识
     */
    @ApiModelProperty(value = "路径标识")
    private String slug;

    /**
     * 文章概要
     */
    @ApiModelProperty(value = "文章概要")
    private String summary;

    /**
     * 分类ID
     */
    @ApiModelProperty(value = "分类ID")
    private Long categoryId;

    /**
     * 分类名称
     */
    @ApiModelProperty(value = "分类名称")
    private String categoryName;

    /**
     * 标签名称列表
     */
    @ApiModelProperty(value = "标签名称列表")
    private List<String> tagNames;

    /**
     * 作者ID
     */
    @ApiModelProperty(value = "作者ID")
    private Long authorId;

    /**
     * 作者名称
     */
    @ApiModelProperty(value = "作者名称")
    private String authorName;

    /**
     * 文章类型
     */
    @ApiModelProperty(value = "文章类型")
    private Integer articleType;

    /**
     * 文章权限
     */
    @ApiModelProperty(value = "文章权限")
    private Integer articlePerm;

    /**
     * 是否允许评论
     */
    @ApiModelProperty(value = "是否允许评论")
    private Boolean commentFlag;

    /**
     * 封面类型
     */
    @ApiModelProperty(value = "封面类型")
    private Integer coverImageType;

    /**
     * 封面图片列表
     */
    @ApiModelProperty(value = "封面图片")
    private List<String> coverImageList;

    /**
     * 总字数
     */
    @ApiModelProperty(value = "总字数")
    private Integer wordsCount;

    /**
     * 总浏览数
     */
    @ApiModelProperty(value = "总浏览数")
    private Long viewCount;

    /**
     * 总点赞数
     */
    @ApiModelProperty(value = "总点赞数")
    private Long likeCount;

    /**
     * 总评论数
     */
    @ApiModelProperty(value = "总评论数")
    private Long commentCount;

    /**
     * 总收藏数
     */
    @ApiModelProperty(value = "总收藏数")
    private Long favoriteCount;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    /**
     * 迭代版本
     */
    @ApiModelProperty(value = "迭代版本")
    private Integer version;

    /**
     * 文章发布时间
     */
    @ApiModelProperty(value = "文章发布时间")
    private LocalDateTime publishTime;

}
