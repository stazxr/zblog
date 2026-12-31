package com.github.stazxr.zblog.base.util;

import com.github.stazxr.zblog.core.audit.AuditOperatorProvider;

/**
 * 全局常量类
 *
 * @author SunTao
 * @since 2020-11-16
 */
public class Constants {
    /**
     * 树结构的顶部序列
     */
    public static final Long TOP_ID = 0L;

    /**
     * 系统用户编号
     */
    public static final Long SYSTEM_USER_ID = AuditOperatorProvider.SYSTEM_USER_ID;
}
