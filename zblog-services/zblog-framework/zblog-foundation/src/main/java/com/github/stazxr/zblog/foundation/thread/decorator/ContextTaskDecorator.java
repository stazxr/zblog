package com.github.stazxr.zblog.foundation.thread.decorator;

import com.alibaba.ttl.TtlRunnable;
import com.github.stazxr.zblog.foundation.thread.monitor.TaskMetrics;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.function.BooleanSupplier;

/**
 * 提交时捕获线程上下文和日志字段，执行结束后恢复工作线程原有状态。
 *
 * @author SunTao
 * @since 2026-12-29
 */
public final class ContextTaskDecorator implements TaskDecorator {
    private final TaskMetrics metrics;
    private final BooleanSupplier monitorEnabled;

    /**
     * 创建线程池任务装饰器。
     *
     * @param metrics 线程池任务指标
     * @param monitorEnabled 任务提交时读取的监控开关
     */
    public ContextTaskDecorator(TaskMetrics metrics, BooleanSupplier monitorEnabled) {
        this.metrics = metrics;
        this.monitorEnabled = monitorEnabled;
    }

    /**
     * 包装任务，关闭监控时仍传递上下文，跳过计时和执行结果检查。
     *
     * @param task 待执行的任务
     * @return 携带提交线程上下文的任务
     */
    @Override
    @NonNull
    public Runnable decorate(@NonNull Runnable task) {
        Runnable captured = TtlRunnable.get(task, false, true);
        Map<String, String> mdc = MDC.getCopyOfContextMap();
        if (!monitorEnabled.getAsBoolean()) {
            return () -> runWithContext(captured, mdc);
        }

        long submitted = System.nanoTime();
        return () -> {
            long started = System.nanoTime();
            boolean returned = false;
            try {
                runWithContext(captured, mdc);
                returned = true;
            } finally {
                long elapsed = System.nanoTime() - started;
                metrics.recordCompletion(started - submitted, elapsed, !returned || failedSubmission(task));
            }
        };
    }

    /**
     * 在提交线程的日志上下文中执行任务，保留任务抛出的原始异常。
     *
     * @param captured 已捕获线程上下文的任务
     * @param mdc 提交线程的日志字段快照
     */
    private static void runWithContext(Runnable captured, @Nullable Map<String, String> mdc) {
        Map<String, String> previous = MDC.getCopyOfContextMap();
        try {
            restore(mdc);
            captured.run();
        } finally {
            restore(previous);
        }
    }

    /**
     * submit 提交的任务会将异常保存在 FutureTask 中，仅检查已结束的任务。
     *
     * @param task 线程池接收的原始任务
     * @return 任务以执行异常结束时返回 true，取消不计为失败
     */
    private static boolean failedSubmission(Runnable task) {
        if (!(task instanceof FutureTask<?>)) {
            return false;
        }
        FutureTask<?> future = (FutureTask<?>) task;
        if (!future.isDone() || future.isCancelled()) {
            return false;
        }
        try {
            future.get();
        } catch (ExecutionException ex) {
            return true;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (CancellationException ignored) {
            return false;
        }
        return false;
    }

    /**
     * 恢复指定的日志上下文。
     *
     * @param context 日志字段快照，为 null 时清空当前线程的日志字段
     */
    private static void restore(@Nullable Map<String, String> context) {
        if (context == null) {
            MDC.clear();
        } else {
            MDC.setContextMap(context);
        }
    }
}
