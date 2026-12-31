package com.github.stazxr.zblog.governance.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 归档文件校验与私有对象备份状态。 */
@TableName("log_archive_manifest")
public class LogArchiveManifest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** FILE_NAME */
    @com.baomidou.mybatisplus.annotation.TableId(value = "FILE_NAME", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private String fileName;

    /** DIGEST_HEX */
    private String digestHex;

    /** NODE_ID */
    private String nodeId;

    /** REMOTE_STATE */
    private String remoteState;

    /** CREATED_AT */
    private java.time.LocalDateTime createdAt;

    /** @return FILE_NAME */
    public String getFileName() {
        return fileName;
    }

    /** @param fileName FILE_NAME */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /** @return DIGEST_HEX */
    public String getDigestHex() {
        return digestHex;
    }

    /** @param digestHex DIGEST_HEX */
    public void setDigestHex(String digestHex) {
        this.digestHex = digestHex;
    }

    /** @return NODE_ID */
    public String getNodeId() {
        return nodeId;
    }

    /** @param nodeId NODE_ID */
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    /** @return REMOTE_STATE */
    public String getRemoteState() {
        return remoteState;
    }

    /** @param remoteState REMOTE_STATE */
    public void setRemoteState(String remoteState) {
        this.remoteState = remoteState;
    }

    /** @return CREATED_AT */
    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @param createdAt CREATED_AT */
    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
