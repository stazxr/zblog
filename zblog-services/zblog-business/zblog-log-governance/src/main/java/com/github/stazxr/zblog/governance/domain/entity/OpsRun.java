package com.github.stazxr.zblog.governance.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 任务执行与资源操作记录表。 */
@TableName("ops_run")
public class OpsRun implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 执行记录ID */
    @com.baomidou.mybatisplus.annotation.TableId(value = "ID", type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    private Long id;

    /** 任务或资源操作 */
    private String kind;

    /** 任务或文件ID */
    private Long target;

    /** 执行结果 */
    private String result;

    /** 执行摘要 */
    private String detail;

    /** 操作用户，0为系统 */
    private Long operatorId;

    /** 执行时间 */
    private java.time.LocalDateTime created;

    /** @return 执行记录ID */
    public Long getId() {
        return id;
    }

    /** @param id 执行记录ID */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return 任务或资源操作 */
    public String getKind() {
        return kind;
    }

    /** @param kind 任务或资源操作 */
    public void setKind(String kind) {
        this.kind = kind;
    }

    /** @return 任务或文件ID */
    public Long getTarget() {
        return target;
    }

    /** @param target 任务或文件ID */
    public void setTarget(Long target) {
        this.target = target;
    }

    /** @return 执行结果 */
    public String getResult() {
        return result;
    }

    /** @param result 执行结果 */
    public void setResult(String result) {
        this.result = result;
    }

    /** @return 执行摘要 */
    public String getDetail() {
        return detail;
    }

    /** @param detail 执行摘要 */
    public void setDetail(String detail) {
        this.detail = detail;
    }

    /** @return 操作用户，0为系统 */
    public Long getOperatorId() {
        return operatorId;
    }

    /** @param operatorId 操作用户，0为系统 */
    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    /** @return 执行时间 */
    public java.time.LocalDateTime getCreated() {
        return created;
    }

    /** @param created 执行时间 */
    public void setCreated(java.time.LocalDateTime created) {
        this.created = created;
    }
}
