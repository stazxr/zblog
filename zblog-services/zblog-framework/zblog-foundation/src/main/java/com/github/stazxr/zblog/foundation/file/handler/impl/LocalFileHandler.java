package com.github.stazxr.zblog.foundation.file.handler.impl;

import com.github.stazxr.zblog.foundation.file.FileErrorCode;
import com.github.stazxr.zblog.foundation.file.FileException;
import com.github.stazxr.zblog.foundation.file.autoconfigure.properties.FileProperties;
import com.github.stazxr.zblog.foundation.file.handler.AbstractFileHandler;
import com.github.stazxr.zblog.foundation.file.handler.FileHandlerEnum;
import com.github.stazxr.zblog.foundation.file.model.FileInfo;

import java.io.*;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 本地文件存储
 *
 * @author SunTao
 * @since 2022-07-27
 */
public class LocalFileHandler extends AbstractFileHandler {
    public LocalFileHandler(FileProperties.LocalConfig config) {
        super(config.getFileAccessUrl(), config.getStoragePathPrefix());
    }

    /**
     * 下载文件。
     *
     * @param fileInfo 文件元数据
     * @param inputStream 文件输入流，模板方法已关闭流，实现不应该做关闭操作
     * @throws IOException IO 异常
     */
    @Override
    protected void uploadImpl(FileInfo fileInfo, InputStream inputStream) throws IOException {
        // 获取文件信息，并创建目录
        String storageLocation = fileInfo.getStorageLocation();
        File dest = new File(storageLocation).getCanonicalFile();
        Path directory = Files.createDirectories(dest.toPath().getParent());
        // 在同一目录写完后再发布，避免读取到半个文件。
        Path staged = Files.createTempFile(directory, ".upload-", ".tmp");
        try {
            Files.copy(inputStream, staged, StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(staged, dest.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(staged, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException failure) {
            try {
                Files.deleteIfExists(staged);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    /**
     * 删除文件。
     *
     * @param storageLocation 文件存储系统中的唯一标识路径
     * @throws IOException IO 异常
     */
    @Override
    protected void deleteImpl(String storageLocation) throws IOException {
        Files.deleteIfExists(Paths.get(storageLocation));
    }

    /**
     * 获取文件输入流。
     *
     * @param storageLocation 文件在存储系统中的唯一定位标识
     * @return 文件输入流
     */
    @Override
    public InputStream getFileStream(String storageLocation) {
        try {
            Path path = Paths.get(storageLocation);
            if (!Files.exists(path)) {
                throw new FileNotFoundException(storageLocation);
            }
            return Files.newInputStream(path);
        } catch (Exception e) {
            throw new FileException(FileErrorCode.SFILEA004, e);
        }
    }

    /**
     * 获取文件上传类型。
     *
     * @return 上传类型
     */
    @Override
    public FileHandlerEnum getFileUploadType() {
        return FileHandlerEnum.LOCAL;
    }
}
