package com.github.stazxr.zblog.file.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * 逻辑文件业务关联
 *
 * @author SunTao
 * @since 2022-07-27
 */
@TableName("file_relation")
public class FileRelation implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 逻辑文件ID
     */
    private Long fileId;

    /**
     * 业务ID
     */
    private Long businessId;

    /**
     * 业务类型
     */
    private Integer businessType;

    /** 当前引用使用 0，历史引用使用版本主键 */
    private Long businessVersionId = 0L;

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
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

    public Long getBusinessVersionId() {
        return businessVersionId;
    }

    public void setBusinessVersionId(Long businessVersionId) {
        this.businessVersionId = businessVersionId;
    }
}
