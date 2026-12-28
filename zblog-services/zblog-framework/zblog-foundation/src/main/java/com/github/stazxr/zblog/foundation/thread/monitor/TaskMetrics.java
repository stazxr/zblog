package com.github.stazxr.zblog.foundation.thread.monitor;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAccumulator;
import java.util.concurrent.atomic.LongAdder;

/**
 * 线程池任务累计指标，等待与执行耗时以纳秒记录、微秒展示。
 *
 * @author SunTao
 * @since 2026-12-29
 */
public final class TaskMetrics {
    private final LongAdder completed = new LongAdder();
    private final LongAdder failed = new LongAdder();
    private final LongAdder rejected = new LongAdder();
    private final LongAdder waiting = new LongAdder();
    private final LongAdder running = new LongAdder();
    private final LongAccumulator maxWait = new LongAccumulator(Long::max, 0L);
    private final LongAccumulator maxRun = new LongAccumulator(Long::max, 0L);

    /**
     * 记录一次任务执行，失败任务也参与耗时统计。
     *
     * @param waitNanos 从提交到开始执行的等待时间，单位为纳秒
     * @param runNanos 任务执行时间，单位为纳秒
     * @param failure 是否观察到任务执行异常
     */
    public void recordCompletion(long waitNanos, long runNanos, boolean failure) {
        waiting.add(waitNanos);
        running.add(runNanos);
        maxWait.accumulate(waitNanos);
        maxRun.accumulate(runNanos);
        if (failure) {
            failed.increment();
        }
        completed.increment();
    }

    /**
     * 记录一次拒绝事件，拒绝任务不参与执行耗时统计。
     */
    public void recordRejection() {
        rejected.increment();
    }

    /**
     * 获取参与耗时统计的任务数量。
     *
     * @return 已统计的任务总数
     */
    public long getCompletedCount() {
        return completed.sum();
    }

    /**
     * 获取任务执行失败次数。
     *
     * @return 累计失败次数，不含拒绝和取消
     */
    public long getFailedCount() {
        return failed.sum();
    }

    /**
     * 获取触发拒绝策略的次数。
     *
     * @return 累计拒绝次数
     */
    public long getRejectedCount() {
        return rejected.sum();
    }

    /**
     * 获取任务平均等待时间。
     *
     * @return 平均等待时间，单位为微秒
     */
    public long getAverageWaitMicros() {
        return TimeUnit.NANOSECONDS.toMicros(waiting.sum() / Math.max(1L, getCompletedCount()));
    }

    /**
     * 获取任务平均执行时间。
     *
     * @return 平均执行时间，单位为微秒
     */
    public long getAverageRunMicros() {
        return TimeUnit.NANOSECONDS.toMicros(running.sum() / Math.max(1L, getCompletedCount()));
    }

    /**
     * 获取任务最长等待时间。
     *
     * @return 最大等待时间，单位为微秒
     */
    public long getMaxWaitMicros() {
        return TimeUnit.NANOSECONDS.toMicros(maxWait.get());
    }

    /**
     * 获取任务最长执行时间。
     *
     * @return 最大执行时间，单位为微秒
     */
    public long getMaxRunMicros() {
        return TimeUnit.NANOSECONDS.toMicros(maxRun.get());
    }
}
