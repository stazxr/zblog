package com.github.stazxr.zblog.ops.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 资源检查与回收状态表。 */
@TableName("resource_state")
public class ResourceState implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 逻辑文件ID */
    @com.baomidou.mybatisplus.annotation.TableId(value = "FILE_ID", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private Long fileId;

    /** 回收时间 */
    private java.time.LocalDateTime trashTime;

    /** 存储检查时间 */
    private java.time.LocalDateTime checked;

    /** 读取检查结果 */
    private String health;

    /** @return 逻辑文件ID */
    public Long getFileId() {
        return fileId;
    }

    /** @param fileId 逻辑文件ID */
    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    /** @return 回收时间 */
    public java.time.LocalDateTime getTrashTime() {
        return trashTime;
    }

    /** @param trashTime 回收时间 */
    public void setTrashTime(java.time.LocalDateTime trashTime) {
        this.trashTime = trashTime;
    }

    /** @return 存储检查时间 */
    public java.time.LocalDateTime getChecked() {
        return checked;
    }

    /** @param checked 存储检查时间 */
    public void setChecked(java.time.LocalDateTime checked) {
        this.checked = checked;
    }

    /** @return 读取检查结果 */
    public String getHealth() {
        return health;
    }

    /** @param health 读取检查结果 */
    public void setHealth(String health) {
        this.health = health;
    }
}
