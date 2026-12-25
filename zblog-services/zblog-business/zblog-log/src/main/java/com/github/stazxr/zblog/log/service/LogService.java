package com.github.stazxr.zblog.log.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.github.stazxr.zblog.log.domain.dto.LogQueryDto;
import com.github.stazxr.zblog.log.domain.entity.Log;
import com.github.stazxr.zblog.log.domain.vo.LogVo;
import com.github.stazxr.zblog.log.domain.vo.LogIncidentVo;
import com.github.stazxr.zblog.log.domain.vo.LogAuditVo;
import com.github.stazxr.zblog.log.domain.dto.LogAuditQueryDto;
import com.github.stazxr.zblog.log.domain.dto.LogIncidentDto;
import com.github.stazxr.zblog.log.domain.dto.LogRangeQueryDto;
import com.github.stazxr.zblog.log.domain.vo.LogDetailVo;
import com.github.stazxr.zblog.log.domain.vo.LogChangeVo;

import javax.servlet.http.HttpServletResponse;

/**
 * 日志业务层
 *
 * @author SunTao
 * @since 2021-05-16
 */
public interface LogService extends IService<Log> {
    /**
     * 分页查询日志列表
     *
     * @param queryDto 查询参数
     * @return IPage<LogVo>
     */
    IPage<LogVo> queryLogListByPage(LogQueryDto queryDto);

    /**
     * 导出日志列表
     *
     * @param queryDto 查询参数
     * @param response HttpServletResponse
     */
    void exportLogList(LogQueryDto queryDto, HttpServletResponse response);

    /**
     * 查询日志详情
     *
     * @param logId 日志序号
     * @param logType 日志类型
     * @return 请求、响应和异常详情
     */
    LogDetailVo queryLogExpDetail(Long logId, int logType);

    /**
     * 删除操作日志
     *
     * @param queryDto 查询参数
     */
    LogChangeVo deleteLog(LogQueryDto queryDto);

    /** @return 最近时间范围内的异常分组 */
    java.util.List<LogIncidentVo> incidents(LogRangeQueryDto queryDto);

    /** @return 当前异常状态的处理结果 */
    LogIncidentVo handleIncident(LogIncidentDto dto);

    /** @return 最近的配置变更记录 */
    java.util.List<LogAuditVo> audit(LogAuditQueryDto queryDto);
}
