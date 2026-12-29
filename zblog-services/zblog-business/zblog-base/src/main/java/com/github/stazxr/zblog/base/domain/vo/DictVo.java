package com.github.stazxr.zblog.base.domain.vo;

import com.github.stazxr.zblog.base.domain.enums.DictType;
import com.github.stazxr.zblog.core.base.VersionedVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 字典VO
 *
 * @author SunTao
 * @since 2022-09-20
 */
@ApiModel("字典VO")
public class DictVo extends VersionedVo {
    private static final long serialVersionUID = 3006167677027752347L;

    /**
     * 字典id
     */
    @ApiModelProperty("字典id")
    private Long id;

    /**
     * 字典pid
     */
    @ApiModelProperty("字典pid")
    private Long pid;

    /**
     * 字典名称
     */
    @ApiModelProperty("字典名称")
    private String dictName;

    /**
     * 字典类型
     */
    @ApiModelProperty("字典类型")
    private Integer dictType;

    /**
     * 字典key
     */
    @ApiModelProperty("字典key")
    private String dictKey;

    /**
     * 字典Value
     */
    @ApiModelProperty("字典value")
    private String dictValue;

    /**
     * 字典排序
     */
    @ApiModelProperty("字典排序")
    private Integer dictSort;

    /**
     * 字典描述
     */
    @ApiModelProperty("字典描述")
    private String dictDesc;

    /**
     * 是否启用
     */
    @ApiModelProperty("是否启用")
    private Boolean enabled;

    /**
     * 子节点数目
     */
    @ApiModelProperty("子节点数")
    private int subCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPid() {
        return pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }

    public String getDictName() {
        return dictName;
    }

    public void setDictName(String dictName) {
        this.dictName = dictName;
    }

    public Integer getDictType() {
        return dictType;
    }

    public void setDictType(Integer dictType) {
        this.dictType = dictType;
    }

    public String getDictKey() {
        return dictKey;
    }

    public void setDictKey(String dictKey) {
        this.dictKey = dictKey;
    }

    public String getDictValue() {
        return dictValue;
    }

    public void setDictValue(String dictValue) {
        this.dictValue = dictValue;
    }

    public Integer getDictSort() {
        return dictSort;
    }

    public void setDictSort(Integer dictSort) {
        this.dictSort = dictSort;
    }

    public String getDictDesc() {
        return dictDesc;
    }

    public void setDictDesc(String dictDesc) {
        this.dictDesc = dictDesc;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public int getSubCount() {
        return subCount;
    }

    public void setSubCount(int subCount) {
        this.subCount = subCount;
    }

    public Boolean getHasChildren() {
        if (DictType.ITEM.getValue().equals(this.dictType)) {
            return false;
        }

        return subCount > 0;
    }
}
