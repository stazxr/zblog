package com.github.stazxr.zblog.ai.controller;

import com.github.stazxr.zblog.ai.domain.dto.AssistantPolicyDto.*;
import com.github.stazxr.zblog.ai.domain.dto.SessionDto;
import com.github.stazxr.zblog.ai.domain.vo.AssistantAdminVo.*;
import com.github.stazxr.zblog.ai.service.AssistantAdminService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai/admin")
@Api(tags = "智能助手管理")
public class AssistantAdminController {
    private final AssistantAdminService service;

    /** 未登录的门户访客仅可读取助手外观开关。 */
    @GetMapping("/display")
    @ApiOperation("读取小隅显示设置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "读取小隅显示设置", code = "XIAOQ016", level = RouterLevel.OPEN)
    public AssistantDisplayVo display() {
        return new AssistantDisplayVo(service.read(Persona.class));
    }

    @GetMapping("/overview")
    @ApiOperation("助手概览")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "助手概览", code = "XIAOQ010", level = RouterLevel.PERM)
    public Overview overview() {
        return service.overview();
    }

    @GetMapping("/sessions")
    @ApiOperation("会话管理")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "会话管理", code = "XIAOQ013", level = RouterLevel.PERM)
    public List<Session> sessions(@RequestParam("page") int page) {
        return service.sessions(page);
    }

    @PostMapping("/delete")
    @ApiOperation("删除会话")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "删除会话", code = "XIAOD002", level = RouterLevel.PERM)
    public boolean deleteSession(@Valid @RequestBody SessionDto dto) {
        return service.delete(dto.getSessionId());
    }

    @GetMapping("/persona")
    @ApiOperation("查看角色配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看角色配置", code = "XIAOQ011", level = RouterLevel.PERM)
    public Policy<Persona> persona() {
        return new Policy<>(service.read(Persona.class));
    }

    @PostMapping("/persona/save")
    @ApiOperation("保存角色配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存角色配置", code = "XIAOU011", level = RouterLevel.PERM)
    public Policy<Persona> savePersona(@Valid @RequestBody Persona dto) {
        return service.save(dto);
    }

    @GetMapping("/generation")
    @ApiOperation("查看模型参数")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看模型参数", code = "XIAOQ015", level = RouterLevel.PERM)
    public Policy<Generation> generation() {
        return new Policy<>(service.read(Generation.class));
    }

    @PostMapping("/generation/save")
    @ApiOperation("保存模型参数")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存模型参数", code = "XIAOU015", level = RouterLevel.PERM)
    public Policy<Generation> saveGeneration(@Valid @RequestBody Generation dto) {
        return service.save(dto);
    }

    @GetMapping("/knowledge")
    @ApiOperation("查看知识库配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看知识库配置", code = "XIAOQ012", level = RouterLevel.PERM)
    public Policy<Knowledge> knowledge() {
        return new Policy<>(service.read(Knowledge.class));
    }

    @PostMapping("/knowledge/save")
    @ApiOperation("保存知识库配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存知识库配置", code = "XIAOU012", level = RouterLevel.PERM)
    public Policy<Knowledge> saveKnowledge(@Valid @RequestBody Knowledge dto) {
        return service.save(dto);
    }

    @GetMapping("/safety")
    @ApiOperation("查看安全策略")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看安全策略", code = "XIAOQ014", level = RouterLevel.PERM)
    public Policy<Safety> safety() {
        return new Policy<>(service.read(Safety.class));
    }

    @PostMapping("/safety/save")
    @ApiOperation("保存安全策略")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存安全策略", code = "XIAOU014", level = RouterLevel.PERM)
    public Policy<Safety> saveSafety(@Valid @RequestBody Safety dto) {
        return service.save(dto);
    }
}
