package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.node.ObjectNode;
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
@Api(tags = "内容统计")
public class RankingController {
    private final RankingService service;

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

    @GetMapping("/recommendations/candidates")
    @ApiOperation("推荐候选")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "推荐候选", code = "RECOQ002", level = RouterLevel.PERM)
    public List<ObjectNode> recommendationsCandidates(@RequestParam(defaultValue="all") String range, @RequestParam(required=false) String start, @RequestParam(required=false) String end) {
        return service.stats(range,start,end);
    }
}
