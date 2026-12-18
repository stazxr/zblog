package com.github.stazxr.zblog.ai.controller;

import com.github.stazxr.zblog.ai.domain.dto.AiConfigDto;
import com.github.stazxr.zblog.ai.domain.vo.AiConfigVo;
import com.github.stazxr.zblog.ai.service.AiConfigService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.log.annotation.IgnoreLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@Api(tags = "小隅 AI 配置")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai/config")
public class AiConfigController {
    private final AiConfigService service;

    @GetMapping("/detail")
    @ApiOperation("查看小隅 AI 配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看小隅 AI 配置", code = "XIAOQ003", level = RouterLevel.PERM)
    public AiConfigVo detail() {
        return service.detail();
    }

    @IgnoreLog
    @PostMapping("/save")
    @ApiOperation("保存小隅 AI 配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存小隅 AI 配置", code = "XIAOU003", level = RouterLevel.PERM)
    public AiConfigVo save(@Valid @RequestBody AiConfigDto dto) {
        return service.save(dto);
    }
}
