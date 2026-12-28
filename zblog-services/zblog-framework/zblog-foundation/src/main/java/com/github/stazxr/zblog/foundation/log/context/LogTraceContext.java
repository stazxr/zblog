package com.github.stazxr.zblog.foundation.log.context;

import com.alibaba.ttl.TransmittableThreadLocal;

/**
 * 日志链路上下文, 保存 TraceId 和请求开始时间.
 *
 * @author SunTao
 * @since 2024-05-19
 */
public class LogTraceContext {
    // 只通过任务装饰器传递，避免线程池新建线程时继承请求数据。
    private static final ThreadLocal<String> TRACE_ID = new TransmittableThreadLocal<String>() {
        @Override
        protected String childValue(String parent) {
            return null;
        }
    };
    private static final ThreadLocal<Long> START_TIME = new TransmittableThreadLocal<Long>() {
        @Override
        protected Long childValue(Long parent) {
            return null;
        }
    };

    public static void setTraceId(String id) {
        TRACE_ID.set(id);
    }

    public static String getTraceId() {
        return TRACE_ID.get();
    }

    public static void setStartTime(long time) {
        START_TIME.set(time);
    }

    public static long getStartTime() {
        Long t = START_TIME.get();
        return t == null ? 0 : t;
    }

    public static void clear() {
        TRACE_ID.remove();
        START_TIME.remove();
    }
}
