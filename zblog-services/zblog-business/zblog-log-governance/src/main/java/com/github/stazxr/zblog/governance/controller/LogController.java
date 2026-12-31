package com.github.stazxr.zblog.governance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.user.domain.dto.query.UserLoginLogQueryDto;
import com.github.stazxr.zblog.user.domain.vo.UserLoginLogVo;
import com.github.stazxr.zblog.governance.operations.LogMaintenance;
import com.github.stazxr.zblog.user.service.UserLoginLogService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.log.annotation.Log;
import com.github.stazxr.zblog.log.autoconfigure.properties.LogProperties;
import com.github.stazxr.zblog.log.domain.dto.LogAuditQueryDto;
import com.github.stazxr.zblog.governance.domain.dto.LogCleanupDto;
import com.github.stazxr.zblog.governance.domain.dto.LogDeleteDto;
import com.github.stazxr.zblog.governance.domain.dto.LogDetailQueryDto;
import com.github.stazxr.zblog.log.domain.dto.LogIncidentDto;
import com.github.stazxr.zblog.governance.domain.dto.LogPolicyDto;
import com.github.stazxr.zblog.log.domain.dto.LogQueryDto;
import com.github.stazxr.zblog.log.domain.dto.LogRangeQueryDto;
import com.github.stazxr.zblog.log.domain.enums.LogType;
import com.github.stazxr.zblog.log.domain.vo.LogAuditVo;
import com.github.stazxr.zblog.log.domain.vo.LogChangeVo;
import com.github.stazxr.zblog.log.domain.vo.LogDetailVo;
import com.github.stazxr.zblog.log.domain.vo.LogIncidentVo;
import com.github.stazxr.zblog.governance.domain.vo.LogOverviewVo;
import com.github.stazxr.zblog.governance.domain.vo.LogSettingsVo;
import com.github.stazxr.zblog.log.domain.vo.LogVo;
import com.github.stazxr.zblog.log.service.LogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * 日志管理
 *
 * @author SunTao
 * @since 2022-08-04
 */
@RestController
@RequestMapping("/api/logs")
@Api(value = "LogController", tags = { "日志管理" })
public class LogController {
    private final LogService logService;
    private final UserLoginLogService userLoginLogService;
    private final LogMaintenance maintenance;
    private final LogProperties properties;

    /** 注入日志查询、配置和维护服务。 */
    public LogController(LogService logService, UserLoginLogService userLoginLogService,
                         LogMaintenance maintenance, LogProperties properties) {
        this.logService = logService;
        this.userLoginLogService = userLoginLogService;
        this.maintenance = maintenance;
        this.properties = properties;
    }

