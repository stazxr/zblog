package com.github.stazxr.zblog.ops.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/** 数据库逻辑备份任务表。 */
@TableName("ops_backup")
public class OpsBackup implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 备份任务id */
    @com.baomidou.mybatisplus.annotation.TableId(value = "ID", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private String id;

    /** 任务状态（RUNNING、SUCCESS、FAILED） */
    private String status;

    /** 备份文件名 */
    private String filename;

    /** 压缩后字节数 */
    private Long sizeBytes;

    /** 压缩文件SHA256校验值 */
    private String sha256;

    /** 任务结果 */
    private String detail;

    /** 操作用户，0为定时任务 */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private Long createUser;

    /** 开始时间 */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private java.time.LocalDateTime createTime;

    /** 结束时间 */
    private java.time.LocalDateTime endTime;

    /** @return 备份任务id */
    public String getId() {
        return id;
    }

    /** @param id 备份任务id */
    public void setId(String id) {
        this.id = id;
    }

    /** @return 任务状态（RUNNING、SUCCESS、FAILED） */
    public String getStatus() {
        return status;
    }

    /** @param status 任务状态（RUNNING、SUCCESS、FAILED） */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @return 备份文件名 */
    public String getFilename() {
        return filename;
    }

    /** @param filename 备份文件名 */
    public void setFilename(String filename) {
        this.filename = filename;
    }

    /** @return 压缩后字节数 */
    public Long getSizeBytes() {
        return sizeBytes;
    }

    /** @param sizeBytes 压缩后字节数 */
    public void setSizeBytes(Long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

    /** @return 压缩文件SHA256校验值 */
    public String getSha256() {
        return sha256;
    }

    /** @param sha256 压缩文件SHA256校验值 */
    public void setSha256(String sha256) {
        this.sha256 = sha256;
    }

    /** @return 任务结果 */
    public String getDetail() {
        return detail;
    }

    /** @param detail 任务结果 */
    public void setDetail(String detail) {
        this.detail = detail;
    }

    /** @return 操作用户，0为定时任务 */
    public Long getCreateUser() {
        return createUser;
    }

    /** @param createUser 操作用户，0为定时任务 */
    public void setCreateUser(Long createUser) {
        this.createUser = createUser;
    }

    /** @return 开始时间 */
    public java.time.LocalDateTime getCreateTime() {
        return createTime;
    }

    /** @param createTime 开始时间 */
    public void setCreateTime(java.time.LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /** @return 结束时间 */
    public java.time.LocalDateTime getEndTime() {
        return endTime;
    }

    /** @param endTime 结束时间 */
    public void setEndTime(java.time.LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
