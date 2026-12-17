package com.github.stazxr.zblog.content.ext.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/** 相册照片 */
@Getter
@Setter
@TableName("album_photo")
public class AlbumPhoto implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 编号 */
    @TableId
    private Long id;

    /** 相册编号 */
    private Long albumId;

    /** 图片编号 */
    private Long imageId;

    /** 图片名称 */
    private String name;

    /** 排序 */
    private Integer sort;

    /** 回收站状态 */
    private Boolean deleted;

    /** 上传用户 */
    private Long createUser;

    /** 上传时间 */
    private String createTime;
}
