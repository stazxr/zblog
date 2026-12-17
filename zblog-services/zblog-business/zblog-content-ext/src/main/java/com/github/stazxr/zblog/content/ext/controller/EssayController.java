package com.github.stazxr.zblog.content.ext.controller;

import com.github.stazxr.zblog.content.ext.domain.dto.EssayDeleteDto;
import com.github.stazxr.zblog.content.ext.domain.dto.EssayDto;
import com.github.stazxr.zblog.content.ext.domain.vo.EssayVo;
import com.github.stazxr.zblog.content.ext.service.EssayService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.log.annotation.Log;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 随笔管理 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Api(value = "EssayController", tags = { "随笔管理" })
public class EssayController {
    private final EssayService essayService;

    @GetMapping("/essays/list")
    @ApiOperation("查询随笔列表")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询随笔列表", code = "ESSYQ001", level = RouterLevel.PUBLIC)
    public List<EssayVo> queryEssayList() {
        return essayService.queryEssayList();
    }

    @Log
    @PostMapping("/essays/add")
    @ApiOperation("新增随笔")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "新增随笔", code = "ESSYA001", level = RouterLevel.PUBLIC)
    public EssayVo addEssay(@RequestBody @Validated(Create.class) EssayDto dto) {
        return essayService.addEssay(dto);
    }

    @Log
    @PostMapping("/essays/edit")
    @ApiOperation("编辑随笔")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "编辑随笔", code = "ESSYU001", level = RouterLevel.PUBLIC)
    public EssayVo editEssay(@RequestBody @Validated(Update.class) EssayDto dto) {
        return essayService.editEssay(dto);
    }

    @Log
    @PostMapping("/essays/delete")
    @ApiOperation("删除随笔")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "删除随笔", code = "ESSYD001", level = RouterLevel.PUBLIC)
    public void deleteEssay(@RequestBody @Validated EssayDeleteDto dto) {
        essayService.deleteEssay(dto);
    }

    @GetMapping("/portal/essays")
    @ApiOperation("公开随笔列表")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "公开随笔列表", code = "ESSYP001", level = RouterLevel.OPEN)
    public List<EssayVo> queryPublicEssayList() {
        return essayService.queryPublicEssayList();
    }
}
