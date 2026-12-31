package com.github.stazxr.zblog.governance.controller;

import com.github.stazxr.zblog.governance.domain.dto.LogAlertDto;

import com.github.stazxr.zblog.governance.domain.dto.LogArchiveDto;

import com.github.stazxr.zblog.governance.domain.dto.LogArchiveQueryDto;

import com.github.stazxr.zblog.governance.domain.dto.LogRecoverDto;

import com.github.stazxr.zblog.governance.domain.vo.LogAlertVo;

import com.github.stazxr.zblog.governance.domain.vo.LogArchiveVo;

import com.github.stazxr.zblog.governance.domain.vo.LogEventVo;

import com.github.stazxr.zblog.governance.domain.vo.LogInspectVo;

import com.github.stazxr.zblog.governance.domain.vo.LogNodeVo;

import com.github.stazxr.zblog.governance.operations.LogAlertTask;
import com.github.stazxr.zblog.governance.operations.LogArchiveStore;
import com.github.stazxr.zblog.governance.operations.LogInspector;
import com.github.stazxr.zblog.governance.operations.LogLifecycle;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.log.annotation.Log;
import com.github.stazxr.zblog.log.domain.dto.*;
import com.github.stazxr.zblog.log.domain.vo.*;
import com.github.stazxr.zblog.log.service.impl.LogRetryStore;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/** 日志告警、写入补偿与本节点归档管理。 */
@Api(tags = "日志运维")
@RestController
@RequestMapping("/api/logs")
public class LogOperationsController {
    private final LogLifecycle lifecycle;
    private final LogInspector inspector;
    private final LogAlertTask alerts;
    private final LogRetryStore retries;

    /** 注入告警与日志补偿组件。 */
    public LogOperationsController(LogAlertTask alerts, LogRetryStore retries, LogLifecycle lifecycle, LogInspector inspector) {
        this.lifecycle = lifecycle;
        this.inspector = inspector;
        this.alerts = alerts;
        this.retries = retries;
    }

    /** 查询告警策略。 */
    @GetMapping("/alerts")
    @ApiOperation("查询告警策略")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询告警策略", code = "LOGCQ007")
    public LogAlertVo alerts() {
        return alerts.settings();
    }

    /** 保存告警策略。 */
    @Log(recordContent = false)
    @PostMapping("/saveAlerts")
    @ApiOperation("保存告警策略")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存告警策略", code = "LOGCU003")
    public LogAlertVo saveAlerts(@RequestBody @Valid LogAlertDto input) {
        return alerts.save(input);
    }

    /** 查询告警历史。 */
    @GetMapping("/events")
    @ApiOperation("查询告警历史")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询告警历史", code = "LOGCQ008")
    public LogInspectVo<LogEventVo> events(LogInspectQueryDto query) {
        return inspector.events(query);
    }

    /** 查询日志补偿。 */
    @GetMapping("/retryStatus")
    @ApiOperation("查询日志补偿")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询日志补偿", code = "LOGCQ009")
    public LogRetryVo retryStatus() {
        return retries.status();
    }

    /** 重试失败日志。 */
    @Log
    @PostMapping("/retry")
    @ApiOperation("重试失败日志")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "重试失败日志", code = "LOGCU004")
    public LogRetryVo retry(@RequestBody LogRecoverDto input) {
        checkNode(input);
        return input.getName() == null ? retries.process(true) : retries.handle(input.getName(), false);
    }

    /** 查询日志归档。 */
    @GetMapping("/archives")
    @ApiOperation("查询日志归档")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询日志归档", code = "LOGCQ010")
    public List<LogArchiveVo> archives() throws IOException {
        return lifecycle.catalog();
    }

    /** 下载日志归档。 */
    @Log
    @GetMapping("/downloadArchive")
    @ApiOperation("下载日志归档")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "下载日志归档", code = "LOGCQ011")
    public void downloadArchive(LogArchiveQueryDto query, HttpServletResponse response) throws IOException {
        java.nio.file.Path path = LogArchiveStore.locate(query.getName());
        response.setContentType("application/gzip");
        response.setHeader("Content-Disposition", "attachment; filename=" + query.getName());
        java.nio.file.Files.copy(path, response.getOutputStream());
        response.flushBuffer();
    }

    /** 删除日志归档。 */
    @Log
    @PostMapping("/removeArchive")
    @ApiOperation("删除日志归档")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "删除日志归档", code = "LOGCD002")
    public void removeArchive(@RequestBody LogArchiveDto input) throws IOException {
        LogArchiveStore.remove(input.getName());
    }

    /** 请求链路。 */
    @GetMapping("/trace")
    @ApiOperation("请求链路")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "请求链路", code = "LOGCQ012")
    public LogInspectVo<LogTraceVo> trace(LogInspectQueryDto query) {
        return inspector.trace(query);
    }

    /** 慢 SQL。 */
    @GetMapping("/sql")
    @ApiOperation("慢 SQL")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "慢 SQL", code = "LOGCQ013")
    public LogInspectVo<LogSqlVo> sql(LogInspectQueryDto query) {
        return inspector.sql(query);
    }

    /** 日志节点监控。 */
    @GetMapping("/nodes")
    @ApiOperation("日志节点监控")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "日志节点监控", code = "LOGCQ014")
    public LogInspectVo<LogNodeVo> nodes(LogInspectQueryDto query) {
        return inspector.nodes(query);
    }

    /** 查询归档历史。 */
    @GetMapping("/history")
    @ApiOperation("查询归档历史")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询归档历史", code = "LOGCQ015")
    public LogInspectVo<LogHistoryVo> history(LogInspectQueryDto query) {
        return inspector.history(query);
    }

    /** 校验归档文件。 */
    @GetMapping("/verify")
    @ApiOperation("校验归档文件")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "校验归档文件", code = "LOGCQ016")
    public boolean verify(LogInspectQueryDto query) throws Exception {
        return lifecycle.verify(query.getName()) != null;
    }

    /** 恢复日志至历史表。 */
    @Log
    @PostMapping("/restore")
    @ApiOperation("恢复日志至历史表")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "恢复日志至历史表", code = "LOGCU005")
    public LogChangeVo restore(@RequestBody LogRecoverDto input) throws Exception {
        if (!input.getRemote()) {
            checkNode(input);
        }
        return lifecycle.restore(input);
    }

    /** 隔离失败日志。 */
    @Log
    @PostMapping("/ignoreRetry")
    @ApiOperation("隔离失败日志")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "隔离失败日志", code = "LOGCD003")
    public LogRetryVo ignoreRetry(@RequestBody LogRecoverDto input) {
        checkNode(input);
        return retries.handle(input.getName(), true);
    }

    /** 节点切换时拒绝误操作。 */
    private void checkNode(LogRecoverDto input) {
        if (!LogArchiveStore.node().equals(input.getNode())) {
            throw new IllegalArgumentException("请求节点已变更，请重新读取并使用会话保持");
        }
    }
}
