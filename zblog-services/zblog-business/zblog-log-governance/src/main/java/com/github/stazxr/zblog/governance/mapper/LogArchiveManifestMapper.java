package com.github.stazxr.zblog.governance.mapper;

import com.github.stazxr.zblog.core.base.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import com.github.stazxr.zblog.governance.domain.entity.LogArchiveManifest;

/** 归档文件校验与私有对象备份状态数据访问。 */
public interface LogArchiveManifestMapper extends BaseMapper<LogArchiveManifest> {

    /** 查询本节点文件状态。 */
    List<LogArchiveManifest> localFiles(@Param("node") String node);

    /** 查询已同步的归档文件。 */
    List<LogArchiveManifest> remoteFiles();

    /** 查询已同步文件的节点和摘要。 */
    LogArchiveManifest remoteFile(@Param("name") String name);

    /** 查询本节点文件摘要。 */
    String localDigest(@Param("name") String name, @Param("node") String node);

    /** 记录异地同步结果。 */
    int setRemoteState(@Param("name") String name, @Param("state") String state);

    /** 登记归档文件及摘要。 */
    int registerFile(@Param("name") String name, @Param("hash") String hash, @Param("node") String node);
}