    /**
     * 分页查询接口日志列表
     *
     * @param queryDto 查询参数
     * @return IPage<LogVo>
     */
    @GetMapping(value = "/pageInterfaceLogList")
    @ApiOperation(value = "分页查询接口日志列表")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "分页查询接口日志列表", code = "LOGIQ001")
    public IPage<LogVo> pageInterfaceLogList(LogQueryDto queryDto) {
        queryDto.setLogType(LogType.INTERFACES.getValue());
        return logService.queryLogListByPage(queryDto);
    }

    /**
     * 分页查询操作日志列表
     *
     * @param queryDto 查询参数
     * @return IPage<LogVo>
     */
    @GetMapping(value = "/pageOperationLogList")
    @ApiOperation(value = "分页查询操作日志列表")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "分页查询操作日志列表", code = "LOGOQ001")
    public IPage<LogVo> pageOperationLogList(LogQueryDto queryDto) {
        queryDto.setLogType(LogType.OPERATION.getValue());
        return logService.queryLogListByPage(queryDto);
    }

    /**
     * 导出接口日志
     *
     * @param queryDto 查询参数
     * @param response Response
     */
    @Log
    @GetMapping("/exportInterfaceLog")
    @ApiOperation(value = "导出接口日志")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "导出接口日志", code = "LOGIE001")
    @RateLimit(count = 1, time = 10, message = "系统繁忙，请10秒后再试")
    public void exportInterfaceLog(LogQueryDto queryDto, HttpServletResponse response) {
        queryDto.setLogType(LogType.INTERFACES.getValue());
        logService.exportLogList(queryDto, response);
    }

    /**
     * 导出操作日志
     *
     * @param queryDto 查询参数
     * @param response Response
     */
    @Log
    @GetMapping("/exportOperationLog")
    @ApiOperation(value = "导出操作日志")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "导出操作日志", code = "LOGOE001")
    @RateLimit(count = 1, time = 10, message = "系统繁忙，请10秒后再试")
    public void exportOperationLog(LogQueryDto queryDto, HttpServletResponse response) {
        queryDto.setLogType(LogType.OPERATION.getValue());
        logService.exportLogList(queryDto, response);
    }

    /**
     * 查询接口日志详情
     *
     * @param queryDto 日志详情查询条件
     * @param logType 日志类型
     * @return 请求、响应和异常详情
     */
    @GetMapping("/queryInterfaceLogExpDetail")
    @ApiOperation(value = "查询接口日志详情")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "logId", value = "日志id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "查询接口日志详情", code = "LOGIQ002")
    public LogDetailVo queryInterfaceLogExpDetail(LogDetailQueryDto queryDto) {
        return logService.queryLogExpDetail(queryDto.getLogId(), LogType.INTERFACES.getValue());
    }

    /**
     * 查询操作日志详情
     *
     * @param queryDto 日志详情查询条件
     * @param logType 日志类型
     * @return 请求、响应和异常详情
     */
    @GetMapping("/queryOperationLogExpDetail")
    @ApiOperation(value = "查询操作日志详情")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "logId", value = "日志id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "查询操作日志详情", code = "LOGOQ002")
    public LogDetailVo queryOperationLogExpDetail(LogDetailQueryDto queryDto) {
        return logService.queryLogExpDetail(queryDto.getLogId(), LogType.OPERATION.getValue());
    }

    /**
     * 删除接口日志
     *
     * @param queryDto 查询参数
     */
    @Log
    @PostMapping(value = "/deleteInterfaceLog")
    @ApiOperation(value = "删除接口日志")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "删除接口日志", code = "LOGID001")
    public LogChangeVo deleteInterfaceLog(@RequestBody LogDeleteDto queryDto) {
        queryDto.setLogType(LogType.INTERFACES.getValue());
        return logService.deleteLog(queryDto);
    }

    /**
     * 删除操作日志
     *
     * @param queryDto 查询参数
     */
    @Log
    @PostMapping(value = "/deleteOperationLog")
    @ApiOperation(value = "删除操作日志")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "删除操作日志", code = "LOGOD001")
    public LogChangeVo deleteOperationLog(@RequestBody LogDeleteDto queryDto) {
        queryDto.setLogType(LogType.OPERATION.getValue());
        return logService.deleteLog(queryDto);
    }

    /**
     * 分页查询登录日志列表
     *
     * @param queryDto 查询参数
     * @return IPage<UserLoginLogVo>
     */
    @GetMapping(value = "/pageUserLoginLogList")
    @ApiOperation(value = "分页查询登录日志列表")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "分页查询登录日志列表", code = "LOGLQ001")
    public IPage<UserLoginLogVo> pageUserLoginLogList(UserLoginLogQueryDto queryDto) {
        return userLoginLogService.pageUserLoginLogList(queryDto);
    }

    /**
     * 导出登录日志
     *
     * @param queryDto 查询参数
     * @param response Response
     */
    @Log
    @GetMapping("/exportUserLoginLog")
    @ApiOperation(value = "导出登录日志")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "导出登录日志", code = "LOGLE001")
    @RateLimit(count = 1, time = 10, message = "系统繁忙，请10秒后再试")
    public void exportUserLoginLog(UserLoginLogQueryDto queryDto, HttpServletResponse response) {
        userLoginLogService.exportUserLoginLog(queryDto, response);
    }

    /** 日志概览，仅返回当前接口允许查看的数据。 */
    @GetMapping("/overview")
    @ApiOperation(value = "日志概览")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "日志概览", code = "LOGCQ001")
    public LogOverviewVo overview(LogRangeQueryDto queryDto) {
        return maintenance.overview(queryDto.getDays());
    }

    /** 异常日志，仅返回当前接口允许查看的数据。 */
    @GetMapping("/errors")
    @ApiOperation(value = "异常日志")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "异常日志", code = "LOGCQ002")
    public IPage<LogVo> errors(LogQueryDto queryDto) {
        queryDto.setLogType(LogType.INTERFACES.getValue());
        queryDto.setExecResult(false);
        return logService.queryLogListByPage(queryDto);
    }

    /** 慢接口日志，仅返回当前接口允许查看的数据。 */
    @GetMapping("/slow")
    @ApiOperation(value = "慢接口日志")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "慢接口日志", code = "LOGCQ003")
    public IPage<LogVo> slow(LogQueryDto queryDto) {
        queryDto.setLogType(LogType.INTERFACES.getValue());
        queryDto.setCostTime(Math.max(queryDto.getCostTime() == null ? 0D : queryDto.getCostTime(), properties.option("slow", 1000)));
        return logService.queryLogListByPage(queryDto);
    }

    /** 日志管理，仅返回当前接口允许查看的数据。 */
    @GetMapping("/settings")
    @ApiOperation(value = "日志管理")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "日志管理", code = "LOGCQ004")
    public LogSettingsVo settings() {
        return maintenance.inspect();
    }

    /** 保存日志策略，使用版本号防止覆盖其他管理员的修改。 */
    @Log
    @PostMapping("/saveSettings")
    @ApiOperation(value = "保存日志策略")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存日志策略", code = "LOGCU001")
    public LogChangeVo saveSettings(@RequestBody @Valid LogPolicyDto input) {
        return maintenance.save(input);
    }

    /**
     * 按预览时的策略清理一批到期记录。
     * @param input 预览版本
     * @return 实际删除数量
     */
    @Log
    @PostMapping("/cleanup")
    @ApiOperation("清理到期日志")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "清理到期日志", code = "LOGCD001")
    public LogChangeVo cleanup(@RequestBody @Valid LogCleanupDto input) {
        return maintenance.cleanup(input);
    }

    /** @return 失败接口按错误码聚合的统计 */
    @GetMapping("/incidents")
    @ApiOperation("查询异常聚合")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询异常聚合", code = "LOGCQ006")
    public java.util.List<LogIncidentVo> incidents(LogRangeQueryDto queryDto) {
        return logService.incidents(queryDto);
    }

    /** @return 当前处理结果 */
    @Log
    @PostMapping("/incident")
    @ApiOperation("处理异常")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "处理异常", code = "LOGCU002")
    public LogIncidentVo handleIncident(@RequestBody LogIncidentDto dto) {
        return logService.handleIncident(dto);
    }

    /** @return 按流水号或配置模块筛选的变更明细 */
    @GetMapping("/audit")
    @ApiOperation("操作审计")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "操作审计", code = "LOGCQ005")
    public java.util.List<LogAuditVo> audit(LogAuditQueryDto queryDto) {
        return logService.audit(queryDto);
    }
}
