package com.github.stazxr.zblog.content.ext.domain.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.NumberSerializer;
import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** 随笔信息 */
@Getter
@Setter
@ApiModel("随笔信息")
public class EssayVo extends BaseVo {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("编号")
    private Long id;

    @ApiModelProperty("正文")
    private String content;

    @ApiModelProperty("心情")
    private String mood;

    @ApiModelProperty("位置")
    private String location;

    @ApiModelProperty("置顶")
    private Boolean pinned;

    @ApiModelProperty("允许评论")
    private Boolean commentable;

    @ApiModelProperty("点赞数")
    private Integer likeCount;

    @ApiModelProperty("评论数")
    private Integer commentCount;

    @ApiModelProperty("可见性")
    private String visibility;

    @ApiModelProperty("创建时间戳")
    @JsonSerialize(using = NumberSerializer.class)
    private Long created;

    @ApiModelProperty("修改时间戳")
    @JsonSerialize(using = NumberSerializer.class)
    private Long updated;

    @ApiModelProperty("配图")
    private List<EssayImageVo> images;
}
