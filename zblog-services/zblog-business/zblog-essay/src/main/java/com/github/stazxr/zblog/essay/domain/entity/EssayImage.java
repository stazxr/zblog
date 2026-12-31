package com.github.stazxr.zblog.essay.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 随笔配图 */
@TableName("essay_image")
public class EssayImage implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 编号 */
    @TableId
    private Long id;

    /** 随笔编号 */
    private Long essayId;

    /** 图片编号 */
    private Long imageId;

    /** 图片名称 */
    private String name;

    /** 排序 */
    private Integer sort;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEssayId() {
        return essayId;
    }

    public void setEssayId(Long essayId) {
        this.essayId = essayId;
    }

    public Long getImageId() {
        return imageId;
    }

    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }
}
