package com.github.stazxr.zblog.file.spi;

import java.util.Collection;

/** 由系统配置模块提供上传策略 */
public interface FileUploadPolicy {
    /** 校验上传开关及单文件和批量大小限制 */
    void checkUpload(long maxSize, long totalSize);

    /** 获取通用上传类型白名单 */
    Collection<String> allowedTypes();
}
