package com.github.stazxr.zblog.friendlink.adapter;

import com.github.stazxr.zblog.friendlink.spi.FriendLinkSettings;
import com.github.stazxr.zblog.site.api.SiteApi;
import com.github.stazxr.zblog.site.api.model.SiteConfig;
import org.springframework.stereotype.Component;

/** 从站点配置读取友链策略 */
@Component
public class WebsiteFriendLinkSettings implements FriendLinkSettings {
    private final SiteApi siteApi;

    public WebsiteFriendLinkSettings(SiteApi siteApi) {
        this.siteApi = siteApi;
    }

    @Override
    public boolean acceptsApplications() {
        SiteConfig config = siteApi.getConfig();
        return config != null && Boolean.TRUE.equals(config.getFriendLinkApplySwitch());
    }

    @Override
    public Integer failureThreshold() {
        SiteConfig config = siteApi.getConfig();
        return config == null ? null : config.getFriendLinkCheckFailedCount();
    }
}
