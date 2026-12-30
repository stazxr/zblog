package com.github.stazxr.zblog.ops.mapper;

import com.github.stazxr.zblog.ops.domain.dto.OpsDto;
import com.github.stazxr.zblog.ops.domain.vo.OpsVo.*;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface OpsMapper {
    List<Block> blocks();
    void block(@Param("ip") String ip, @Param("dto") OpsDto.Block dto, @Param("uid") long uid);
    int unblock(@Param("ip") String ip);
    Rule rule();
    void initRule(@Param("uid") long uid);
    int updateRule(@Param("dto") OpsDto.Rule dto, @Param("uid") long uid);
    List<Backup> backups();
    Backup find(@Param("id") String id);
    void create(@Param("id") String id, @Param("filename") String filename, @Param("uid") long uid);
    void finish(@Param("id") String id, @Param("status") String status, @Param("detail") String detail,
                @Param("bytes") long bytes, @Param("hash") String hash);
    void expireBackups();
    String databaseName();
    String sample(@Param("type") int type);
    int ping();
}
