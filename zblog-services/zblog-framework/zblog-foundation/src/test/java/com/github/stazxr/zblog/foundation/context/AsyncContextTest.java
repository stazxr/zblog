package com.github.stazxr.zblog.foundation.context;

import com.github.stazxr.zblog.foundation.context.autoconfigure.properties.ContextProperties;
import com.github.stazxr.zblog.foundation.context.constant.TagConstants;
import com.github.stazxr.zblog.foundation.context.entity.ContextTag;
import com.github.stazxr.zblog.foundation.thread.autoconfigure.ThreadPoolAutoConfiguration;
import com.github.stazxr.zblog.foundation.thread.autoconfigure.properties.ThreadPoolProperties;
import com.github.stazxr.zblog.foundation.thread.monitor.TaskMetrics;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** 在同一工作线程验证提交快照、异常清理和拒绝统计。 */
class AsyncContextTest {
    @Test
    @SuppressWarnings("unchecked")
    void workerDoesNotShareParentContext() throws Exception {
        ThreadLocal<CoreContext> holder = (ThreadLocal<CoreContext>)
                ReflectionTestUtils.getField(CoreContextHolder.class, "CONTEXT");
        ContextProperties config = new ContextProperties();
        config.setTags(Collections.singletonList(new ContextTag(TagConstants.TRACE_ID_TAG, "")));
        CoreContext parent = new CoreContext(config);
        parent.put(new ContextTag(TagConstants.TRACE_ID_TAG, "first"));
        holder.set(parent);
        MDC.put("traceId", "first");
        CountDownLatch release = new CountDownLatch(1);
        try (AnnotationConfigApplicationContext app = new AnnotationConfigApplicationContext(ThreadPoolAutoConfiguration.class)) {
            ThreadPoolTaskExecutor pool = app.getBean(ThreadPoolTaskExecutor.class);
            Executor ttl = app.getBean("ttlExecutor", Executor.class);
            Future<?> first = pool.submit(() -> {
                assertTrue(release.await(5, TimeUnit.SECONDS));
                assertEquals("first", Context.getTraceId());
                assertEquals("first", MDC.get("traceId"));
                Context.put(new ContextTag(TagConstants.TRACE_ID_TAG, "changed"));
                MDC.put("traceId", "changed");
                throw new IllegalStateException("failed task");
            });
            CompletableFuture<String> second = CompletableFuture.supplyAsync(
                    () -> Context.getTraceId() + "/" + MDC.get("traceId"), ttl);
            CoreContextHolder.clear();
            MDC.clear();
            release.countDown();
            assertTrue(assertThrows(ExecutionException.class, () -> first.get(5, TimeUnit.SECONDS))
                    .getCause() instanceof IllegalStateException);
            assertEquals("first/first", second.get(5, TimeUnit.SECONDS));
            assertTrue(pool.submit(() -> holder.get() == null && MDC.get("traceId") == null).get(5, TimeUnit.SECONDS));
        } finally {
            release.countDown();
            CoreContextHolder.clear();
            MDC.clear();
        }
    }

    @Test
    void rejectedTasksAreCounted() throws Exception {
        ThreadPoolProperties properties = new ThreadPoolProperties();
        properties.setMaxSize(1);
        properties.setQueueCapacity(0);
        TaskMetrics metrics = new TaskMetrics();
        ThreadPoolTaskExecutor pool = new ThreadPoolAutoConfiguration().threadPoolTaskExecutor(properties, metrics);
        pool.initialize();
        CountDownLatch release = new CountDownLatch(1);
        try {
            Future<Boolean> first = pool.submit(() -> release.await(5, TimeUnit.SECONDS));
            assertThrows(RuntimeException.class, () -> pool.execute(() -> {}));
            assertEquals(1L, metrics.getRejectedCount());
            release.countDown();
            assertTrue(first.get(5, TimeUnit.SECONDS));
        } finally {
            release.countDown();
            pool.shutdown();
        }
        properties.setCoreSize(2);
        assertThrows(IllegalArgumentException.class, properties::validate);
    }

    @Test
    void tagSnapshotDoesNotChangeAfterCleanup() {
        ContextProperties config = new ContextProperties();
        config.setTags(Collections.singletonList(new ContextTag("Custom", null)));
        CoreContext context = new CoreContext(config);
        context.put(new ContextTag("CUSTOM", "original"));
        context.put(new ContextTag("other", "ignored"));
        java.util.Map<String, String> snapshot = context.getContextMap();
        context.clear();
        assertEquals(Collections.singletonMap("custom", "original"), snapshot);
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
    }
}
