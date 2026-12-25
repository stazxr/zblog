package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.base.mapper.OpsRunMapper;
import com.github.stazxr.zblog.base.mapper.UserLoginLogMapper;
import com.github.stazxr.zblog.base.mapper.UserMapper;
import com.github.stazxr.zblog.base.mapper.ZbSettingMapper;
import com.github.stazxr.zblog.base.service.NoticeService;
import com.github.stazxr.zblog.foundation.notify.mail.MailReceiver;
import com.github.stazxr.zblog.foundation.notify.mail.MailService;
import com.github.stazxr.zblog.log.domain.dto.LogAlertDto;
import com.github.stazxr.zblog.log.domain.vo.LogAlertVo;
import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;
import com.github.stazxr.zblog.log.mapper.LogMapper;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import com.github.stazxr.zblog.log.mapper.LogAlarmStateMapper;
import com.github.stazxr.zblog.log.mapper.LogAlertEventMapper;
import com.github.stazxr.zblog.log.mapper.LogNodeMapper;
import com.github.stazxr.zblog.log.mapper.LogStatisticsMinuteMapper;

import java.util.List;
import java.util.UUID;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 按接口汇总失败次数，通过数据库条件更新避免多个节点重复通知。 */
@Component
public class LogAlertTask {
    private final org.springframework.transaction.support.TransactionTemplate transactions;
    private final UserMapper userMapper;
    private final LogMapper logMapper;
    private final LogStatisticsMinuteMapper logStatisticsMinuteMapper;
    private final UserLoginLogMapper userLoginLogMapper;
    private final OpsRunMapper opsRunMapper;
    private final LogNodeMapper logNodeMapper;
    private final ZbSettingMapper zbSettingMapper;
    private final LogAlarmStateMapper logAlarmStateMapper;
    private final LogAlertEventMapper logAlertEventMapper;
    private final NoticeService notices;
    private final MailService mail;
    private final PolicyService policies;
    private final ObjectMapper mapper = new ObjectMapper();

    /** 初始化告警任务与通知渠道。 */
    public LogAlertTask(UserMapper userMapper,
            LogMapper logMapper,
            LogStatisticsMinuteMapper logStatisticsMinuteMapper,
            UserLoginLogMapper userLoginLogMapper,
            OpsRunMapper opsRunMapper,
            LogNodeMapper logNodeMapper,
            ZbSettingMapper zbSettingMapper,
            LogAlarmStateMapper logAlarmStateMapper,
            LogAlertEventMapper logAlertEventMapper, NoticeService notices, MailService mail, PolicyService policies,
                        org.springframework.transaction.PlatformTransactionManager manager) {
        this.transactions = new org.springframework.transaction.support.TransactionTemplate(manager);
        this.userMapper = userMapper;
        this.logMapper = logMapper;
        this.logStatisticsMinuteMapper = logStatisticsMinuteMapper;
        this.userLoginLogMapper = userLoginLogMapper;
        this.opsRunMapper = opsRunMapper;
        this.logNodeMapper = logNodeMapper;
        this.zbSettingMapper = zbSettingMapper;
        this.logAlarmStateMapper = logAlarmStateMapper;
        this.logAlertEventMapper = logAlertEventMapper;
        this.notices = notices;
        this.mail = mail;
        this.policies = policies;
    }

    /** @return 当前策略，首次使用默认关闭 */
    public LogAlertVo settings() {
        ObjectNode values = mapper.createObjectNode().put("threshold", 10).put("minutes", 5)
                .put("cooldown", 15).put("recovery", true).put("email", "").put("userId", "");
        values.setAll(policies.read("log_alert"));
        return mapper.convertValue(values, LogAlertVo.class);
    }

