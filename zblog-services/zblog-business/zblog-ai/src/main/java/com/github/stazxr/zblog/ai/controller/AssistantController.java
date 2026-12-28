package com.github.stazxr.zblog.ai.controller;

import com.github.stazxr.zblog.ai.domain.dto.AskDto;
import com.github.stazxr.zblog.ai.domain.vo.AnswerVo;
import com.github.stazxr.zblog.ai.service.AssistantService;
import com.github.stazxr.zblog.ai.service.KnowledgeService;
import com.github.stazxr.zblog.ai.domain.vo.SourceVo;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@Api(tags = "小隅站内助手")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class AssistantController {
    private final AssistantService assistantService;
    private final KnowledgeService knowledgeService;

    @GetMapping("/article")
    @ApiOperation("读取公开文章来源")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "读取公开文章来源", code = "XIAOQ004", level = RouterLevel.OPEN)
    @RateLimit(count = 30, time = 60, enableApi = false, enableIp = true)
    public SourceVo article(@RequestParam("id") String id) {
        return knowledgeService.article(id);
    }

    @PostMapping("/ask")
    @ApiOperation("向小隅提问")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "向小隅提问", code = "XIAOQ001", level = RouterLevel.OPEN)
    @RateLimit(count = 20, time = 60, enableApi = false, enableIp = true)
    public AnswerVo ask(@Valid @RequestBody AskDto dto) {
        return assistantService.ask(dto);
    }
}
