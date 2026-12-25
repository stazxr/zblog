package com.github.stazxr.zblog.audit.api;

import com.github.stazxr.zblog.audit.model.AuditContext;
import com.github.stazxr.zblog.audit.model.AuditResult;

/**
 * 内容审核服务
 *
 * <p>对外提供统一审核入口，业务模块通过该服务完成内容自动审核。
 *
 * @author SunTao
 * @since 2026-06-29
 */
public interface AuditService {
    /** 审核内容并返回处理决定。 */
    AuditResult audit(AuditContext context);
}
