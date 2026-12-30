package com.github.stazxr.zblog.core.config;

import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import org.apache.ibatis.reflection.SystemMetaObject;

import java.util.Map;

/**
 * 防止按主键更新时因漏传版本号而跳过乐观锁
 *
 * @author SunTao
 * @since 2026-12-30
 */
final class RequiredVersionInterceptor extends OptimisticLockerInnerInterceptor {
    /**
     * 仅校验声明了乐观锁的实体，自定义 SQL 由各自的更新条件控制
     *
     * @param parameters MyBatis 参数
     * @param statementId 映射语句编号
     * @throws IllegalArgumentException 按主键更新时缺少版本号
     */
    @Override
    protected void doOptimisticLocker(Map<String, Object> parameters, String statementId) {
        if (statementId.endsWith(".updateById")) {
            Object entity = parameters.get(Constants.ENTITY);
            if (entity != null) {
                TableFieldInfo version = getVersionFieldInfo(entity.getClass());
                if (version != null && SystemMetaObject.forObject(entity).getValue(version.getProperty()) == null) {
                    throw new IllegalArgumentException("按主键更新时缺少乐观锁版本号");
                }
            }
        }
        super.doOptimisticLocker(parameters, statementId);
    }
}
