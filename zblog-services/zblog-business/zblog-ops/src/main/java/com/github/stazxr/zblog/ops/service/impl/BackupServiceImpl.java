package com.github.stazxr.zblog.ops.service.impl;

import com.github.stazxr.zblog.notification.api.NotificationApi;

import com.github.stazxr.zblog.ops.domain.vo.OpsVo.*;
import com.github.stazxr.zblog.ops.mapper.OpsMapper;
import com.github.stazxr.zblog.ops.service.BackupService;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.PreDestroy;
import java.io.*;
import java.nio.file.*;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.GZIPOutputStream;

@Service
public class BackupServiceImpl implements BackupService {
    private final OpsMapper mapper;
    private final NotificationApi notices;
    private final Path dir;
    private final Path options;
    private final Path binary;
    private final String cron;
    private final AtomicBoolean busy = new AtomicBoolean();
    private final ScheduledExecutorService pool = Executors.newScheduledThreadPool(2);
    private volatile Process process;

    public BackupServiceImpl(OpsMapper mapper, NotificationApi notices, @Value("${ZBLOG_BACKUP_DIR:}") String dir,
                             @Value("${ZBLOG_MYSQL_CNF:}") String options,
                             @Value("${ZBLOG_MYSQLDUMP:}") String binary,
                             @Value("${ZBLOG_BACKUP_CRON:-}") String cron) {
        this.mapper = mapper;
        this.notices = notices;
        this.dir = Paths.get(dir).normalize();
        this.options = Paths.get(options).normalize();
        this.binary = Paths.get(binary).normalize();
        this.cron = cron;
    }

    @PreDestroy
    public void stop() {
        pool.shutdownNow();
        Process active = process;
        if (active != null) active.destroyForcibly();
    }

    private boolean ready() {
        return dir.isAbsolute() && Files.isDirectory(dir) && Files.isWritable(dir)
                && options.isAbsolute() && Files.isRegularFile(options) && Files.isReadable(options)
                && binary.isAbsolute() && Files.isRegularFile(binary) && Files.isExecutable(binary);
    }

    @Override
    public Backups list() {
        return new Backups(mapper.backups(), ready(), busy.get(), cron);
    }

    @Scheduled(cron = "${ZBLOG_BACKUP_CRON:-}")
    public void scheduled() {
        if (ready()) submit(0L);
        else notices.broadcast("备份", "定时备份未执行", "请检查服务端备份配置。", 0);
    }

    @Override
    public boolean start() { return submit(SecurityUtils.getLoginId()); }

    private boolean submit(long uid) {
        Assert.state(ready(), "请先配置服务端备份目录、客户端配置和 mysqldump");
        if (!busy.compareAndSet(false, true)) return false;
        try {
            String db = mapper.databaseName();
            Assert.state(db != null && db.matches("[A-Za-z0-9_][A-Za-z0-9_-]*"), "数据库名称无效");
            String id = UUID.randomUUID().toString().replace("-", "");
            String filename = "zblog-" + id + ".sql.gz";
            mapper.expireBackups();
            mapper.create(id, filename, uid);
            pool.execute(() -> execute(id, db, filename, uid));
            return true;
        } catch (RuntimeException ex) {
            busy.set(false);
            throw ex;
        }
    }

    private void execute(String id, String db, String filename, long uid) {
        Path temp = dir.resolve(filename + ".part");
        Path output = dir.resolve(filename);
        try {
            boolean success = false;
            long size = 0;
            String sum = "";
            try {
                dump(db, temp);
                size = Files.size(temp);
                sum = checksum(temp);
                Files.move(temp, output, StandardCopyOption.ATOMIC_MOVE);
                success = true;
            } catch (Exception e) {
                Files.deleteIfExists(temp);
            }
            String detail = success ? "逻辑备份已完成" : "导出失败，请检查 mysqldump、数据库权限及磁盘空间";
            mapper.finish(id, success ? "SUCCESS" : "FAILED", detail, size, sum);
            notices.broadcast("备份", success ? "数据库备份成功" : "数据库备份失败", detail, uid);
        } catch (IOException e) {
            mapper.finish(id, "FAILED", "临时文件清理失败，请检查目录权限", 0, "");
        } finally {
            busy.set(false);
        }
    }

    private void dump(String db, Path target) throws IOException, InterruptedException {
        ProcessBuilder command = new ProcessBuilder(binary.toString(), "--defaults-file=" + options,
                "--single-transaction", "--quick", "--hex-blob", "--no-tablespaces",
                "--set-gtid-purged=OFF", "--default-character-set=utf8mb4", "--databases", db);
        command.environment().clear();
        if (System.getenv("SystemRoot") != null) command.environment().put("SystemRoot", System.getenv("SystemRoot"));
        command.redirectError(ProcessBuilder.Redirect.to(new File(File.separatorChar == '/' ? "/dev/null" : "NUL")));
        Process child = command.start();
        process = child;
        ScheduledFuture<?> timeout = pool.schedule(child::destroyForcibly, 60, TimeUnit.MINUTES);
        try (InputStream in = child.getInputStream();
             GZIPOutputStream out = new GZIPOutputStream(Files.newOutputStream(target, StandardOpenOption.CREATE_NEW))) {
            child.getOutputStream().close();
            byte[] buf = new byte[65536];
            long total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
                total += n;
            }
            if (child.waitFor() != 0 || total == 0) throw new IOException("备份未完成");
        } finally {
            timeout.cancel(false);
            child.destroyForcibly();
            process = null;
        }
    }

    static String checksum(Path path) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (DigestInputStream in = new DigestInputStream(Files.newInputStream(path), digest)) {
            byte[] buffer = new byte[65536];
            while (in.read(buffer) != -1) { /* stream */ }
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest()) hex.append(String.format("%02x", b & 255));
        return hex.toString();
    }

    @Override
    public boolean verify(String id) {
        Backup row = mapper.find(id);
        if (row == null || !"SUCCESS".equals(row.getStatus()) || !dir.isAbsolute()) return false;
        Path file = dir.resolve("zblog-" + id + ".sql.gz");
        try {
            return Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) && Files.size(file) == row.getBytes()
                    && checksum(file).equals(row.getSha256());
        } catch (Exception ex) {
            return false;
        }
    }
}
