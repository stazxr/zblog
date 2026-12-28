package com.github.stazxr.zblog.foundation.file.handler.impl;

import com.github.stazxr.zblog.foundation.file.UploadContext;
import com.github.stazxr.zblog.foundation.file.UploadContextFactory;
import com.github.stazxr.zblog.foundation.file.autoconfigure.properties.FileProperties;
import com.github.stazxr.zblog.foundation.file.model.FileInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** 验证上传中断时不会留下半成品。 */
class LocalUploadTest {
    @Test
    void failedCopyPreservesOriginal(@TempDir Path directory) throws IOException {
        LocalFileHandler handler = new LocalFileHandler(new FileProperties.LocalConfig());
        Path path = directory.resolve("sub/image.jpg");
        FileInfo file = new FileInfo();
        file.setStorageLocation(path.toString());
        handler.uploadImpl(file, new ByteArrayInputStream(new byte[]{1, 2}));
        InputStream broken = new InputStream() {
            int remaining = 10;

            @Override
            public int read() throws IOException {
                if (--remaining < 0) {
                    throw new IOException("interrupted");
                }
                return 3;
            }
        };
        assertThrows(IOException.class, () -> handler.uploadImpl(file, broken));
        assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(path));
        try (Stream<Path> files = Files.list(path.getParent())) {
            assertEquals(1L, files.count());
        }
        handler.uploadImpl(file, new ByteArrayInputStream(new byte[]{4}));
        assertArrayEquals(new byte[]{4}, Files.readAllBytes(path));
    }

    @Test
    void uploadSizeUsesActualBytes() throws IOException {
        MockMultipartFile source = new MockMultipartFile("file", "a.jpg", "image/jpeg", new byte[]{1, 2}) {
            @Override
            public long getSize() {
                return 100;
            }
        };
        try (UploadContext context = UploadContextFactory.from(source, null)) {
            assertEquals(2, context.getSize());
        }
    }
}
