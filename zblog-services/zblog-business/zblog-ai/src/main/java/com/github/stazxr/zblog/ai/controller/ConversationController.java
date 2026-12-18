package com.github.stazxr.zblog.ai.controller;

import com.github.stazxr.zblog.ai.domain.vo.ConversationVo;
import com.github.stazxr.zblog.ai.domain.vo.UsageVo;
import java.util.List;
import com.github.stazxr.zblog.ai.domain.dto.MemoryDto;
import com.github.stazxr.zblog.ai.domain.dto.SessionDto;
import com.github.stazxr.zblog.ai.service.ConversationService;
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
import java.util.Collections;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
@Api(tags = "小隅会话管理")
public class ConversationController {
    private final ConversationService service;

    @IgnoreLog
    @GetMapping("/sessions")
    @ApiOperation("查询我的会话")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查询我的会话", code = "XIAOQ005", level = RouterLevel.PUBLIC)
    public List<ConversationVo> sessions() {
        return service.sessions();
    }

    @IgnoreLog
    @PostMapping("/turns")
    @ApiOperation("查看我的对话")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查看我的对话", code = "XIAOQ006", level = RouterLevel.PUBLIC)
    public List<ConversationVo> turns(@Valid @RequestBody SessionDto dto) {
        return service.turns(dto.getSessionId());
    }

    @IgnoreLog
    @PostMapping("/delete")
    @ApiOperation("删除我的会话")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "删除我的会话", code = "XIAOD001", level = RouterLevel.PUBLIC)
    public boolean delete(@Valid @RequestBody SessionDto dto) {
        return service.delete(dto.getSessionId());
    }

    @IgnoreLog
    @GetMapping("/memory")
    @ApiOperation("查看我的记忆")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "查看我的记忆", code = "XIAOQ007", level = RouterLevel.PUBLIC)
    public Map<String, String> memory() {
        return Collections.singletonMap("preference", service.memory());
    }

    @IgnoreLog
    @PostMapping("/remember")
    @ApiOperation("修改我的记忆")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "修改我的记忆", code = "XIAOU004", level = RouterLevel.PUBLIC)
    public boolean remember(@Valid @RequestBody MemoryDto dto) {
        return service.remember(dto.getPreference());
    }

    @IgnoreLog
    @GetMapping("/usage")
    @ApiOperation("查看小隅用量")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看小隅用量", code = "XIAOQ009", level = RouterLevel.PERM)
    public List<UsageVo> usage() {
        return service.usage();
    }
}
