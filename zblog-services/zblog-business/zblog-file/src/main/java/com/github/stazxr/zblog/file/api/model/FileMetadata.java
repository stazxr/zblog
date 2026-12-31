package com.github.stazxr.zblog.file.api.model;

/** 跨模块读取的文件信息 */
public class FileMetadata {
    private Long createUser;
    private String filename;
    private String fileType;
    private String fileAccessUrl;

    public Long getCreateUser() {
        return createUser;
    }

    public void setCreateUser(Long createUser) {
        this.createUser = createUser;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getFileAccessUrl() {
        return fileAccessUrl;
    }

    public void setFileAccessUrl(String fileAccessUrl) {
        this.fileAccessUrl = fileAccessUrl;
    }
}
