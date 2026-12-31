package com.github.stazxr.zblog.file.mapper;

import com.github.stazxr.zblog.core.base.BaseMapper;
import com.github.stazxr.zblog.file.domain.entity.FileStorage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 物理文件数据层
 *
 * @author SunTao
 * @since 2026-01-02
 */
@Mapper
public interface FileStorageMapper extends BaseMapper<FileStorage> {
    /**
     * 根据 MD5 值查询物理文件存储信息
     *
     * @param fileMd5        文件MD5
     * @param fileUploadType 文件上传类型
     * @return FileStorage
     */
    FileStorage selectFileByMd5(@Param("fileMd5") String fileMd5, @Param("fileUploadType") int fileUploadType);
}
