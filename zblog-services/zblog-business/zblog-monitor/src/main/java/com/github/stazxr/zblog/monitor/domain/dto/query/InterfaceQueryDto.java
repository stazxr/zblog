package com.github.stazxr.zblog.monitor.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 接口查询参数
 *
 * @author SunTao
 * @since 2022-09-16
 */
@ApiModel("接口查询参数")
public class InterfaceQueryDto extends PageParam {
    private static final long serialVersionUID = -6587683908302795254L;

    /**
     * 接口名称
     */
    @ApiModelProperty(value = "接口名称", notes = "模糊查询")
    private String interfaceName;

    /**
     * 接口编码
     */
    @ApiModelProperty(value = "接口编码", notes = "模糊查询")
    private String interfaceCode;

    /**
     * 请求地址
     */
    @ApiModelProperty(value = "请求地址", notes = "模糊查询")
    private String interfaceUri;

    /**
     * 请求方式
     */
    @ApiModelProperty(value = "请求方式")
    private String interfaceMethod;

    /**
     * 接口级别
     */
    @ApiModelProperty(value = "接口级别")
    private Integer interfaceLevel;

    /**
     * 接口状态
     */
    @ApiModelProperty(value = "接口状态")
    private Integer interfaceStatus;

    /**
     * 是否过滤局域网数据
     */
    @ApiModelProperty(value = "是否过滤局域网数据", notes = "默认不过滤")
    private Boolean filterLocalData;

    public String getInterfaceName() {
        return interfaceName;
    }

    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    public String getInterfaceCode() {
        return interfaceCode;
    }

    public void setInterfaceCode(String interfaceCode) {
        this.interfaceCode = interfaceCode;
    }

    public String getInterfaceUri() {
        return interfaceUri;
    }

    public void setInterfaceUri(String interfaceUri) {
        this.interfaceUri = interfaceUri;
    }

    public String getInterfaceMethod() {
        return interfaceMethod;
    }

    public void setInterfaceMethod(String interfaceMethod) {
        this.interfaceMethod = interfaceMethod;
    }

    public Integer getInterfaceLevel() {
        return interfaceLevel;
    }

    public void setInterfaceLevel(Integer interfaceLevel) {
        this.interfaceLevel = interfaceLevel;
    }

    public Integer getInterfaceStatus() {
        return interfaceStatus;
    }

    public void setInterfaceStatus(Integer interfaceStatus) {
        this.interfaceStatus = interfaceStatus;
    }

    public Boolean getFilterLocalData() {
        return filterLocalData;
    }

    public void setFilterLocalData(Boolean filterLocalData) {
        this.filterLocalData = filterLocalData;
    }
}
