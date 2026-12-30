package com.github.stazxr.zblog.ops.controller;

import com.github.stazxr.zblog.ops.domain.dto.CenterDto;
import com.github.stazxr.zblog.ops.domain.vo.CenterVo.*;
import java.util.List;
import com.github.stazxr.zblog.ops.service.CenterService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/center")
@Api(tags = "任务、文件资源与SEO")
public class CenterController {
    private final CenterService service;

    @GetMapping("/jobs")
    @ApiOperation("任务管理中心")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "任务管理中心", code = "TASKQ001", level = RouterLevel.PERM)
    public List<Entry> jobs(@Valid CenterDto query) {
        return service.jobs(query);
    }

    @GetMapping("/assets")
    @ApiOperation("文件资源管理")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "文件资源管理", code = "RESMQ001", level = RouterLevel.PERM)
    public Resources assets(@Valid CenterDto query) {
        return service.assets(query);
    }

    @GetMapping("/seo")
    @ApiOperation("SEO 管理中心")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "SEO 管理中心", code = "SEOMQ001", level = RouterLevel.PERM)
    public List<Seo> seo(@Valid CenterDto query) {
        return service.seo(query);
    }

    @PostMapping("/retry")
    @ApiOperation("重试任务")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "重试任务", code = "TASKU001", level = RouterLevel.PERM)
    public boolean retry(@Valid @RequestBody CenterDto query) {
        return service.retry(query);
    }

    @PostMapping("/inspect")
    @ApiOperation("文件检查")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "文件检查", code = "RESMU001", level = RouterLevel.PERM)
    public boolean inspect(@Valid @RequestBody CenterDto query) {
        return service.inspect(query);
    }

    @PostMapping("/trash")
    @ApiOperation("回收资源")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "回收资源", code = "RESMD001", level = RouterLevel.PERM)
    public boolean trash(@Valid @RequestBody CenterDto query) {
        return service.trash(query);
    }

    @PostMapping("/restore")
    @ApiOperation("恢复资源")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "恢复资源", code = "RESMU002", level = RouterLevel.PERM)
    public boolean restore(@Valid @RequestBody CenterDto query) {
        return service.restore(query);
    }

    @PostMapping("/purge")
    @ApiOperation("彻底删除资源")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "彻底删除资源", code = "RESMD002", level = RouterLevel.PERM)
    public boolean purge(@Valid @RequestBody CenterDto query) {
        return service.purge(query);
    }

    @PostMapping("/meta")
    @ApiOperation("保存文章 SEO")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存文章 SEO", code = "SEOMU001", level = RouterLevel.PERM)
    public boolean meta(@Valid @RequestBody CenterDto query) {
        return service.meta(query);
    }

    @GetMapping("/library")
    @ApiOperation("我的素材")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "我的素材", code = "RESMQ002", level = RouterLevel.PERM)
    public List<Asset> library(@Valid CenterDto query) {
        return service.library(query);
    }

    @GetMapping("/logs")
    @ApiOperation("清理记录")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "清理记录", code = "RESMQ003", level = RouterLevel.PERM)
    public List<Entry> logs(@Valid CenterDto query) {
        return service.logs(query);
    }

    @GetMapping("/refs")
    @ApiOperation("资源引用")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "资源引用", code = "RESMQ004", level = RouterLevel.PERM)
    public List<Entry> refs(@Valid CenterDto query) {
        return service.refs(query);
    }
}
