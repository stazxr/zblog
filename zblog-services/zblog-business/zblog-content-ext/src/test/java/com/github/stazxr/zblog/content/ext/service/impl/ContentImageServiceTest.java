package com.github.stazxr.zblog.content.ext.service.impl;

import com.github.stazxr.zblog.base.mapper.FileRelationMapper;
import com.github.stazxr.zblog.base.service.FileService;
import com.github.stazxr.zblog.content.ext.mapper.ContentImageMapper;
import com.github.stazxr.zblog.foundation.exception.ServiceException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContentImageServiceTest {
    private final FileService files = mock(FileService.class);
    private final ContentImageMapper images = mock(ContentImageMapper.class);
    private final ContentImageServiceImpl service = new ContentImageServiceImpl(images, files, mock(FileRelationMapper.class));

    @Test
    void rejectsEmptyOrMislabeledFilesBeforeStorage() {
        for (byte[] data : new byte[][]{new byte[0], {1, 2, 3}, {'G','I','F','8','9','a'}}) {
            MockMultipartFile file = new MockMultipartFile("file", "pic.png", "image/png", data);
            assertEquals("EIMGSA001", assertThrows(ServiceException.class, () -> service.upload(file)).getCode());
        }
        verifyNoInteractions(files);
    }

    @Test
    void unavailableImageDoesNotReadStorage() throws IOException {
        MockHttpServletResponse response = new MockHttpServletResponse();
        service.image(42L, response);
        assertEquals(404, response.getStatus());
        assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
        assertEquals("private, no-store", response.getHeader("Cache-Control"));
        verifyNoInteractions(files);
    }
}
