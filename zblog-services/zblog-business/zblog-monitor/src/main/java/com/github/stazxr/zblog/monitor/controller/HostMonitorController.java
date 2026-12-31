package com.github.stazxr.zblog.monitor.controller;

import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.monitor.config.HostMonitorSnapshot;
import com.github.stazxr.zblog.monitor.domain.bo.HostData;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.log.annotation.IgnoreLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

/**
 * 主机监控
 *
 * @author SunTao
 * @since 2021-09-05
 */
@RestController
@RequestMapping("/api/host")
@Api(value = "HostMonitorController", tags = { "主机监控" })
public class HostMonitorController {
    private final HostMonitorSnapshot hostMonitorSnapshot;

    public HostMonitorController(HostMonitorSnapshot hostMonitorSnapshot) {
        this.hostMonitorSnapshot = hostMonitorSnapshot;
    }

    /**
     * 查询主机信息
     *
     * @return ServerData
     */
    @IgnoreLog
    @GetMapping(value = "/data")
    @ApiOperation("查询主机信息")
    @ApiVersion(BaseConst.ApiVersion.V_4_0_0)
    @Router(name = "查询主机信息", code = "HOSTQ001")
    public HostData queryHostData() {
        return hostMonitorSnapshot.getSnapshot();
    }
}
