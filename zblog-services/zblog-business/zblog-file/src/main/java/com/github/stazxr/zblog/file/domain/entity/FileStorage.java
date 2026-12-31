package com.github.stazxr.zblog.file.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.foundation.file.model.FileInfo;

import java.io.Serializable;
import java.util.Date;

/**
 * 物理文件
 *
 * @author SunTao
 * @since 2026-01-02
 */
@TableName("file_storage")
public class FileStorage implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 文件id
     */
    @TableId
    private Long id;

    /**
     * 文件名（新生成的）
     */
    private String filename;

    /**
     * 文件MD5值
     */
    private String fileMd5;

    /**
     * 文件大小
     */
    private long fileSize;

    /**
     * 存储绝对路径
     */
    private String fileAbsolutePath;

    /**
     * 存储相对路径
     */
    private String fileRelativePath;

    /**
     * 访问地址
     */
    private String fileAccessUrl;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 上传类型
     */
    private Integer uploadType;

    /**
     * 上传用户，需要记录是谁首次把文件上传到文件服务器的
     */
    private Long uploadUser;

    /**
     * 上传时间
     */
    private Date uploadTime;

    public FileStorage() {
    }

    public FileStorage(FileInfo fileInfo) {
        setId(fileInfo.getFileId());
        setFilename(fileInfo.getFilename());
        setFileMd5(fileInfo.getFileMd5());
        setFileSize(fileInfo.getFileSize());
        setFileAbsolutePath(fileInfo.getStorageLocation());
        setFileRelativePath(fileInfo.getFileRelativePath());
        setFileAccessUrl(fileInfo.getFileAccessUrl());
        setFileType(fileInfo.getFileType());
        setUploadType(fileInfo.getUploadType());
        setUploadTime(new Date());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getFileMd5() {
        return fileMd5;
    }

    public void setFileMd5(String fileMd5) {
        this.fileMd5 = fileMd5;
    }

    public long getFileSize() {
        return fileSize;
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

    public Long getUploadUser() {
        return uploadUser;
    }

    public void setUploadUser(Long uploadUser) {
        this.uploadUser = uploadUser;
    }

    public Date getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }
}
