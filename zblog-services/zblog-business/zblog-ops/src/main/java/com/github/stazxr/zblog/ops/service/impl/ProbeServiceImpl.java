package com.github.stazxr.zblog.ops.service.impl;

import com.github.stazxr.zblog.notification.api.NotificationApi;

import com.github.stazxr.zblog.ops.domain.vo.OpsVo.Check;
import com.github.stazxr.zblog.ops.mapper.OpsMapper;
import com.github.stazxr.zblog.ops.service.ProbeService;
import com.github.stazxr.zblog.ai.service.AiConfigService;
import com.github.stazxr.zblog.foundation.file.autoconfigure.properties.FileProperties;
import com.github.stazxr.zblog.foundation.file.handler.FileHandlerEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProbeServiceImpl implements ProbeService {
    private final OpsMapper mapper;
    private final NotificationApi notices;
    private final FileProperties files;
    private final AiConfigService ai;
    private final ObjectProvider<JavaMailSender> mail;
    private final ObjectProvider<RedisConnectionFactory> redis;
    private final Map<String,String> last = new HashMap<>();
    private final ExecutorService workers = new ThreadPoolExecutor(5, 5, 0L, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(5), task -> {
                Thread thread = new Thread(task, "ops-check");
                thread.setDaemon(true);
                return thread;
            });

    @PreDestroy
    public void close() { workers.shutdownNow(); }

    @Scheduled(cron = "${ZBLOG_HEALTH_CRON:-}")
    public void scheduled() { check(); }

    @Override
    public synchronized List<Check> check() {
        Map<String, Callable<String>> probes = new LinkedHashMap<>();
        probes.put("MySQL", () -> mapper.ping() == 1 ? "查询成功" : null);
        probes.put("Redis", this::redisPing);
        probes.put("邮件", this::smtp);
        probes.put("存储", this::storage);
        probes.put("千问", this::models);
        List<Callable<Check>> calls = new ArrayList<>();
        probes.forEach((name, probe) -> calls.add(() -> run(name, probe)));
        List<Check> results = new ArrayList<>();
        try {
            List<Future<Check>> futures = workers.invokeAll(calls, 8, TimeUnit.SECONDS);
            int i = 0;
            for (String name : probes.keySet()) {
                Future<Check> f = futures.get(i++);
                results.add(f.isCancelled() ? new Check(name, "error", "检查超时", 8000) : f.get());
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("检查已取消");
        } catch (ExecutionException | RejectedExecutionException ex) {
            throw new IllegalStateException("检查线程繁忙，请稍后重试");
        }
        for (Check item : results) {
            String previous = last.put(item.getName(), item.getStatus());
            if (item.getStatus().equals(previous)) continue;
            if ("error".equals(item.getStatus()) || ("error".equals(previous) && "ok".equals(item.getStatus()))) {
                try {
                    notices.broadcast("服务", item.getName() + ("ok".equals(item.getStatus()) ? "已恢复" : "检查异常"),
                            item.getDetail(), 0);
                } catch (RuntimeException ex) {
                    last.remove(item.getName());
                    log.warn("检查结果无法写入消息中心");
                }
            }
        }
        return results;
    }

    private Check run(String name, Callable<String> probe) {
        long start = System.nanoTime();
        String message;
        String status;
        try {
            message = probe.call();
            status = message == null ? "unknown" : "ok";
            if (message == null) message = "未配置或缺少可检查的样本";
        } catch (Exception e) {
            status = "error";
            message = "检查失败，请核对连接、权限及服务配置";
        }
        return new Check(name, status, message, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
    }

    private String redisPing() {
        RedisConnectionFactory factory = redis.getIfAvailable();
        if (factory == null) return null;
        RedisConnection conn = factory.getConnection();
        try {
            if (!"PONG".equalsIgnoreCase(conn.ping())) throw new IllegalStateException();
            return "PING 收到 PONG";
        } finally {
            conn.close();
        }
    }

    private String smtp() throws Exception {
        JavaMailSender sender = mail.getIfAvailable();
        if (!(sender instanceof JavaMailSenderImpl)) return null;
        ((JavaMailSenderImpl) sender).testConnection();
        return "SMTP 连接成功，未发送邮件";
    }

    private String storage() throws Exception {
        int type = files.getStorageType();
        if (type == 1) {
            Path dir = Paths.get(files.getLocal().getStoragePathPrefix());
            if (!Files.isDirectory(dir) || !Files.isReadable(dir) || !Files.isWritable(dir)) throw new IllegalStateException();
            return "本地目录可读写，剩余 " + Files.getFileStore(dir).getUsableSpace() / 1048576 + " MiB";
        }
        String sample = mapper.sample(type);
        if (sample == null) return null;
        try (InputStream stream = FileHandlerEnum.instance(type).getFileStream(sample)) {
            stream.read();
            return "当前云存储样本读取成功";
        }
    }

    private String models() throws Exception {
        AiConfigService.Credentials c = ai.current();
        if (!c.ready()) return null;
        URL url = new URL("https://" + c.getWorkspace() + ".cn-beijing.maas.aliyuncs.com/api/v1/models");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        try {
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(4000);
            conn.setRequestProperty("Authorization", "Bearer " + c.getKey());
            if (conn.getResponseCode() != 200) throw new IllegalStateException();
            return "百炼模型列表可访问，未调用推理";
        } finally {
            conn.disconnect();
        }
    }
}
