package com.github.stazxr.zblog.file.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 文件查询参数
 *
 * @author SunTao
 * @since 2022-10-17
 */
@ApiModel("文件查询参数")
public class FileQueryDto extends PageParam {
    private static final long serialVersionUID = 1L;

    /**
     * 上传方式
     */
    @ApiModelProperty(value = "上传方式，1：本地存储、2：阿里云OSS、3：七牛云OSS", example = "1")
    private Integer uploadType;

    /**
     * 文件名
     */
    @ApiModelProperty(value = "文件名", notes = "模糊查询")
    private String filename;

    /**
     * 文件MD5
     */
    @ApiModelProperty(value = "文件MD5", notes = "精确查询")
    private String fileMd5;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型", notes = "精确查询")
    private Integer businessType;

    /**
     * 业务状态
     */
    @ApiModelProperty(value = "业务状态")
    private Boolean hasBusiness;

    /**
     * 上传开始时间
     */
    @ApiModelProperty(value = "上传开始时间", example = "2023-02-16 00:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createStartTime;


    /**
     * 上传结束时间
     */
    @ApiModelProperty(value = "上传结束时间", example = "2023-02-16 23:59:59")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createEndTime;

    public Integer getUploadType() {
        return uploadType;
    }

    public void setUploadType(Integer uploadType) {
        this.uploadType = uploadType;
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

    public Integer getBusinessType() {
        return businessType;
    }

    public void setBusinessType(Integer businessType) {
        this.businessType = businessType;
    }

    public Boolean getHasBusiness() {
        return hasBusiness;
    }

    public void setHasBusiness(Boolean hasBusiness) {
        this.hasBusiness = hasBusiness;
    }

    public LocalDateTime getCreateStartTime() {
        return createStartTime;
    }

    public void setCreateStartTime(LocalDateTime createStartTime) {
        this.createStartTime = createStartTime;
    }

    public LocalDateTime getCreateEndTime() {
        return createEndTime;
    }

    public void setCreateEndTime(LocalDateTime createEndTime) {
        this.createEndTime = createEndTime;
    }
}
