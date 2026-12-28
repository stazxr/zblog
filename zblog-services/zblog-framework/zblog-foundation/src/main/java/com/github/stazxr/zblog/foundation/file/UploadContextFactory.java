package com.github.stazxr.zblog.foundation.file;

import com.github.stazxr.zblog.foundation.encryption.util.Md5Utils;
import com.github.stazxr.zblog.foundation.file.path.FilePathContext;
import com.github.stazxr.zblog.util.io.FileUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * UploadContext 工厂类。
 *
 * <p>
 * 负责将 {@link MultipartFile} 一次性读取为一个稳定的上传上下文 {@link UploadContext}，
 * 作为后续上传、秒传、持久化的唯一数据载体
 * </p>
 *
 * <p>
 * 注意：
 * <ul>
 *   <li>MD5 只在此处计算一次，后续流程不得重复计算</li>
 *   <li>调用方必须在使用完成后调用 {@link UploadContext#close()}，以释放临时文件资源。</li>
 * </ul>
 * </p>
 *
 * @author SunTao
 * @since 2026-01-11
 */
public final class UploadContextFactory {
    public static UploadContext from(MultipartFile multipartFile, FilePathContext pathContext) {
        return from(multipartFile, pathContext, null);
    }

    /**
     * 暂存上传文件并在复制过程中计算 MD5 摘要。
     *
     * @param multipartFile 上传文件
     * @param pathContext 文件路径上下文
     * @param directory 暂存目录，为 null 时使用系统临时目录
     * @return 上传上下文，使用完成后由调用方关闭
     * @throws IllegalStateException 创建上传上下文失败
     */
    static UploadContext from(MultipartFile multipartFile, FilePathContext pathContext, Path directory) {
        Path tempFile = null;
        try {
            tempFile = directory == null ?
                Files.createTempFile("zblog-upload-", ".tmp") :
                Files.createTempFile(directory, "zblog-upload-", ".tmp");

            String md5Hex;
            try (InputStream in = multipartFile.getInputStream(); OutputStream out = Files.newOutputStream(tempFile)) {
                md5Hex = Md5Utils.copyAndDigest(in, out);
            }

            String originalFilename = multipartFile.getOriginalFilename();
            String suffix = FileUtils.getExtensionName(originalFilename);

            return new UploadContext(md5Hex, Files.size(tempFile), tempFile,
                originalFilename, multipartFile.getContentType(), suffix, pathContext);
        } catch (Exception e) {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (Exception cleanupFailure) {
                    e.addSuppressed(cleanupFailure);
                }
            }
            throw new IllegalStateException("Create UploadContext failed", e);
        }
    }

    private UploadContextFactory() {
    }
}
