package com.github.stazxr.zblog.content.ext.service.impl;

import com.github.stazxr.zblog.base.operations.PolicyService;
import com.github.stazxr.zblog.content.ext.domain.dto.ContentImageDto;
import com.github.stazxr.zblog.content.ext.domain.entity.ContentImage;
import com.github.stazxr.zblog.content.ext.domain.error.ContentImageErrorCode;
import com.github.stazxr.zblog.content.ext.domain.vo.ContentImageVo;
import com.github.stazxr.zblog.content.ext.mapper.ContentImageMapper;
import com.github.stazxr.zblog.content.ext.service.ContentImageService;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.util.Arrays;

/**
 * 图片访问控制以当前可见的业务关联为准。
 */
@Service
@RequiredArgsConstructor
public class ContentImageServiceImpl implements ContentImageService {
    private static final String PREFIX = "/api/journal/image?id=";
    private final ContentImageMapper imageMapper;
    private final PolicyService policyService;

    @Override
    public Long lockOwnedImage(ContentImageDto image) {
        ThrowUtils.throwIf(image == null || image.getUrl() == null || !image.getUrl().startsWith(PREFIX)
                        || image.getName() == null || image.getName().trim().isEmpty() || image.getName().length() > 255,
                ContentImageErrorCode.EIMGSA001);
        String key = image.getUrl().substring(PREFIX.length());
        ThrowUtils.throwIf(!key.matches("[1-9][0-9]{0,18}") || key.length() == 19
                && key.compareTo(String.valueOf(Long.MAX_VALUE)) > 0, ContentImageErrorCode.EIMGSA001);
        return ThrowUtils.requireNonNull(imageMapper.lockImage(Long.valueOf(key), SecurityUtils.getLoginId()),
                ContentImageErrorCode.EIMGSA002);
    }

    @Override
    public void deleteUnreferenced(Long id) {
        imageMapper.deleteUnreferenced(id, SecurityUtils.getLoginId());
    }

    @Override
    public ContentImageVo upload(MultipartFile file) throws IOException {
        ThrowUtils.throwIf(file.isEmpty() || file.getSize() > 10485760, ContentImageErrorCode.EIMGSA001);
        policyService.checkUpload(file.getSize(), file.getSize());
        byte[] bytes = file.getBytes();
        String mime = URLConnection.guessContentTypeFromStream(new ByteArrayInputStream(bytes));
        if (bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            mime = "image/webp";
        }
        ThrowUtils.throwIf(!Arrays.asList("image/jpeg", "image/png", "image/gif", "image/webp").contains(mime),
                ContentImageErrorCode.EIMGSA001);
        ContentImage image = new ContentImage();
        image.setId(SequenceUtils.getId());
        image.setContent(bytes);
        image.setMime(mime);
        image.setCreateUser(SecurityUtils.getLoginId());
        imageMapper.insertImage(image);
        ContentImageVo result = new ContentImageVo();
        result.setUrl(PREFIX + image.getId());
        return result;
    }

    @Override
    public void image(Long id, HttpServletResponse response) throws IOException {
        Long owner = SecurityUtils.isAuthenticated() ? SecurityUtils.getLoginId() : null;
        ContentImage image = imageMapper.selectImage(id, owner);
        response.setHeader("Cache-Control", "private, no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");
        if (image == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType(image.getMime());
        response.getOutputStream().write(image.getContent());
    }
}
