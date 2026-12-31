package com.github.stazxr.zblog.portal.controller;

import org.springframework.web.bind.annotation.*;
import com.github.stazxr.zblog.file.api.ContentImageApi;
import com.github.stazxr.zblog.foundation.rest.IgnoreResult;
import javax.servlet.http.HttpServletResponse;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.core.base.BaseConst;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/** 门户图片访问 */
@RestController
@RequestMapping("/api/portal")
@Api(value = "PortalFileController", tags = { "门户文件" })
public class PortalFileController {
    private final ContentImageApi contentImageService;

    public PortalFileController(ContentImageApi contentImageService) {
        this.contentImageService = contentImageService;
    }

    /** 沿用随笔相册的文件关联、可见性和图片类型校验。 */
    @IgnoreResult
    @GetMapping("/image")
    @ApiOperation("读取随笔相册图片")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "读取随笔相册图片", code = "PORTQ014", level = RouterLevel.OPEN)
    public void image(@RequestParam Long id, HttpServletResponse response) throws java.io.IOException {
        contentImageService.image(id, response);
    }

}
