package com.github.stazxr.zblog.ops.controller;

import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.file.autoconfigure.properties.FileProperties;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.ops.mapper.CenterMapper;
import com.github.stazxr.zblog.log.annotation.IgnoreLog;
import io.swagger.annotations.ApiOperation;
import org.springframework.core.io.FileSystemResource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.resource.ResourceHttpRequestHandler;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.Collections;

@RestController
@RequestMapping("/api/center")
public class EditorMediaController {
    private final CenterMapper db;
    private final ResourceHttpRequestHandler media = new ResourceHttpRequestHandler();

    public EditorMediaController(CenterMapper db, FileProperties config, ServletContext context) throws Exception {
        this.db = db;
        String root = config.getLocal().getStoragePathPrefix();
        media.setServletContext(context);
        media.setLocations(Collections.singletonList(new FileSystemResource(new File(root).getCanonicalPath() + File.separator)));
        media.afterPropertiesSet();
    }

    @GetMapping("/media")
    @ApiOperation("编辑器本地媒体预览")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "编辑器本地媒体预览", code = "MEDIQ001", level = RouterLevel.PUBLIC)
    @IgnoreLog
    public void preview(@RequestParam("path") String path, HttpServletRequest request,
                        HttpServletResponse response) throws Exception {
        response.setHeader("Cache-Control", "private, no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Content-Security-Policy", "default-src 'none'; sandbox");
        if (path.length() > 500 || path.startsWith("/") || path.contains("..") || path.contains("\\")
                || !path.matches("(?i)[a-z0-9_./-]+[.](jpg|jpeg|gif|png|webp|mp4|webm)")
                || !SecurityUtils.isAuthenticated() || db.visible(path, SecurityUtils.getLoginId()) != 1) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE, path);
        media.handleRequest(request, response);
    }
}
