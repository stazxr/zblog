package com.github.stazxr.zblog.friendlink.job;

import com.github.stazxr.zblog.friendlink.mapper.FriendLinkStatMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 友链周统计数清理任务
 *
 * @author SunTao
 * @since 2026-08-30
 */
@Component
public class FriendLinkResetWeekCountLog {
    private final FriendLinkStatMapper friendLinkStatMapper;

    public FriendLinkResetWeekCountLog(FriendLinkStatMapper friendLinkStatMapper) {
        this.friendLinkStatMapper = friendLinkStatMapper;
    }

    @Scheduled(cron = "0 0 0 ? * MON")
    public void resetWeekClick() {
        friendLinkStatMapper.resetWeekClick();
    }
}
