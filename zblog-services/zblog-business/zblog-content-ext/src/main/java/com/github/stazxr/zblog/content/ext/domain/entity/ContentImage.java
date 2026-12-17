package com.github.stazxr.zblog.content.ext.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/** 内容图片 */
@Getter
@Setter
@TableName("content_image")
public class ContentImage implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 编号 */
    @TableId
    private Long id;

    /** 媒体类型 */
    private String mime;

    /** 图片内容 */
    private byte[] content;

    /** 上传用户 */
    private Long createUser;

    /** 上传时间 */
    private String createTime;
}
