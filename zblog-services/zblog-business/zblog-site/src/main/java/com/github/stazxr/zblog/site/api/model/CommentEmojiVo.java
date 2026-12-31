package com.github.stazxr.zblog.site.api.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 评论表情信息
 *
 * @author suntao
 * @since 2026-09-01
 */
@ApiModel("评论表情VO")
public class CommentEmojiVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 表情id
     */
    @ApiModelProperty("表情id")
    private Long id;

    /**
     * 表情名称
     */
    @ApiModelProperty("表情名称")
    private String name;

    /**
     * 表情编码
     */
    @ApiModelProperty("表情编码")
    private String code;

    /**
     * 表情图片路径
     */
    @ApiModelProperty("表情图片路径")
    private String url;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
