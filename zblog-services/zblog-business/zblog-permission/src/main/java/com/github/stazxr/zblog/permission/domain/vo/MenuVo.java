package com.github.stazxr.zblog.permission.domain.vo;

import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

/**
 * 左侧菜单渲染
 *
 * @author SunTao
 * @since 2022-06-17
 */
@ApiModel("菜单VO")
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class MenuVo implements Serializable {
    private static final long serialVersionUID = 1937699132190889664L;

    /**
     * 路由名称
     */
    @ApiModelProperty("路由名称")
    private String name;

    /**
     * 路由路径
     */
    @ApiModelProperty("路由路径")
    private String path;

    /**
     * 菜单是否显示
     */
    @ApiModelProperty("菜单是否显示")
    private Boolean show;

    /**
     * 当目录下只有一个子菜单时，是否强制显示目录
     */
    @ApiModelProperty("当目录下只有一个子菜单时，是否强制显示目录")
    private Boolean alwaysShow;

    /**
     * 是否支持重定向（跳转），"noredirect" 代表不进行重定向
     *
     * 前端面包屑和路由检索功能使用
     */
    @ApiModelProperty("是否支持重定向（前端面包屑和路由检索功能使用）")
    private String redirect;

    /**
     * 菜单元数据（菜单标题，菜单图标，是否展示等）
     */
    @ApiModelProperty("菜单元数据")
    private MenuMetaVo meta;

    /**
     * 子菜单
     */
    @ApiModelProperty("子菜单")
    private List<MenuVo> children;

    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Boolean getShow() {
        return show;
    }

    public void setShow(Boolean show) {
        this.show = show;
    }

    public Boolean getAlwaysShow() {
        return alwaysShow;
    }

    public void setAlwaysShow(Boolean alwaysShow) {
        this.alwaysShow = alwaysShow;
    }

    public String getRedirect() {
        return redirect;
    }

    public void setRedirect(String redirect) {
        this.redirect = redirect;
    }

    public MenuMetaVo getMeta() {
        return meta;
    }

    public void setMeta(MenuMetaVo meta) {
        this.meta = meta;
    }

    public List<MenuVo> getChildren() {
        return children;
    }

    public void setChildren(List<MenuVo> children) {
        this.children = children;
    }
}
