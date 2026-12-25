package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.base.domain.dto.PolicySaveDto;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.rest.IgnoreResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Api(tags = "后台及系统配置")
public class PolicyController {
    private final PolicyService service;

    @GetMapping("/adminConfig/detail")
    @ApiOperation("查看后台配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看后台配置", code = "WEBCQ002", level = RouterLevel.PERM)
    public ObjectNode adminConfigDetail() {
        return service.read("admin");
    }

    @PostMapping("/adminConfig/save")
    @ApiOperation("保存后台配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存后台配置", code = "WEBCU002", level = RouterLevel.PERM)
    public ObjectNode adminConfigSave(@RequestBody PolicySaveDto data) {
        return service.saveAdmin(Values.toObjectNode(data));
    }

    @GetMapping("/systemConfig/detail")
    @ApiOperation("查看系统配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看系统配置", code = "WEBCQ003", level = RouterLevel.PERM)
    public ObjectNode systemConfigDetail() {
        return service.detail();
    }

    @PostMapping("/systemConfig/save")
    @ApiOperation("保存系统配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存系统配置", code = "WEBCU003", level = RouterLevel.PERM)
    public ObjectNode systemConfigSave(@RequestBody PolicySaveDto data) {
        return service.saveSystem(Values.toObjectNode(data));
    }

    @GetMapping("/portal/policy")
    @ApiOperation("站点开放策略")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "站点开放策略", code = "SITEQ091", level = RouterLevel.OPEN)
    public ObjectNode publicPolicy() {
        return service.detail().retain("registration","maintenance","notice","passwordMinLength");
    }
}
