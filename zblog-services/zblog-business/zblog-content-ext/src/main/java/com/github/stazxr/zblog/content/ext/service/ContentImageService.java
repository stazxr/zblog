package com.github.stazxr.zblog.content.ext.service;

import com.github.stazxr.zblog.content.ext.domain.dto.ContentImageDto;
import com.github.stazxr.zblog.content.ext.domain.vo.ContentImageVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 随笔与相册的图片存取 */
public interface ContentImageService {
    ContentImageVo upload(MultipartFile file) throws IOException;

    void image(Long id, HttpServletResponse response) throws IOException;

    Long lockOwnedImage(ContentImageDto image);

    void deleteUnreferenced(Long id);
}
