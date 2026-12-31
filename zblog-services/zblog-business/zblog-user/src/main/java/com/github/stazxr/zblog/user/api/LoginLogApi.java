package com.github.stazxr.zblog.user.api;

import com.github.stazxr.zblog.log.domain.entity.LogHistory;
import com.github.stazxr.zblog.user.domain.vo.LoginFailureVo;
import java.util.List;
import java.util.Map;

/** 登录日志告警和归档接口 */
public interface LoginLogApi {
    /** 按地址汇总失败登录次数 */
    List<LoginFailureVo> loginFailures(int minutes);

    /** 统计到期记录 */
    long countExpired(Map<String, Integer> policy);

    /** 读取一批到期快照 */
    List<Map<String, String>> selectExpired(Map<String, Integer> policy);

    /** 仅删除已迁移的原始记录 */
    int deleteArchived(List<LogHistory> keys);
}
