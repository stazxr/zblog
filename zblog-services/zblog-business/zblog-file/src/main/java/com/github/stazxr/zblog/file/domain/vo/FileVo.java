package com.github.stazxr.zblog.file.domain.vo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.github.stazxr.zblog.util.io.FileUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件信息
 *
 * @author SunTao
 * @since 2022-07-27
 */
@ApiModel("文件VO")
public class FileVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 逻辑文件id
     */
    @ApiModelProperty("逻辑文件id")
    private Long fileId;

    /**
     * 物理文件id
     */
    @ApiModelProperty("物理文件id")
    private Long fileStorageId;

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
     * 创建用户
     */
    @ApiModelProperty("创建用户")
    private Long createUser;

    /**
     * 创建用户名
     */
    @ApiModelProperty("创建用户名")
    private String createUsername;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 文件MD5值
     */
    @ApiModelProperty("文件MD5值")
    private String fileMd5;

    /**
     * 文件大小
     */
    @ApiModelProperty("文件大小")
    private long fileSize;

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

    /**
     * 文件类型
     */
    @ApiModelProperty("文件类型")
    private String fileType;

    /**
     * 上传类型
     */
    @ApiModelProperty("上传类型")
    private Integer uploadType;

    /**
     * 业务ID
     */
    @ApiModelProperty("业务ID")
    private Long businessId;

    /**
     * 业务类型
     */
    @ApiModelProperty("业务类型")
    private Integer businessType;

    /**
     * 物理文件引用次数
     */
    @ApiModelProperty("物理文件引用次数")
    private Integer referenceCount;

    /**
     * 获取文件大小
     *
     * @return 文件大小的友好展示
     */
    public String getFileSize() {
        return FileUtils.convertFileSize(fileSize);
    }

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public Long getFileStorageId() {
        return fileStorageId;
    }

    public void setFileStorageId(Long fileStorageId) {
        this.fileStorageId = fileStorageId;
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

    public Long getCreateUser() {
        return createUser;
    }

    public void setCreateUser(Long createUser) {
        this.createUser = createUser;
    }

    public String getCreateUsername() {
        return createUsername;
    }

    public void setCreateUsername(String createUsername) {
        this.createUsername = createUsername;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getFileMd5() {
        return fileMd5;
    }

    public void setFileMd5(String fileMd5) {
        this.fileMd5 = fileMd5;
    }


    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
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

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public Integer getUploadType() {
        return uploadType;
    }

    public void setUploadType(Integer uploadType) {
        this.uploadType = uploadType;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    public Integer getBusinessType() {
        return businessType;
    }

    public void setBusinessType(Integer businessType) {
        this.businessType = businessType;
    }

    public Integer getReferenceCount() {
        return referenceCount;
    }

    public void setReferenceCount(Integer referenceCount) {
        this.referenceCount = referenceCount;
    }
}
