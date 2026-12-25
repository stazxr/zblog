package com.github.stazxr.zblog.log.service.impl;

import com.github.stazxr.zblog.log.service.AsyncLogService;

import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.github.stazxr.zblog.log.domain.entity.Log;
import com.github.stazxr.zblog.log.service.LogService;
import com.github.stazxr.zblog.util.net.IpRegionUtils;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.DisposableBean;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.LongAdder;

/** 日志专用写入队列，不持有请求对象。 */
@Service
public class AsyncLogServiceImpl implements AsyncLogService, DisposableBean {
    private final LogRetryStore retries;
    private final LogService logService;
    private final BlockingQueue<Log> queue = new ArrayBlockingQueue<>(1024);
    private final ScheduledExecutorService logExecutor = Executors.newSingleThreadScheduledExecutor(
            task -> new Thread(task, "logExecutor"));
    private final LongAdder written = new LongAdder();
    private final LongAdder writeNanos = new LongAdder();
    private final LongAdder failed = new LongAdder();
    private final LongAdder dropped = new LongAdder();
    private final LongAdder fallback = new LongAdder();
    private final LongAdder rejected = new LongAdder();
    private final Map<String, String> regions = new ConcurrentHashMap<>();
    private final Map<String, UserAgent> agents = new ConcurrentHashMap<>();

    /** @param logService 日志持久化服务 */
    public AsyncLogServiceImpl(LogService logService, LogRetryStore retries) {
        this.retries = retries;
        this.logService = logService;
        logExecutor.scheduleWithFixedDelay(this::flush, 200, 200, TimeUnit.MILLISECONDS);
    }

    /** @param log 已脱敏的日志快照，队列满时优先保留操作审计 */
    @Override
    public void saveAsync(Log log) {
        if (!queue.offer(log)) {
            rejected.increment();
            if (log.getLogType() == 2) {
                fallback.increment();
                saveNow(log);
            } else if (!retries.offer(log, "写入队列已满")) {
                dropped.increment();
            }
        }
    }

    /** 将写入耗时统计加入节点快照。 */
    @Override
    public void appendMetrics(Map<String, Number> values) {
        long total = written.sum();
        values.put("written", total);
        values.put("avgMs", total == 0 ? 0 : Math.round(writeNanos.sum() / 1000.0 / total) / 1000.0);
        values.put("successRate", total + failed.sum() == 0 ? 0 : Math.round(total * 10000.0 / (total + failed.sum())) / 100.0);
    }

    /** @param log 同步写入的日志 */
    @Override
    public void saveNow(Log log) {
        try {
            enrich(log);
            long start = System.nanoTime();
            if (!logService.save(log)) {
                throw new IllegalStateException("日志未写入");
            }
            written.increment();
            writeNanos.add(System.nanoTime() - start);
        } catch (RuntimeException ex) {
            failed.increment();
            if (!retries.offer(log, ex.getClass().getSimpleName())) {
                dropped.increment();
            }
        }
    }

    /** 每批最多写入 100 条，批次异常时单条重试。 */
    private void flush() {
        List<Log> batch = new ArrayList<>(100);
        if (queue.drainTo(batch, 100) == 0) {
            return;
        }
        try {
            batch.forEach(this::enrich);
            long start = System.nanoTime();
            if (logService.saveBatch(batch)) {
                written.add(batch.size());
                writeNanos.add(System.nanoTime() - start);
            } else {
                batch.forEach(this::saveNow);
            }
        } catch (RuntimeException ex) {
            batch.forEach(this::saveNow);
        }
    }

    /** @param log 补充 IP 归属地和浏览器信息，解析失败仍保留原始日志 */
    private void enrich(Log log) {
        try {
            if (regions.size() >= 1024) {
                regions.clear();
            }
            if (agents.size() >= 512) {
                agents.clear();
            }
            log.setAddress(regions.computeIfAbsent(log.getRequestIp(), IpRegionUtils::getRegion));
            UserAgent agent = agents.computeIfAbsent(log.getUserAgent(), UserAgentUtil::parse);
            log.setBrowser(agent.getBrowser().getName());
            log.setBrowserVersion(agent.getVersion());
            log.setPlatform(agent.getPlatform().getName());
        } catch (RuntimeException ignored) {
            // 缺失客户端信息时保留其他字段。
        }
    }

    /** @return 当前节点的待写入量、写入失败数和队列拒绝数 */
    @Override
    public Map<String, Number> metrics() {
        Map<String, Number> result = new LinkedHashMap<>();
        result.put("pending", queue.size());
        result.put("failed", failed.sum());
        result.put("rejected", rejected.sum());
        result.put("dropped", dropped.sum());
        result.put("fallback", fallback.sum());
        return result;
    }

    /** 应用关闭时排空队列。 */
    @Override
    public void destroy() throws InterruptedException {
        logExecutor.shutdown();
        logExecutor.awaitTermination(10, TimeUnit.SECONDS);
        while (!queue.isEmpty()) {
            flush();
        }
    }
}