    /** 乐观锁保存配置，修改策略后重置上一次告警状态。 */
    @Transactional
    public LogAlertVo save(LogAlertDto input) {
        String email = input.getEmail() == null ? "" : input.getEmail().trim();
        String user = input.getUserId() == null ? "" : input.getUserId().trim();
        if (input.getMinutes() < 1 || input.getMinutes() > 60 || input.getThreshold() < 1
                || input.getThreshold() > 100000 || input.getCooldown() < 1 || input.getCooldown() > 1440
                || email.length() > 254 || (!email.isEmpty() && !email.matches("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+[.][a-zA-Z]{2,}"))) {
            throw new IllegalArgumentException("请检查告警参数或邮箱");
        }
        if (input.getEnabled() || !user.isEmpty()) {
            if (!user.matches("[1-9][0-9]{0,18}") || new java.math.BigInteger(user).bitLength() > 63
                    || userMapper.countActiveUser(Long.valueOf(user)) == 0) {
                throw new IllegalArgumentException("请填写有效的站内用户编号");
            }
        }
        input.setEmail(email);
        input.setUserId(user);
        ObjectNode data = mapper.valueToTree(input);
        data.remove("version");
        data.fields().forEachRemaining(entry -> {
            if (entry.getKey().endsWith("Threshold") && (entry.getValue().asInt() < 0 || entry.getValue().asInt() > 1000000)) {
                throw new IllegalArgumentException("告警阈值超出范围");
            }
        });
        policies.update("log_alert", data, input.getVersion());
        // 策略更新与告警判断共用版本行锁，仅重置本次读到的冷却状态，保留告警历史。
        List<String> keys = logAlarmStateMapper.selectKeys();
        for (int start = 0; start < keys.size(); start += 500) {
            logAlarmStateMapper.clearStates(keys.subList(start, Math.min(start + 500, keys.size())));
        }
        return settings();
    }

    /** 每分钟检查窗口，按规则和目标独立计算冷却时间。 */
    @Scheduled(fixedDelay = 60000, initialDelay = 60000)
    public void check() {
        LogAlertVo rule = settings();
        if (!rule.getEnabled()) {
            return;
        }
        java.util.Map<String, String> active = new java.util.LinkedHashMap<>();
        int window = rule.getMinutes();
        logStatisticsMinuteMapper.alertCounts(window).forEach(row -> {
            match(active, "接口失败/" + row.getCode(), row.getErrors(), rule.getThreshold());
            match(active, "慢接口/" + row.getCode(), row.getSlowCount(), rule.getSlowThreshold());
        });
        // 跳过尚未结束的当前分钟，按错误码独立计算冷却和恢复。
        if (rule.getErrorCodeThreshold() > 0) {
            LocalDateTime end = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
            logMapper.countFrequentErrors(end.minusMinutes(window), end, rule.getErrorCodeThreshold(),
                    ErrorCode.DEFAULT_SYSTEM_ERROR_CODE).forEach(row ->
                    match(active, "错误码/" + row.getErrorCode(), row.getFailures(), rule.getErrorCodeThreshold()));
        }
        if (rule.getLoginThreshold() > 0) {
            userLoginLogMapper.loginFailures(window).forEach(row ->
                    match(active, "登录失败/" + row.getIp(), row.getFailures(), rule.getLoginThreshold()));
        }
        if (rule.getArchiveThreshold() > 0) {
            match(active, "归档失败", opsRunMapper.countArchiveFailures(window), rule.getArchiveThreshold());
        }
        logNodeMapper.activeNodes().forEach(row -> {
                    String node = row.getNodeId();
            try {
                com.fasterxml.jackson.databind.JsonNode metrics = mapper.readTree(row.getMetrics());
                match(active, "队列积压/" + node, metrics.path("pending").asLong(), rule.getQueueThreshold());
                match(active, "日志丢弃/" + node, metrics.path("dropDelta").asLong(), rule.getDropThreshold());
                long free = metrics.path("freeMiB").asLong();
                if (rule.getDiskThreshold() > 0 && free < rule.getDiskThreshold()) {
                    active.put("磁盘不足/" + node, "剩余 " + free + " MB，最低要求 " + rule.getDiskThreshold() + " MB");
                }
            } catch (java.io.IOException ex) {
                throw new IllegalStateException("节点快照读取失败", ex);
            }
        });
        List<AlertMessage> messages = transactions.execute(status -> claim(rule, active));
        if (messages == null) {
            return;
        }
        for (AlertMessage event : messages) {
            deliver(event.id, "STATION", () -> notices.notifyUsers(event.kind, event.title,
                    event.text, Long.parseLong(rule.getUserId()), event.link));
            if (!rule.getEmail().isEmpty()) {
                deliver(event.id, "MAIL", () -> mail.sendSimpleMail(MailReceiver.setReceive(rule.getEmail()), event.title, event.text));
            }
        }
    }

