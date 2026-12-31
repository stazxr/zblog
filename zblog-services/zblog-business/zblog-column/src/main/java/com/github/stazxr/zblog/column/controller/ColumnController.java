package com.github.stazxr.zblog.column.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.column.domain.dto.ColumnDto;
import com.github.stazxr.zblog.column.domain.dto.query.ColumnQueryDto;
import com.github.stazxr.zblog.column.domain.vo.ColumnVo;
import com.github.stazxr.zblog.column.service.ColumnService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.log.annotation.Log;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 专栏管理
 *
 * @author SunTao
 * @since 2026-12-16
 */
@RestController
@RequestMapping("/api/columns")
@Api(value = "ColumnController", tags = { "专栏管理" })
public class ColumnController {
    private final ColumnService columnService;

    public ColumnController(ColumnService columnService) {
        this.columnService = columnService;
    }

    /**
     * 分页查询专栏列表
     *
     * @param queryDto 查询参数
     * @return IPage<ColumnVo>
     */
    @GetMapping(value = "/pageColumnList")
    @ApiOperation(value = "分页查询专栏列表")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "分页查询专栏列表", code = "COLUQ001")
    public IPage<ColumnVo> queryColumnListByPage(ColumnQueryDto queryDto) {
        return columnService.queryColumnListByPage(queryDto);
    }

    /**
     * 查询专栏详情
     *
     * @param columnId 专栏id
     * @return ColumnVo
     */
    @GetMapping(value = "/queryColumnDetail")
    @ApiOperation(value = "查询专栏详情")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "columnId", value = "专栏id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询专栏详情", code = "COLUQ002")
    public ColumnVo queryColumnDetail(@RequestParam Long columnId) {
        return columnService.queryColumnDetail(columnId);
    }

    /**
     * 新增专栏
     *
     * @param columnDto 专栏信息
     */
    @Log
    @PostMapping(value = "/addColumn")
    @ApiOperation(value = "新增专栏")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "新增专栏", code = "COLUA001")
    public void addColumn(@RequestBody @Validated(Create.class) ColumnDto columnDto) {
        columnService.addColumn(columnDto);
    }

    /**
     * 编辑专栏
     *
     * @param columnDto 专栏信息
     */
    @Log
    @PostMapping(value = "/editColumn")
    @ApiOperation(value = "编辑专栏")
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "编辑专栏", code = "COLUU001")
    public void editColumn(@RequestBody @Validated(Update.class) ColumnDto columnDto) {
        columnService.editColumn(columnDto);
    }

    /**
     * 删除专栏
     *
     * @param columnId 专栏ID
     */
    @Log
    @PostMapping(value = "/deleteColumn")
    @ApiOperation(value = "删除专栏")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "columnId", value = "专栏id", required = true, dataTypeClass = Long.class)
    })
    @ApiVersion(value = BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "删除专栏", code = "COLUD001")
    public void deleteColumn(@RequestParam Long columnId) {
        columnService.deleteColumn(columnId);
    }
}
