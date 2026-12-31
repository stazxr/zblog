package com.github.stazxr.zblog.monitor.controller;

import com.github.stazxr.zblog.monitor.domain.dto.query.CacheQueryDto;
import com.github.stazxr.zblog.monitor.service.CacheService;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.log.annotation.Log;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 缓存管理
 *
 * @author SunTao
 * @since 2026-02-10
 */
@RestController
@RequestMapping("/api/cache")
@Api(value = "CacheController", tags = { "缓存管理" })
public class CacheController {
    private final CacheService cacheService;

    public CacheController(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    /**
     * 查询缓存元数据及分类统计
     *
     * @param queryDto 缓存查询参数
     * @return 缓存元数据及分类统计
     */
    @GetMapping("/scan")
    @ApiOperation(value = "查询缓存元数据及分类统计")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询缓存元数据及分类统计", code = "CACHQ001")
    public Map<String, Object> scan(CacheQueryDto queryDto) {
        return cacheService.scan(queryDto);
    }

    /**
     * 查看缓存详情
     *
     * @return Value
     */
    @GetMapping("/value")
    @ApiOperation(value = "查看缓存详情")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看缓存详情", code = "CACHQ002")
    public Object value(@RequestParam String key) {
        return cacheService.detail(key);
    }

    /**
     * 删除缓存
     */
    @Log
    @PostMapping("/delete")
    @ApiOperation(value = "删除缓存")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "删除缓存", code = "CACHD001")
    public boolean delete(@RequestParam String key) {
        return cacheService.delete(key);
    }
}
