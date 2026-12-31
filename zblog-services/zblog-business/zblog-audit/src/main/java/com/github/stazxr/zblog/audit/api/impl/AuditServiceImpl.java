package com.github.stazxr.zblog.audit.api.impl;

import com.github.stazxr.zblog.audit.api.AuditService;
import com.github.stazxr.zblog.audit.engine.AuditEngine;
import com.github.stazxr.zblog.audit.enums.AuditDecision;
import com.github.stazxr.zblog.audit.mapper.AuditRecordMapper;
import com.github.stazxr.zblog.audit.model.AuditContext;
import com.github.stazxr.zblog.audit.model.AuditRecord;
import com.github.stazxr.zblog.audit.model.AuditResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 内容审核服务
 *
 * <p>对外提供统一审核入口，业务模块通过该服务完成内容自动审核。
 *
 * @author SunTao
 * @since 2026-06-29
 */
@Component
public class AuditServiceImpl implements AuditService {
    private static final Logger log = LoggerFactory.getLogger(AuditServiceImpl.class);

    private final AuditEngine auditEngine;

    private final AuditRecordMapper recordMapper;

    public AuditServiceImpl(AuditEngine auditEngine, AuditRecordMapper recordMapper) {
        this.auditEngine = auditEngine;
        this.recordMapper = recordMapper;
    }

    @Override
    public AuditRecord findRecord(Long oid) {
        return recordMapper.selectByOid(oid);
    }

    /**
     * 执行审核
     *
     * @param context 审核上下文
     * @return 审核结果
     */
    @Override
    public AuditResult audit(AuditContext context) {
        try {
            return auditEngine.audit(context);
        } catch (Exception e) {
            log.error("AuditEngine execute failed", e);
            AuditResult result = new AuditResult();
            result.setDecision(AuditDecision.MANUAL);
            result.setReason("Audit Engine Error: " + e.getMessage());
            return result;
        }
    }
}
