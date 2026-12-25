package com.github.stazxr.zblog.log.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.stazxr.zblog.log.domain.entity.Log;
import com.github.stazxr.zblog.log.domain.vo.LogFailedVo;
import com.github.stazxr.zblog.log.domain.vo.LogRetryVo;
import com.github.stazxr.zblog.log.mapper.LogHistoryMapper;
import com.github.stazxr.zblog.log.service.LogService;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Stream;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 按节点保存失败日志。文件名前缀记录尝试次数，进程重启后继续补偿。 */
@Component
public class LogRetryStore {
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
    private final Path directory = Paths.get(System.getenv().getOrDefault("ZBLOG_LOG_RETRY_DIR",
            System.getProperty("user.home") + "/.zblog/log-retry"));
    private final LongAdder recovered = new LongAdder();
    private final LongAdder errors = new LongAdder();
    private final LogService service;
    private final LogHistoryMapper logHistoryMapper;

    private final com.github.stazxr.zblog.log.autoconfigure.properties.LogProperties policy;
    private final java.util.Map<String, Path> pending = new java.util.LinkedHashMap<>();
    private final java.util.Map<String, Path> manual = new java.util.LinkedHashMap<>();
    private long used;

    /** 启动时重建索引，运行中按文件增量更新，无需每分钟扫描整个目录。 */
    public LogRetryStore(LogService service, LogHistoryMapper logHistoryMapper,
                         com.github.stazxr.zblog.log.autoconfigure.properties.LogProperties policy) {
        this.service = service;
        this.logHistoryMapper = logHistoryMapper;
        this.policy = policy;
        if (Files.isDirectory(directory)) {
            try (Stream<Path> files = Files.walk(directory, 2)) {
                files.filter(p -> Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS)).forEach(p -> {
                    String name = p.getFileName().toString();
                    used += p.toFile().length();
                    if (name.matches("[0-3]-[0-9]+[.]json")) {
                        (name.startsWith("3") ? manual : pending).put(name, p);
                    }
                });
            } catch (IOException ex) {
                errors.increment();
            }
        }
    }

    /** 写入失败日志前检查容量及磁盘余量，按原主键分散到 64 个子目录。 */
    public synchronized boolean offer(Log log, String reason) {
        try {
            Path folder = directory.resolve(String.valueOf(Math.floorMod(log.getId(), 64)));
            Files.createDirectories(folder);
            String name = "0-" + log.getId() + ".json";
            if (pending.containsKey(name)) {
                return true;
            }
            byte[] bytes = mapper.writeValueAsBytes(log);
            if (used + bytes.length + 256 > policy.option("retryMiB", 512) * 1048576L
                    || folder.toFile().getUsableSpace() - bytes.length < policy.option("reserveMiB", 256) * 1048576L) {
                errors.increment();
                return false;
            }
            Path target = folder.resolve(name);
            Path temp = Files.createTempFile(folder, "pending", ".tmp");
            try {
                Files.write(temp, bytes);
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE);
                pending.put(name, target);
                used += bytes.length;
                reason(target, reason);
                return true;
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (Exception ex) {
            errors.increment();
            return false;
        }
    }

    /** 单独保存异常类型，不记录可能包含业务参数的异常消息。 */
    private void reason(Path file, String text) {
        try {
            Path meta = file.resolveSibling(file.getFileName().toString().substring(2) + ".reason");
            long old = meta.toFile().length();
            if (text == null) {
                Files.deleteIfExists(meta);
            } else {
                Files.write(meta, text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
            used += meta.toFile().length() - old;
        } catch (IOException ex) {
            errors.increment();
        }
    }

    /** 自动重试一批。 */
    @Scheduled(fixedDelay = 60000, initialDelay = 30000)
    public void retry() {
        process(false);
    }

    /** @return 本节点积压量及最早的五十条人工处理记录 */
    public synchronized LogRetryVo status() {
        LogRetryVo result = new LogRetryVo();
        result.setPending(pending.size());
        result.setManual(manual.size());
        result.setRecovered(recovered.sum());
        result.setErrors(errors.sum());
        result.setBytes(used);
        result.setNode(System.getenv().getOrDefault("ZBLOG_LOG_NODE", System.getenv().getOrDefault("HOSTNAME",
                System.getenv().getOrDefault("COMPUTERNAME", "local"))));
        java.util.List<LogFailedVo> details = new java.util.ArrayList<>();
        manual.entrySet().stream().limit(50).forEach(entry -> {
            String name = entry.getKey();
            Path path = entry.getValue();
            LogFailedVo item = new LogFailedVo();
            item.setId(name);
            item.setAttempts(3);
            item.setTime(path.toFile().lastModified());
            try {
                Log log = mapper.readValue(Files.readAllBytes(path), Log.class);
                item.setTrace(log.getTraceId());
                item.setCode(log.getInterfaceCode());
                Path meta = path.resolveSibling(name.substring(2) + ".reason");
                item.setReason(Files.exists(meta) ? new String(Files.readAllBytes(meta), java.nio.charset.StandardCharsets.UTF_8) : "未知");
            } catch (Exception ex) {
                item.setReason("文件读取失败");
            }
            details.add(item);
        });
        result.setDetails(details);
        return result;
    }

    /** 只锁定索引快照，避免数据库故障期间阻塞待补偿日志落盘。 */
    public LogRetryVo process(boolean stopped) {
        Path[] batch;
        synchronized (this) {
            batch = (stopped ? manual : pending).values().stream().limit(50).toArray(Path[]::new);
        }
        for (Path path : batch) {
            replay(path, false);
        }
        return status();
    }

    /** 通过当前节点索引定位单条记录，忽略操作转入隔离文件。 */
    public LogRetryVo handle(String name, boolean ignore) {
        Path path;
        synchronized (this) {
            path = manual.get(name);
        }
        if (path == null) {
            throw new IllegalArgumentException("记录已处理或节点不匹配");
        }
        replay(path, ignore);
        return status();
    }

    private final Object replayLock = new Object();

    /** 已归档或已入库的记录无需再次写入。 */
    private void replay(Path path, boolean ignore) {
        synchronized (replayLock) {
            String name = path.getFileName().toString();
            if (!Files.exists(path)) {
                return;
            }
            try {
                if (!ignore) {
                    Log log = mapper.readValue(Files.readAllBytes(path), Log.class);
                    int found = logHistoryMapper.countStored(log.getId(), log.getCreateDate());
                    if (found == 0 && !service.save(log)) {
                        throw new IllegalStateException("日志补偿未写入");
                    }
                }
                synchronized (this) {
                    long size = Files.size(path);
                    if (ignore) {
                        Files.move(path, path.resolveSibling(name + ".ignored"));
                    } else {
                        Files.delete(path);
                        used -= size;
                        recovered.increment();
                    }
                    reason(path, null);
                    pending.remove(name);
                    manual.remove(name);
                }
            } catch (Exception ex) {
                synchronized (this) {
                    try {
                        String next = Math.min(3, name.charAt(0) - '0' + 1) + name.substring(1);
                        Path target = path.resolveSibling(next);
                        if (!name.equals(next)) {
                            Files.move(path, target);
                        }
                        pending.remove(name);
                        manual.remove(name);
                        (next.startsWith("3") ? manual : pending).put(next, target);
                        reason(target, ex.getClass().getSimpleName());
                        Files.setLastModifiedTime(target, java.nio.file.attribute.FileTime.fromMillis(System.currentTimeMillis()));
                    } catch (IOException failure) {
                        errors.increment();
                    }
                }
            }
        }
    }

    /** @return 补偿目录所在磁盘剩余容量 */
    public long freeMiB() {
        Path path = directory.toAbsolutePath();
        while (path != null && !Files.exists(path)) {
            path = path.getParent();
        }
        return path == null ? 0 : path.toFile().getUsableSpace() / 1048576;
    }
}
