package com.github.stazxr.zblog.content.ext.controller;

import com.github.stazxr.zblog.content.ext.domain.dto.AlbumDeleteDto;
import com.github.stazxr.zblog.content.ext.domain.dto.AlbumDto;
import com.github.stazxr.zblog.content.ext.domain.dto.AlbumPhotoDto;
import com.github.stazxr.zblog.content.ext.domain.vo.AlbumVo;
import com.github.stazxr.zblog.content.ext.service.AlbumService;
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

/** 相册管理 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Api(value = "AlbumController", tags = { "相册管理" })
public class AlbumController {
    private final AlbumService albumService;

    @GetMapping("/albums/list")
    @ApiOperation("查询相册列表")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查询相册列表", code = "ALBUQ001", level = RouterLevel.PUBLIC)
    public List<AlbumVo> queryAlbumList() {
        return albumService.queryAlbumList();
    }

    @Log
    @PostMapping("/albums/add")
    @ApiOperation("新增相册")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "新增相册", code = "ALBUA001", level = RouterLevel.PUBLIC)
    public AlbumVo addAlbum(@RequestBody @Validated(Create.class) AlbumDto dto) {
        return albumService.addAlbum(dto);
    }

    @Log
    @PostMapping("/albums/edit")
    @ApiOperation("编辑相册")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "编辑相册", code = "ALBUU001", level = RouterLevel.PUBLIC)
    public AlbumVo editAlbum(@RequestBody @Validated(Update.class) AlbumDto dto) {
        return albumService.editAlbum(dto);
    }

    @Log
    @PostMapping("/albums/delete")
    @ApiOperation("删除相册")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "删除相册", code = "ALBUD001", level = RouterLevel.PUBLIC)
    public void deleteAlbum(@RequestBody @Validated AlbumDeleteDto dto) {
        albumService.deleteAlbum(dto);
    }

    @GetMapping("/portal/albums")
    @ApiOperation("公开相册列表")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "公开相册列表", code = "ALBUP001", level = RouterLevel.OPEN)
    public List<AlbumVo> queryPublicAlbumList() {
        return albumService.queryPublicAlbumList();
    }

    @Log
    @PostMapping("/albums/photos")
    @ApiOperation("管理照片")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "管理照片", code = "ALBUU002", level = RouterLevel.PUBLIC)
    public void managePhotos(@RequestBody @Validated AlbumPhotoDto dto) {
        albumService.managePhotos(dto);
    }

    @Log
    @PostMapping("/albums/removePhotos")
    @ApiOperation("删除照片")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "删除照片", code = "ALBUD002", level = RouterLevel.PUBLIC)
    public void removePhotos(@RequestBody @Validated AlbumPhotoDto dto) {
        albumService.removePhotos(dto);
    }
}
