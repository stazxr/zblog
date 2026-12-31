package com.github.stazxr.zblog.recommend.controller;

import com.github.stazxr.zblog.recommend.service.EditorialService;

import com.github.stazxr.zblog.ranking.api.RankingApi;

import java.util.List;

import com.github.stazxr.zblog.policy.api.PolicyValues;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.policy.domain.dto.PolicySaveDto;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Api(tags = "首页推荐")
public class EditorialController {
    private final EditorialService service;
    private final RankingApi ranking;

    public EditorialController(EditorialService service,
            RankingApi ranking) {
        this.service = service;
        this.ranking = ranking;
    }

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
        return service.savePosition(PolicyValues.toObjectNode(data));
    }

    @GetMapping("/recommendations/candidates")
    @ApiOperation("推荐候选")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "推荐候选", code = "RECOQ002", level = RouterLevel.PERM)
    public List<ObjectNode> recommendationsCandidates(@RequestParam(defaultValue="all") String range, @RequestParam(required=false) String start, @RequestParam(required=false) String end) {
        return ranking.stats(range,start,end);
    }
}
