package com.github.stazxr.zblog.foundation.file;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 验证上传摘要与暂存文件的生命周期。 */
class UploadContextFactoryTest {
    @Test
    void sourceFailureLeavesNoTemporaryFiles(@TempDir Path directory) throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        IOException failure = new IOException("unavailable");
        when(file.getInputStream()).thenThrow(failure);
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> UploadContextFactory.from(file, null, directory));
        assertSame(failure, thrown.getCause());
        try (Stream<Path> files = Files.list(directory)) {
            assertEquals(0, files.count());
        }
    }

    @Test
    void stagesAndHashesWithOneSourceStream(@TempDir Path directory) throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        byte[] data = {97, 98, 99};
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(data));
        when(file.getOriginalFilename()).thenReturn("example.txt");
        try (UploadContext context = UploadContextFactory.from(file, null, directory);
             InputStream staged = context.openStream()) {
            assertEquals("900150983cd24fb0d6963f7d28e17f72", context.getMd5());
            assertEquals(data.length, context.getSize());
            assertArrayEquals(data, org.springframework.util.StreamUtils.copyToByteArray(staged));
        }
        verify(file).getInputStream();
        try (Stream<Path> files = Files.list(directory)) {
            assertEquals(0, files.count());
        }
    }
}
