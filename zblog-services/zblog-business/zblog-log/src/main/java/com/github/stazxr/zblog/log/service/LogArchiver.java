package com.github.stazxr.zblog.log.service;

import java.util.List;
import java.util.Map;

/** 将已按查询条件筛选的在线日志移入独立历史表。 */
public interface LogArchiver {
    /** @return 实际迁移条数 */
    int move(List<String> ids);

    /** 迁移一批到期记录，登录日志和接口日志分别执行。 */
    int moveExpired(boolean login, Map<String, Integer> policy);

    /** 按来源主键去重恢复，返回实际新增条数。 */
    int restore(String table, List<Map<String, String>> rows);
}
