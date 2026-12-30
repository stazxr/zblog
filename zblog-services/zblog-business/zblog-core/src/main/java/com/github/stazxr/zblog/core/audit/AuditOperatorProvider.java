package com.github.stazxr.zblog.core.audit;

import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * 解析持久化操作人
 *
 * @author SunTao
 * @since 2026-12-30
 */
@Component
public class AuditOperatorProvider {
    /**
     * 对应初始化数据中的 system 账号
     */
    public static final Long SYSTEM_USER_ID = 1L;

    /**
     * 解析操作人，无登录身份的任务和匿名写入由系统账号代记，异常认证信息不降级。
     *
     * @return 操作用户编号
     */
    public Long currentId() {
        return resolveId();
    }

    /**
     * 供自定义 SQL 的 bind 节点解析操作人，与实体自动填充使用同一规则。
     *
     * @return 操作用户编号
     */
    public static Long resolveId() {
        Authentication authentication = SecurityUtils.getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return SYSTEM_USER_ID;
        }
        return SecurityUtils.getLoginId();
    }
}
