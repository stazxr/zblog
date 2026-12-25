package com.github.stazxr.zblog.log.service;

import com.github.stazxr.zblog.log.domain.entity.Log;
import java.util.Map;

/** 日志专用写入队列，不持有请求对象。 */
public interface AsyncLogService {
    /** 提交异步日志写入。 */
    void saveAsync(Log log);

    /** 追加队列指标。 */
    void appendMetrics(Map<String, Number> values);

    /** 同步写入日志。 */
    void saveNow(Log log);

    /** 获取当前写入状态。 */
    Map<String, Number> metrics();
}
