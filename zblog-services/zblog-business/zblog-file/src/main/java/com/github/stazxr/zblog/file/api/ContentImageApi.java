package com.github.stazxr.zblog.file.api;

import com.github.stazxr.zblog.file.api.model.ContentImageDto;
import com.github.stazxr.zblog.file.api.model.ContentImageVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 随笔与相册的图片存取 */
public interface ContentImageApi {
    ContentImageVo upload(MultipartFile file) throws IOException;

    void image(Long id, HttpServletResponse response) throws IOException;

    Long lockOwnedImage(ContentImageDto image);

    void bind(Long fileId, Long businessId, int type);

    void unlink(Long businessId, int type);

    int ESSAY = 17;
    int PHOTO = 18;
}
