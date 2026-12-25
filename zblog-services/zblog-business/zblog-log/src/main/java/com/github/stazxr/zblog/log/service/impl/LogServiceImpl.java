package com.github.stazxr.zblog.log.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.log.domain.dto.LogQueryDto;
import com.github.stazxr.zblog.log.domain.entity.Log;
import com.github.stazxr.zblog.log.domain.enums.LogType;
import com.github.stazxr.zblog.log.domain.vo.LogVo;
import com.github.stazxr.zblog.log.domain.vo.LogIncidentVo;
import com.github.stazxr.zblog.log.domain.vo.LogAuditVo;
import com.github.stazxr.zblog.log.domain.dto.LogAuditQueryDto;
import com.github.stazxr.zblog.log.domain.dto.LogIncidentDto;
import com.github.stazxr.zblog.log.domain.dto.LogRangeQueryDto;
import com.github.stazxr.zblog.log.domain.vo.LogDetailVo;
import com.github.stazxr.zblog.log.domain.vo.LogChangeVo;
import com.github.stazxr.zblog.log.mapper.LogMapper;
import com.github.stazxr.zblog.log.service.LogService;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.log.util.LogExcelWriter;
import com.github.stazxr.zblog.log.autoconfigure.properties.LogProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * 日志业务实现层
 *
 * @author SunTao
 * @since 2021-05-16
 */
@Slf4j
@Service
public class LogServiceImpl extends ServiceImpl<LogMapper, Log> implements LogService {
    private final com.github.stazxr.zblog.log.service.LogArchiver archiver;
    private final LogMapper logMapper;
    private final LogProperties properties;

    /**
     * @param logMapper 日志查询
     * @param properties 动态采集策略
     */
    public LogServiceImpl(LogMapper logMapper, LogProperties properties, com.github.stazxr.zblog.log.service.LogArchiver archiver) {
        this.archiver = archiver;
        this.logMapper = logMapper;
        this.properties = properties;
    }

    /**
     * 分页查询日志列表
     *
     * @param queryDto 查询参数
     * @return IPage<LogVo>
     */
    @Override
    public IPage<LogVo> queryLogListByPage(LogQueryDto queryDto) {
        // 参数检查
        queryDto.checkPage();
        ThrowUtils.when(queryDto.getLogType() == null).system(BaseErrorCode.SCOREB000);
        checkCommonParam(queryDto);
        // 分页查询
        Page<LogVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        IPage<LogVo> result = logMapper.selectLogList(page, queryDto);
        int threshold = properties.option("slow", 1000);
        for (LogVo row : result.getRecords()) {
            row.setSlow(row.getCostTime() != null && row.getCostTime() >= threshold);
        }
        return result;
    }

    /**
     * 导出日志列表
     *
     * @param queryDto 查询参数
     * @param response HttpServletResponse
     */
    @Override
    public void exportLogList(LogQueryDto queryDto, HttpServletResponse response) {
        // 参数检查
        ThrowUtils.when(queryDto.getLogType() == null).system(BaseErrorCode.SCOREB000);
        checkCommonParam(queryDto);
        // 查询并遍历数据
        LogExcelWriter.<LogVo>write(response, page -> logMapper.selectLogList(page, queryDto), vo -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("日志序列", String.valueOf(vo.getId()));
            item.put("流水号", vo.getTraceId());
            item.put("日志类型", LogType.of(vo.getLogType()));
            item.put("操作描述", vo.getDescription());
            item.put("接口编码", vo.getInterfaceCode());
            item.put("操作用户", vo.getOperateUser());
            item.put("请求IP", vo.getRequestIp());
            item.put("请求来源", vo.getAddress());
            item.put("操作系统", vo.getPlatform());
            item.put("浏览器", vo.getBrowser() + " " + vo.getBrowserVersion());
            item.put("请求地址", vo.getRequestUri().concat("_").concat(vo.getRequestMethod()));
            item.put("请求结果", vo.isExecResult() ? "成功" : "失败");
            item.put("错误码", vo.getErrorCode());
            item.put("结果描述", vo.getExecMessage());
            item.put("请求耗时", vo.getCostTime());
            item.put("请求时间", vo.getEventTime());
            item.put("请求日期", vo.getCreateDate());
            return item;
        });
    }

    /**
     * 查询日志详情
     *
     * @param logId 日志序号
     * @param logType 日志类型
     * @return 请求、响应和异常详情
     */
    @Override
    public LogDetailVo queryLogExpDetail(Long logId, int logType) {
        return logMapper.selectLogExpDetail(logId, logType);
    }

    /**
     * 删除操作日志
     *
     * @param queryDto 查询参数
     */
    @Override
    public LogChangeVo deleteLog(LogQueryDto queryDto) {
        ThrowUtils.when(queryDto.getLogType() == null).system(BaseErrorCode.SCOREB000);
        checkCommonParam(queryDto);
        if (queryDto.getEventStartTime() == null || queryDto.getEventEndTime() == null
                || queryDto.getEventStartTime().isAfter(queryDto.getEventEndTime())
                || queryDto.getEventStartTime().plusDays(31).isBefore(queryDto.getEventEndTime())) {
            throw new IllegalArgumentException("请选择不超过31天的删除范围");
        }
        LogChangeVo result = new LogChangeVo();
        result.setRemoved(archiver.move(logMapper.archiveIds(queryDto)));
        return result;
    }

    private void checkCommonParam(LogQueryDto queryDto) {
        if (StringUtils.isNotBlank(queryDto.getDescription())) {
            queryDto.setDescription(queryDto.getDescription().trim());
        }
        if (StringUtils.isNotBlank(queryDto.getInterfaceCode())) {
            queryDto.setInterfaceCode(queryDto.getInterfaceCode().trim());
        }
        if (StringUtils.isNotBlank(queryDto.getUsername())) {
            queryDto.setUsername(queryDto.getUsername().trim());
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<LogIncidentVo> incidents(LogRangeQueryDto queryDto) {
        Integer days = queryDto.getDays();
        return logMapper.incidents(Arrays.asList(1, 7, 30).contains(days) ? days : 7);
    }

    /** {@inheritDoc} */
    @Override
    public LogIncidentVo handleIncident(LogIncidentDto dto) {
        if (dto.getLogId() == null || !Arrays.asList("待处理", "处理中", "已解决", "已忽略").contains(dto.getState())
                || (dto.getNote() != null && dto.getNote().length() > 300)) {
            throw new IllegalArgumentException("请检查异常状态和处理备注");
        }
        String editor = com.github.stazxr.zblog.foundation.security.SecurityUtils.getUserName();
        if (logMapper.handleIncident(dto, editor) == 0) {
            throw new IllegalArgumentException("记录已变化或不存在，请刷新后重试");
        }
        LogIncidentVo result = new LogIncidentVo();
        result.setState(dto.getState());
        result.setOwner(editor);
        return result;
    }

    /** {@inheritDoc} */
    @Override
    public List<LogAuditVo> audit(LogAuditQueryDto queryDto) {
        return logMapper.audit(queryDto);
    }
}
