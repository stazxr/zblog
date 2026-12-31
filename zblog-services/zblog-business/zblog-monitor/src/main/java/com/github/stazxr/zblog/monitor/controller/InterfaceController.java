package com.github.stazxr.zblog.monitor.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.monitor.domain.dto.query.InterfaceQueryDto;
import com.github.stazxr.zblog.monitor.domain.vo.InterfaceVo;
import com.github.stazxr.zblog.monitor.service.InterfaceService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.log.annotation.Log;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

/**
 * 接口管理
 *
 * @author SunTao
 * @since 2025-11-01
 */
@RestController
@RequestMapping("/api/interfaces")
@Api(value = "InterfaceController", tags = { "接口管理" })
public class InterfaceController {
    private final InterfaceService interfaceService;

    public InterfaceController(InterfaceService interfaceService) {
        this.interfaceService = interfaceService;
    }

    /**
     * 分页查询接口列表
     *
     * @param queryDto 查询参数
     * @return IPage<InterfaceVo>
     */
    @GetMapping(value = "/pageList")
    @ApiOperation(value = "分页查询接口列表")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "分页查询接口列表", code = "INTEQ001")
    public IPage<InterfaceVo> pageList(InterfaceQueryDto queryDto) {
        return interfaceService.queryInterfaceListByPage(queryDto);
    }

    /**
     * 导出接口列表
     *
     * @param queryDto 查询参数
     * @param response Response
     */
    @Log
    @GetMapping("/exportInterface")
    @ApiOperation(value = "导出接口列表")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "导出接口列表", code = "INTEE001")
    @RateLimit(count = 1, time = 10, message = "系统繁忙，请10秒后再试")
    public void exportInterface(InterfaceQueryDto queryDto, HttpServletResponse response) {
        interfaceService.exportInterface(queryDto, response);
    }
}