    /** 零阈值表示停用该类告警。 */
    private void match(java.util.Map<String, String> active, String key, long value, int threshold) {
        if (threshold > 0 && value >= threshold) {
            active.put(key, "当前值 " + value + "，阈值 " + threshold);
        }
    }

    /** 锁定策略版本，告警状态和历史原子写入，事务提交后再发送。 */
    private List<AlertMessage> claim(LogAlertVo rule, java.util.Map<String, String> active) {
        List<AlertMessage> messages = new java.util.ArrayList<>();
        if (zbSettingMapper.lockAlertVersion() != rule.getVersion()) {
            return messages;
        }
        List<String> keys = logAlarmStateMapper.selectKeys();
        for (String key : active.keySet()) {
            if (!keys.contains(key)) {
                keys.add(key);
            }
        }
        for (String key : keys) {
            boolean firing = active.containsKey(key);
            if (firing) {
                if (logAlarmStateMapper.register(key) == 0
                        && logAlarmStateMapper.renew(key, rule.getCooldown()) == 0) {
                    continue;
                }
            } else {
                logAlarmStateMapper.removeState(key);
            }
            String id = UUID.randomUUID().toString();
            AlertMessage message = new AlertMessage(id, key, active.get(key), rule.getMinutes());
            boolean send = firing || rule.getRecovery();
            logAlertEventMapper.addEvent(id, message.title, message.text, send ? "待提交" : "未启用", send && !rule.getEmail().isEmpty() ? "待提交" : "未启用");
            if (send) {
                messages.add(message);
            }
        }
        return messages;
    }

    /** 站内消息、邮件与告警历史采用相同的标题和说明。 */
    private static final class AlertMessage {
        private final String id;
        private final String kind;
        private final String title;
        private final String text;
        private final String link;

        /** 按告警对象生成文案，恢复仅表示本轮不再触发该规则。 */
        private AlertMessage(String id, String key, String value, int minutes) {
            this.id = id;
            boolean firing = value != null;
            kind = firing ? "告警" : "恢复";
            String[] parts = key.split("/", 2);
            String target = parts.length > 1 ? parts[1] : "";
            String subject;
            String path;
            String period = "最近 " + minutes + " 分钟内，";
            switch (parts[0]) {
                case "登录失败":
                    subject = "登录失败次数";
                    path = "/monitor/login-log?loginIp=" + org.springframework.web.util.UriUtils.encode(target, java.nio.charset.StandardCharsets.UTF_8);
                    target = "IP " + target;
                    break;
                case "接口失败":
                    subject = "接口失败次数";
                    path = "/logs/errors?interfaceCode=" + org.springframework.web.util.UriUtils.encode(target, java.nio.charset.StandardCharsets.UTF_8);
                    break;
                case "错误码":
                    subject = "错误码出现频率";
                    path = "/logs/errors";
                    break;
                case "慢接口":
                    subject = "慢接口次数";
                    path = "/logs/slow?interfaceCode=" + org.springframework.web.util.UriUtils.encode(target, java.nio.charset.StandardCharsets.UTF_8);
                    break;
                case "归档失败":
                    subject = "日志归档失败次数";
                    path = "/logs/settings?tab=archives";
                    break;
                default:
                    subject = parts[0];
                    target = "节点 " + target;
                    path = "/logs/settings?tab=nodes";
                    period = "最近一次节点检查中，";
            }
            link = path;
            title = subject + (firing ? "告警" : "告警已解除");
            String object = target.isEmpty() ? "" : target + " 的";
            if ("登录失败".equals(parts[0])) {
                text = period + target + (firing ? " 登录失败次数已达到阈值。" + value + "。请核查登录来源。"
                        : " 的登录失败次数已低于告警阈值。此通知仅表示失败次数回落。");
            } else {
                text = period + object + subject + (firing ? "达到告警条件。" + value + "。" : "已不再满足告警条件。");
            }
        }
    }

    /** 两种渠道独立记录提交结果，邮件最终送达情况以邮件中心为准。 */
    private void deliver(String id, String channel, Runnable action) {
        String status = "已提交";
        try {
            action.run();
        } catch (RuntimeException ex) {
            status = "提交失败";
        }
        logAlertEventMapper.updateDelivery(id, "STATION".equals(channel), status);
    }
}
