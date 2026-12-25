package com.github.stazxr.zblog.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.stazxr.zblog.log.domain.vo.LogTraceVo;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

import com.github.stazxr.zblog.log.domain.entity.LogChange;

/** 业务变更审计数据访问。 */
public interface LogChangeMapper extends BaseMapper<LogChange> {

    /** 查询关联流水事件 */
    List<LogTraceVo> selectTrace(@Param("traceId") String traceId);

    /** 记录配置差异 */
    int saveSettingChange(@Param("trace") String trace,
            @Param("module") String module,
            @Param("editor") String editor,
            @Param("field") String field,
            @Param("before") String before,
            @Param("after") String after);

    /** 锁定审计对象并读取快照 */
    Map<String,Object> userSnapshot(@Param("id") Long id);

    /** 锁定审计对象并读取快照 */
    Map<String,Object> permissionSnapshot(@Param("id") Long id);

    /** 锁定审计对象并读取快照 */
    Map<String,Object> roleSnapshot(@Param("id") Long id);

    /** 读取审计关联编号 */
    List<Long> rolesByUser(@Param("id") Long id);

    /** 读取审计关联编号 */
    List<Long> permissionsByRole(@Param("id") Long id);

    /** 读取审计关联编号 */
    List<Long> usersByRole(@Param("id") Long id);

    /** 批量写入审计明细 */
    int saveChanges(@Param("rows") List<LogChange> rows);
}
