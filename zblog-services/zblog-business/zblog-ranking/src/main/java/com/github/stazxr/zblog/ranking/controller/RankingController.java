package com.github.stazxr.zblog.ranking.controller;

import com.github.stazxr.zblog.ranking.api.RankingApi;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@Api(tags = "内容统计")
public class RankingController {
    private final RankingApi service;

    public RankingController(RankingApi service) {
        this.service = service;
    }

    @GetMapping("/analytics/articleStats")
    @ApiOperation("热门文章")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "热门文章", code = "HARTQ001", level = RouterLevel.PERM)
    public List<ObjectNode> analyticsArticleStats(@RequestParam(defaultValue="all") String range, @RequestParam(required=false) String start, @RequestParam(required=false) String end) {
        return service.stats(range,start,end);
    }

    @GetMapping("/analytics/categoryStats")
    @ApiOperation("热门分类")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "热门分类", code = "HCATQ001", level = RouterLevel.PERM)
    public List<ObjectNode> analyticsCategoryStats(@RequestParam(defaultValue="all") String range, @RequestParam(required=false) String start, @RequestParam(required=false) String end) {
        return service.stats(range,start,end);
    }
}
