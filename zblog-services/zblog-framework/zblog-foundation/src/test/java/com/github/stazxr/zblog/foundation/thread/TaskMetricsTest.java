package com.github.stazxr.zblog.foundation.thread;

import com.github.stazxr.zblog.foundation.log.context.LogTraceContext;
import com.github.stazxr.zblog.foundation.thread.autoconfigure.ThreadPoolAutoConfiguration;
import com.github.stazxr.zblog.foundation.thread.autoconfigure.properties.ThreadPoolProperties;
import com.github.stazxr.zblog.foundation.thread.decorator.ContextTaskDecorator;
import com.github.stazxr.zblog.foundation.thread.monitor.TaskMetrics;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** 验证任务统计口径、异常传播及关闭监控时的上下文隔离。 */
class TaskMetricsTest {
    private final TaskMetrics metrics = new TaskMetrics();

    @Test
    void aggregatesTimingsWithoutIncludingRejections() {
        assertEquals(0, metrics.getAverageWaitMicros());
        assertEquals(0, metrics.getMaxRunMicros());
        metrics.recordCompletion(2000, 9000, false);
        metrics.recordCompletion(6000, 3000, true);
        metrics.recordRejection();
        assertEquals(2, metrics.getCompletedCount());
        assertEquals(1, metrics.getFailedCount());
        assertEquals(1, metrics.getRejectedCount());
        assertEquals(4, metrics.getAverageWaitMicros());
        assertEquals(6, metrics.getMaxWaitMicros());
        assertEquals(6, metrics.getAverageRunMicros());
        assertEquals(9, metrics.getMaxRunMicros());
    }

    @Test
    void preservesOriginalFailureAndExcludesCancellation() {
        ContextTaskDecorator decorator = new ContextTaskDecorator(metrics, () -> true);
        IllegalStateException error = new IllegalStateException("task failed");
        Runnable failed = decorator.decorate(() -> { throw error; });
        assertSame(error, assertThrows(IllegalStateException.class, failed::run));
        FutureTask<String> cancelled = new FutureTask<>(() -> "ignored");
        cancelled.cancel(false);
        decorator.decorate(cancelled).run();
        assertEquals(1, metrics.getFailedCount());
        assertEquals(0, metrics.getRejectedCount());
    }

    @Test
    void countsSubmittedFailureAndStillPassesContextWithMonitoringOff() throws Exception {
        ThreadPoolProperties properties = new ThreadPoolProperties();
        properties.setCoreSize(1);
        properties.setMaxSize(1);
        ThreadPoolTaskExecutor pool = new ThreadPoolAutoConfiguration().threadPoolTaskExecutor(properties, metrics);
        pool.initialize();
        try {
            IllegalStateException error = new IllegalStateException("submitted task failed");
            Future<?> failed = pool.submit(() -> { throw error; });
            assertSame(error, assertThrows(ExecutionException.class,
                    () -> failed.get(5, TimeUnit.SECONDS)).getCause());

            properties.setMonitorEnabled(false);
            MDC.put("traceId", "request");
            LogTraceContext.setTraceId("request");
            Future<String> result = pool.submit(() -> MDC.get("traceId") + "/" + LogTraceContext.getTraceId());
            assertEquals("request/request", result.get(5, TimeUnit.SECONDS));
            // 直接检查同一工作线程，避免下一次装饰过程掩盖上下文残留。
            FutureTask<Boolean> check = new FutureTask<>(() ->
                    MDC.get("traceId") == null && LogTraceContext.getTraceId() == null);
            assertTrue(pool.getThreadPoolExecutor().getQueue().offer(check));
            assertTrue(check.get(5, TimeUnit.SECONDS));
            assertEquals(1, metrics.getCompletedCount());
            assertEquals(1, metrics.getFailedCount());
        } finally {
            MDC.clear();
            LogTraceContext.clear();
            pool.shutdown();
        }
    }
}
