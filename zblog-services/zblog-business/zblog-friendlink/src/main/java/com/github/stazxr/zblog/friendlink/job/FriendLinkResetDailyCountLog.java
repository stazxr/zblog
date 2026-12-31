package com.github.stazxr.zblog.friendlink.job;

import com.github.stazxr.zblog.friendlink.mapper.FriendLinkStatMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 友链日统计数清理任务
 *
 * @author SunTao
 * @since 2026-08-30
 */
@Component
public class FriendLinkResetDailyCountLog {
    private final FriendLinkStatMapper friendLinkStatMapper;

    public FriendLinkResetDailyCountLog(FriendLinkStatMapper friendLinkStatMapper) {
        this.friendLinkStatMapper = friendLinkStatMapper;
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void resetDayClick() {
        friendLinkStatMapper.resetDayClick();
    }
}
