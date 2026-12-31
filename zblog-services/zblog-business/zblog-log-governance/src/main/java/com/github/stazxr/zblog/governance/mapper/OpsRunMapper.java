package com.github.stazxr.zblog.governance.mapper;

import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Param;

import com.github.stazxr.zblog.governance.domain.entity.OpsRun;

/** 任务执行与资源操作记录表数据访问。 */
public interface OpsRunMapper extends BaseMapper<OpsRun> {

    /** 统计窗口内归档失败次数。 */
    long countArchiveFailures(@Param("minutes") int minutes);

    /** 记录日志维护结果。 */
    int recordMaintenance(@Param("result") String result, @Param("detail") String detail);
}
