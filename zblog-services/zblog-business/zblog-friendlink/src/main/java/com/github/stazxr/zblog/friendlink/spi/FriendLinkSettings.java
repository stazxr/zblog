package com.github.stazxr.zblog.friendlink.spi;

/** 网站配置提供的友链策略 */
public interface FriendLinkSettings {
    /** 是否开放友链申请 */
    boolean acceptsApplications();

    /** 连续失败多少次后隐藏友链，未配置时使用模块默认值 */
    Integer failureThreshold();
}
