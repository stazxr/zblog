package com.github.stazxr.zblog.site.api.model;

import java.time.LocalDate;

/** 站点对外配置，不包含持久化和乐观锁信息 */
public class SiteConfig {
    private Long id;
    private String websiteName;
    private String websiteTitle;
    private String websiteIntro;
    private String websiteLogo;
    private String websiteFavicon;
    private String websiteCover;
    private LocalDate websiteCreateTime;
    private String websiteAuthorId;
    private String websiteAuthorName;
    private String websiteAuthorAvatar;
    private String websiteNotice;
    private String websiteKeywords;
    private String websiteDescription;
    private String footerSignature;
    private Boolean footerNavbarSwitch;
    private String footerBackground;
    private String fontUrl;
    private Boolean friendLinkApplySwitch;
    private Integer friendLinkCheckFailedCount;
    private Boolean commentGuestSwitch;
    private Integer barrageMessageLoadSize;
    private String defaultArticleCover;
    private Boolean httpsSwitch;
    private String websiteIcpNo;
    private String websitePoliceNo;
    private String statisticsCode;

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

    public String getWebsiteNotice() {
        return websiteNotice;
    }

    public void setWebsiteNotice(String websiteNotice) {
        this.websiteNotice = websiteNotice;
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
}
