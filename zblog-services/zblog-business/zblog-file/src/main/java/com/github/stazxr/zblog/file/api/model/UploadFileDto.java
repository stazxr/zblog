package com.github.stazxr.zblog.file.api.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 上传文件信息
 *
 * @author SunTao
 * @since 2026-01-04
 */
@ApiModel("上传文件DTO")
public class UploadFileDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 逻辑文件id
     */
    @ApiModelProperty("逻辑文件id")
    private Long fileId;

    /**
     * 文件名称
     */
    @ApiModelProperty("文件名称")
    private String filename;

    /**
     * 原文件名称
     */
    @ApiModelProperty("原文件名称")
    private String originalFilename;

    /**
     * 存储绝对路径
     */
    @ApiModelProperty("存储绝对路径")
    private String fileAbsolutePath;

    /**
     * 存储相对路径
     */
    @ApiModelProperty("存储相对路径")
    private String fileRelativePath;

    /**
     * 访问地址
     */
    @ApiModelProperty("访问地址")
    private String fileAccessUrl;

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public String getFileAbsolutePath() {
        return fileAbsolutePath;
    }

    public void setFileAbsolutePath(String fileAbsolutePath) {
        this.fileAbsolutePath = fileAbsolutePath;
    }

    public String getFileRelativePath() {
        return fileRelativePath;
    }

    public void setFileRelativePath(String fileRelativePath) {
        this.fileRelativePath = fileRelativePath;
    }

    public String getFileAccessUrl() {
        return fileAccessUrl;
    }

    public void setFileAccessUrl(String fileAccessUrl) {
        this.fileAccessUrl = fileAccessUrl;
    }
}
