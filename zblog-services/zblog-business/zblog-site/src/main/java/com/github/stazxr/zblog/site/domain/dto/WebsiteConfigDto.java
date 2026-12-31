package com.github.stazxr.zblog.site.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 网站配置DTO
 *
 * @author SunTao
 * @since 2026-08-20
 */
@ApiModel("网站配置DTO")
public class WebsiteConfigDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("网站配置id")
    private Long id;

    /**
     * 网站名称
     */
    @ApiModelProperty("网站名称")
    @NotBlank(message = "{WEBSITE_CONFIG_NAME_REQUIRED}")
    private String websiteName;

    /**
     * 网站标题
     */
    @ApiModelProperty("网站标题")
    @NotBlank(message = "{WEBSITE_CONFIG_TITLE_REQUIRED}")
    private String websiteTitle;

    /**
     * 网站简介
     */
    @ApiModelProperty("网站简介")
    private String websiteIntro;

    /**
     * 网站LOGO
     */
    @ApiModelProperty("网站LOGO")
    private String websiteLogo;

    /**
     * 网站ICON
     */
    @ApiModelProperty("网站ICON")
    private String websiteFavicon;

    /**
     * 网站封面
     */
    @ApiModelProperty("网站封面")
    private String websiteCover;

    /**
     * 网站创建日期
     */
    @ApiModelProperty("网站创建日期")
    private LocalDate websiteCreateTime;

    /**
     * 站长id
     */
    @ApiModelProperty("站长id")
    private String websiteAuthorId;

    /**
     * 站长名称
     */
    @ApiModelProperty("站长名称")
    private String websiteAuthorName;

    /**
     * 站长头像
     */
    @ApiModelProperty("站长头像")
    private String websiteAuthorAvatar;

    /**
     * 网站关键词
     */
    @ApiModelProperty("网站关键词")
    private String websiteKeywords;

    /**
     * 网站描述
     */
    @ApiModelProperty("网站描述")
    private String websiteDescription;

    /**
     * 网站公告
     */
    @ApiModelProperty("网站公告")
    private String websiteNotice;

    /**
     * 页脚签名
     */
    @ApiModelProperty("页脚签名")
    private String footerSignature;

    /**
     * 页脚导航显示开关
     */
    @ApiModelProperty("页脚导航显示开关")
    private Boolean footerNavbarSwitch;

    /**
     * 页脚背景图
     */
    @ApiModelProperty("页脚背景图")
    private String footerBackground;

    /**
     * 网站字体地址
     */
    @ApiModelProperty("网站字体地址")
    private String fontUrl;

    /**
     * 友链申请开关
     */
    @ApiModelProperty("友链申请开关")
    private Boolean friendLinkApplySwitch;

    /**
     * 友链健康检测失败几次则下线友链
     */
    @ApiModelProperty("友链健康检测失败阙值")
    private Integer friendLinkCheckFailedCount;

    /**
     * 访客评论开关
     */
    @ApiModelProperty("访客评论开关")
    private Boolean commentGuestSwitch;

    /**
     * 弹幕加载量
     */
    @ApiModelProperty("弹幕加载量")
    @Min(value = 1, message = "{TECH_PARAM_INVALID1}")
    @Max(value = 9999, message = "{TECH_PARAM_INVALID1}")
    private Integer barrageMessageLoadSize;

    /**
     * 默认文章封面
     */
    @ApiModelProperty("默认文章封面")
    private String defaultArticleCover;

    /**
     * HTTPS 升级开关
     */
    @ApiModelProperty("HTTPS 升级开关")
    private Boolean httpsSwitch;

    /**
     * ICP备案号
     */
    @ApiModelProperty("ICP备案号")
    private String websiteIcpNo;

    /**
     * 公安备案号
     */
    @ApiModelProperty("公安备案号")
    private String websitePoliceNo;

    /**
     * 网站统计代码
     */
    @ApiModelProperty("网站统计代码")
    private String statisticsCode;

    /**
     * 版本号
     */
    @NotNull(message = "{LOCK_VERSION_REQUIRED}")
    @Min(value = 1, message = "{LOCK_VERSION_INVALID}")
    @ApiModelProperty("版本号")
    private Integer version;

    /**
     * 评论表情包
     */
    @ApiModelProperty("评论表情包")
    private List<CommentEmojiDto> commentEmojis;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWebsiteName() {
        return websiteName;
    }

    public void setWebsiteName(String websiteName) {
        this.websiteName = websiteName;
    }

    public String getWebsiteTitle() {
        return websiteTitle;
    }

    public void setWebsiteTitle(String websiteTitle) {
        this.websiteTitle = websiteTitle;
    }

    public String getWebsiteIntro() {
        return websiteIntro;
    }

    public void setWebsiteIntro(String websiteIntro) {
        this.websiteIntro = websiteIntro;
    }

    public String getWebsiteLogo() {
        return websiteLogo;
    }

    public void setWebsiteLogo(String websiteLogo) {
        this.websiteLogo = websiteLogo;
    }

    public String getWebsiteFavicon() {
        return websiteFavicon;
    }

    public void setWebsiteFavicon(String websiteFavicon) {
        this.websiteFavicon = websiteFavicon;
    }

    public String getWebsiteCover() {
        return websiteCover;
    }

    public void setWebsiteCover(String websiteCover) {
        this.websiteCover = websiteCover;
    }

    public LocalDate getWebsiteCreateTime() {
        return websiteCreateTime;
    }

    public void setWebsiteCreateTime(LocalDate websiteCreateTime) {
        this.websiteCreateTime = websiteCreateTime;
    }

    public String getWebsiteAuthorId() {
        return websiteAuthorId;
    }

    public void setWebsiteAuthorId(String websiteAuthorId) {
        this.websiteAuthorId = websiteAuthorId;
    }

    public String getWebsiteAuthorName() {
        return websiteAuthorName;
    }

    public void setWebsiteAuthorName(String websiteAuthorName) {
        this.websiteAuthorName = websiteAuthorName;
    }

    public String getWebsiteAuthorAvatar() {
        return websiteAuthorAvatar;
    }

    public void setWebsiteAuthorAvatar(String websiteAuthorAvatar) {
        this.websiteAuthorAvatar = websiteAuthorAvatar;
    }

    public String getWebsiteKeywords() {
        return websiteKeywords;
    }

    public void setWebsiteKeywords(String websiteKeywords) {
        this.websiteKeywords = websiteKeywords;
    }

    public String getWebsiteDescription() {
        return websiteDescription;
    }

    public void setWebsiteDescription(String websiteDescription) {
        this.websiteDescription = websiteDescription;
    }

    public String getWebsiteNotice() {
        return websiteNotice;
    }

    public void setWebsiteNotice(String websiteNotice) {
        this.websiteNotice = websiteNotice;
    }

    public String getFooterSignature() {
        return footerSignature;
    }

    public void setFooterSignature(String footerSignature) {
        this.footerSignature = footerSignature;
    }

    public Boolean getFooterNavbarSwitch() {
        return footerNavbarSwitch;
    }

    public void setFooterNavbarSwitch(Boolean footerNavbarSwitch) {
        this.footerNavbarSwitch = footerNavbarSwitch;
    }

    public String getFooterBackground() {
        return footerBackground;
    }

    public void setFooterBackground(String footerBackground) {
        this.footerBackground = footerBackground;
    }

    public String getFontUrl() {
        return fontUrl;
    }

    public void setFontUrl(String fontUrl) {
        this.fontUrl = fontUrl;
    }

    public Boolean getFriendLinkApplySwitch() {
        return friendLinkApplySwitch;
    }

    public void setFriendLinkApplySwitch(Boolean friendLinkApplySwitch) {
        this.friendLinkApplySwitch = friendLinkApplySwitch;
    }

    public Integer getFriendLinkCheckFailedCount() {
        return friendLinkCheckFailedCount;
    }

    public void setFriendLinkCheckFailedCount(Integer friendLinkCheckFailedCount) {
        this.friendLinkCheckFailedCount = friendLinkCheckFailedCount;
    }

    public Boolean getCommentGuestSwitch() {
        return commentGuestSwitch;
    }

    public void setCommentGuestSwitch(Boolean commentGuestSwitch) {
        this.commentGuestSwitch = commentGuestSwitch;
    }

    public Integer getBarrageMessageLoadSize() {
        return barrageMessageLoadSize;
    }

    public void setBarrageMessageLoadSize(Integer barrageMessageLoadSize) {
        this.barrageMessageLoadSize = barrageMessageLoadSize;
    }

    public String getDefaultArticleCover() {
        return defaultArticleCover;
    }

    public void setDefaultArticleCover(String defaultArticleCover) {
        this.defaultArticleCover = defaultArticleCover;
    }

    public Boolean getHttpsSwitch() {
        return httpsSwitch;
    }

    public void setHttpsSwitch(Boolean httpsSwitch) {
        this.httpsSwitch = httpsSwitch;
    }

    public String getWebsiteIcpNo() {
        return websiteIcpNo;
    }

    public void setWebsiteIcpNo(String websiteIcpNo) {
        this.websiteIcpNo = websiteIcpNo;
    }

    public String getWebsitePoliceNo() {
        return websitePoliceNo;
    }

    public void setWebsitePoliceNo(String websitePoliceNo) {
        this.websitePoliceNo = websitePoliceNo;
    }

    public String getStatisticsCode() {
        return statisticsCode;
    }

    public void setStatisticsCode(String statisticsCode) {
        this.statisticsCode = statisticsCode;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public List<CommentEmojiDto> getCommentEmojis() {
        return commentEmojis;
    }

    public void setCommentEmojis(List<CommentEmojiDto> commentEmojis) {
        this.commentEmojis = commentEmojis;
    }
}
