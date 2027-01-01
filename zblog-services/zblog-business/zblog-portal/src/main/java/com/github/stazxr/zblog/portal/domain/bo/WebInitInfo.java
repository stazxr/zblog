package com.github.stazxr.zblog.portal.domain.bo;

import com.github.stazxr.zblog.appearance.api.model.PortalPage;
import com.github.stazxr.zblog.site.api.model.SiteConfig;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 网站初始化信息
 *
 * @author SunTao
 * @since 2026-08-22
 */
@ApiModel("网站初始化信息")
public class WebInitInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 网站配置
     */
    @ApiModelProperty("网站配置")
    private SiteConfig config;

    /**
     * 网站封面
     */
    @ApiModelProperty("网站封面")
    private Map<String, List<PortalPage>> pages;

    /**
     * 网站链接
     */
    @ApiModelProperty("网站链接")
    private Map<String, String> links;

    /**
     * 最新发布的版本名称
     */
    @ApiModelProperty("最新发布的版本名称")
    private String currentVersion;

    public SiteConfig getConfig() {
        return config;
    }

    public void setConfig(SiteConfig config) {
        this.config = config;
    }

    public Map<String, List<PortalPage>> getPages() {
        return pages;
    }

    public void setPages(Map<String, List<PortalPage>> pages) {
        this.pages = pages;
    }

    public Map<String, String> getLinks() {
        return links;
    }

    public void setLinks(Map<String, String> links) {
        this.links = links;
    }

    public String getCurrentVersion() {
        return currentVersion;
    }

    public void setCurrentVersion(String currentVersion) {
        this.currentVersion = currentVersion;
    }
}
