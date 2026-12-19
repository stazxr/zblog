package com.github.stazxr.zblog.ops.controller;

import com.github.stazxr.zblog.ops.domain.dto.OpsDto;
import com.github.stazxr.zblog.ops.domain.vo.OpsVo.*;
import com.github.stazxr.zblog.ops.service.BackupService;
import com.github.stazxr.zblog.ops.service.OpsService;
import com.github.stazxr.zblog.ops.service.ProbeService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.log.annotation.IgnoreLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ops")
@Api(tags = "消息与系统运维")
public class OpsController {
    private final OpsService ops;
    private final BackupService backup;
    private final ProbeService probes;

    @GetMapping("/inbox")
    @ApiOperation("消息通知中心")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "消息通知中心", code = "NTFCQ001", level = RouterLevel.PERM)
    @IgnoreLog
    public Inbox inbox(@RequestParam("page") int page, @RequestParam("unread") boolean unread) {
        return ops.inbox(page, unread);
    }

    @PostMapping("/read")
    @ApiOperation("标记消息已读")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "标记消息已读", code = "NTFCU001", level = RouterLevel.PERM)
    public boolean read(@Valid @RequestBody OpsDto.Read dto) {
        return ops.mark(dto);
    }

    @PostMapping("/publish")
    @ApiOperation("发布后台公告")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "发布后台公告", code = "NTFCA001", level = RouterLevel.PERM)
    @RateLimit(count = 6, time = 60, enableIp = true)
    public boolean publish(@Valid @RequestBody OpsDto.Notice dto) {
        return ops.publish(dto);
    }

    @GetMapping("/access")
    @ApiOperation("访问防护")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "访问防护", code = "GUARQ001", level = RouterLevel.PERM)
    @IgnoreLog
    public Access access() {
        return ops.access();
    }

    @PostMapping("/rule")
    @ApiOperation("保存防刷策略")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存防刷策略", code = "GUARU001", level = RouterLevel.PERM)
    public boolean rule(@Valid @RequestBody OpsDto.Rule dto) {
        return ops.saveRule(dto);
    }

    @PostMapping("/block")
    @ApiOperation("添加黑名单")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "添加黑名单", code = "GUARA001", level = RouterLevel.PERM)
    public boolean block(@Valid @RequestBody OpsDto.Block dto) {
        return ops.block(dto);
    }

    @PostMapping("/unblock")
    @ApiOperation("解除黑名单")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "解除黑名单", code = "GUARD001", level = RouterLevel.PERM)
    public boolean unblock(@Valid @RequestBody OpsDto.Ip dto) {
        return ops.unblock(dto);
    }

    @PostMapping("/health")
    @ApiOperation("检查服务状态")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "检查服务状态", code = "OPSHQ001", level = RouterLevel.PERM)
    @RateLimit(count = 6, time = 60, enableIp = true)
    public List<Check> health() {
        return probes.check();
    }

    @GetMapping("/backups")
    @ApiOperation("查看数据库备份")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看数据库备份", code = "BKUPQ001", level = RouterLevel.PERM)
    @IgnoreLog
    public Backups backups() {
        return backup.list();
    }

    @PostMapping("/backup")
    @ApiOperation("执行数据库备份")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "执行数据库备份", code = "BKUPA001", level = RouterLevel.PERM)
    @RateLimit(count = 2, time = 60, enableIp = true)
    public boolean backup() {
        return backup.start();
    }

    @PostMapping("/verify")
    @ApiOperation("校验备份文件")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "校验备份文件", code = "BKUPQ002", level = RouterLevel.PERM)
    @RateLimit(count = 6, time = 60, enableIp = true)
    public boolean verify(@Valid @RequestBody OpsDto.Verify dto) {
        return backup.verify(dto.getId());
    }
}
