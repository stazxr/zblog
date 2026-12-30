package com.github.stazxr.zblog.core.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.github.stazxr.zblog.core.audit.AuditOperatorProvider;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 维护声明了自动填充策略的审计字段
 *
 * @author SunTao
 * @since 2026-12-30
 */
@Component
public class ZblogMetaObjectHandler implements MetaObjectHandler {
    private final AuditOperatorProvider auditOperatorProvider;

    public ZblogMetaObjectHandler(AuditOperatorProvider auditOperatorProvider) {
        this.auditOperatorProvider = auditOperatorProvider;
    }

    /**
     * 填充缺失的创建信息，保留显式指定的导入信息
     *
     * @param metaObject 新增实体
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        if (metaObject.hasSetter("createUser") && metaObject.getValue("createUser") == null) {
            strictInsertFill(metaObject, "createUser", Long.class, auditOperatorProvider.currentId());
        }
        strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS));
    }

    /**
     * 覆盖从数据库加载的历史修改信息，避免重复编辑保留旧操作人和时间
     *
     * @param metaObject 修改实体
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        findTableInfo(metaObject).getFieldList().forEach(field -> {
            if (field.isWithUpdateFill()) {
                if ("updateUser".equals(field.getProperty())) {
                    metaObject.setValue("updateUser", auditOperatorProvider.currentId());
                } else if ("updateTime".equals(field.getProperty())) {
                    metaObject.setValue("updateTime", LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS));
                }
            }
        });
    }
}
