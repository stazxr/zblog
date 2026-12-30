package com.github.stazxr.zblog.ops.mapper;

import com.github.stazxr.zblog.ops.domain.dto.CenterDto;
import com.github.stazxr.zblog.ops.domain.vo.CenterVo.*;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface CenterMapper {
    int visible(@Param("path") String path,@Param("uid") Long uid);
    int online(CenterDto q);
    List<Long> candidates();
    int forget(@Param("id") long id);
    int reconcile();
    Long failedSample(@Param("id") long id);
    List<Asset> assets(CenterDto q);
    Stats stats();
    List<Entry> refs(@Param("id") long id);
    Long lockFile(@Param("id") long id);
    int trash(@Param("id") long id);
    int restore(@Param("id") long id);
    Long expired(@Param("id") long id);
    int inspect(@Param("id") long id,@Param("health") String health);
    int log(@Param("kind") String kind,@Param("id") long id,@Param("result") String result,@Param("detail") String detail,@Param("uid") long uid);
    List<Entry> logs(CenterDto q);
    List<Entry> jobs(CenterDto q);
    List<Long> due();
    Job claim(@Param("id") long id);
    int done(@Param("id") long id);
    int fail(@Param("id") long id);
    int retry(@Param("id") long id);
    List<Seo> seo(CenterDto q);
    int meta(CenterDto q);
}
