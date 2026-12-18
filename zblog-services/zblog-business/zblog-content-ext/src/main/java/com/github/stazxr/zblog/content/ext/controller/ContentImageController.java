package com.github.stazxr.zblog.content.ext.controller;

import com.github.stazxr.zblog.content.ext.domain.vo.ContentImageVo;
import com.github.stazxr.zblog.content.ext.service.ContentImageService;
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

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Api(tags = "随笔及相册")
public class ContentImageController {
    private final ContentImageService service;

    @PostMapping("/journal/upload")
    @ApiOperation("上传随笔相册图片")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "上传随笔相册图片", code = "JRNLA001", level = RouterLevel.PUBLIC)
    public ContentImageVo journalUpload(@RequestPart("file") MultipartFile file) throws IOException {
        return service.upload(file);
    }

    @GetMapping("/journal/image")
    @ApiOperation("查看随笔相册图片")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看随笔相册图片", code = "JRNLQ001", level = RouterLevel.PUBLIC)
    @IgnoreResult
    public void journalImage(@RequestParam("id") Long id, HttpServletResponse response) throws IOException {
        service.image(id, response);
    }
}
