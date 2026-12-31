package com.github.stazxr.zblog.essay.domain.dto;

import com.github.stazxr.zblog.file.api.model.ContentImageDto;

import com.github.stazxr.zblog.core.base.BaseDto;
import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.*;

/** 随笔信息 */
@ApiModel("随笔信息")
public class EssayDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    @Null(groups = Create.class)
    @NotNull(groups = Update.class)
    @ApiModelProperty("编号")
    private Long id;

    @NotNull(groups = Update.class)
    @ApiModelProperty("修改时间戳")
    private Long updated;

    @NotNull(groups = {Create.class, Update.class})
    @Pattern(regexp = "公开|私密|草稿", groups = {Create.class, Update.class})
    @ApiModelProperty("可见性")
    private String visibility;

    @Size(max = 3000, groups = {Create.class, Update.class})
    @ApiModelProperty("正文")
    private String content;

    @Size(max = 20, groups = {Create.class, Update.class})
    @ApiModelProperty("心情")
    private String mood;

    @Size(max = 80, groups = {Create.class, Update.class})
    @ApiModelProperty("位置")
    private String location;

    @NotNull(groups = {Create.class, Update.class})
    @ApiModelProperty("置顶")
    private Boolean pinned;

    @NotNull(groups = {Create.class, Update.class})
    @ApiModelProperty("允许评论")
    private Boolean commentable;

    @Valid
    @NotNull(groups = {Create.class, Update.class})
    @Size(max = 9, groups = {Create.class, Update.class})
    @ApiModelProperty("配图")
    private List<ContentImageDto> images;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUpdated() {
        return updated;
    }

    public void setUpdated(Long updated) {
        this.updated = updated;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getMood() {
        return mood;
    }

    public void setMood(String mood) {
        this.mood = mood;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Boolean getPinned() {
        return pinned;
    }

    public void setPinned(Boolean pinned) {
        this.pinned = pinned;
    }

    public Boolean getCommentable() {
        return commentable;
    }

    public void setCommentable(Boolean commentable) {
        this.commentable = commentable;
    }

    public List<ContentImageDto> getImages() {
        return images;
    }

    public void setImages(List<ContentImageDto> images) {
        this.images = images;
    }
}
