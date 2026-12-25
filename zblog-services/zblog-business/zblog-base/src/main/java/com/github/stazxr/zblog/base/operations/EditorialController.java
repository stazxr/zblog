package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.base.domain.dto.PolicySaveDto;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Api(tags = "专栏及推荐")
public class EditorialController {
    private final EditorialService service;

    @GetMapping("/recommendations/detail")
    @ApiOperation("首页推荐配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "首页推荐配置", code = "RECOQ001", level = RouterLevel.PERM)
    public ObjectNode recommendationsDetail() {
        return service.position();
    }

    @PostMapping("/recommendations/save")
    @ApiOperation("保存首页推荐")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存首页推荐", code = "RECOU001", level = RouterLevel.PERM)
    public ObjectNode recommendationsSave(@RequestBody PolicySaveDto data) {
        return service.savePosition(Values.toObjectNode(data));
    }
}
