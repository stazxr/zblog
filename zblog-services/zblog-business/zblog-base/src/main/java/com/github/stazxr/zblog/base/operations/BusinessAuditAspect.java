package com.github.stazxr.zblog.base.operations;

import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.log.annotation.AuditChange;
import com.github.stazxr.zblog.log.context.LogContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.beans.BeanWrapperImpl;
import com.github.stazxr.zblog.log.mapper.LogChangeMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.*;
import com.github.stazxr.zblog.log.domain.entity.LogChange;

/** 在同一事务内比较业务表快照，只记录明确允许的字段。 */
@Aspect
@Component
public class BusinessAuditAspect {
    private final LogChangeMapper logChangeMapper;
    private final TransactionTemplate transaction;

    /**
     * @param logChangeMapper 审计快照与变更记录
     * @param manager 业务事务管理器
     */
    public BusinessAuditAspect(LogChangeMapper logChangeMapper, PlatformTransactionManager manager) {
        this.logChangeMapper = logChangeMapper;
        this.transaction = new TransactionTemplate(manager);
    }

    /**
     * 事务包裹整个调用，未声明事务的新增方法也能与审计一起提交。
     * @param point 业务方法
     * @param change 审计配置
     * @return 原方法返回值
     * @throws Throwable 原始业务异常
     */
    @Around(value = "@annotation(change)", argNames = "point,change")
    public Object capture(ProceedingJoinPoint point, AuditChange change) throws Throwable {
        try (LogContext context = new LogContext()) {
            Throwable[] checked = new Throwable[1];
            Object result = transaction.execute(status -> {
                Long id = change.create() ? null : resolveId(point.getArgs()[0], change.id());
                Map<String, String> before = snapshot(change.module(), id);
                Object value;
                try {
                    value = point.proceed();
                } catch (RuntimeException | Error ex) {
                    throw ex;
                } catch (Throwable ex) {
                    status.setRollbackOnly();
                    checked[0] = ex;
                    return null;
                }
                Long target = change.create() ? context.getBusinessId() : id;
                if (target == null) {
                    throw new IllegalStateException("未获取到审计对象编号");
                }
                record(change, target, before, snapshot(change.module(), target));
                return value;
            });
            if (checked[0] != null) {
                throw checked[0];
            }
            return result;
        }
    }

    /** @return 从直接参数或 DTO 属性读取的业务编号 */
    private Long resolveId(Object argument, String property) {
        return (Long) (property.isEmpty() ? argument : new BeanWrapperImpl(argument).getPropertyValue(property));
    }

    /**
     * 先锁定主记录，避免并发修改同一对象时混入其他请求的变化。
     * @param module 业务模块
     * @param id 用户、角色或权限编号
     * @return 字段及关联记录快照，只在当前事务内使用
     */
    private Map<String, String> snapshot(String module, Long id) {
        Map<String, String> values = new LinkedHashMap<>();
        if (id == null) {
            return values;
        }
        switch (module) {
            case "user":
                fields(values, logChangeMapper.userSnapshot(id),
                        "USERNAME:用户名", "NICKNAME:昵称", "USER_TYPE:用户类型", "USER_STATUS:用户状态", "EMAIL:邮箱", "PASSWORD:密码", "EXPIRE_TIME:过期时间");
                logChangeMapper.rolesByUser(id).forEach(key -> values.put("角色" + " #" + key, "已关联"));
                break;
            case "permission":
                fields(values, logChangeMapper.permissionSnapshot(id),
                        "PERM_NAME:权限名称", "PERM_CODE:权限编码", "PID:上级编号", "PERM_LEVEL:访问级别", "COMPONENT_NAME:组件名称", "ROUTER_PATH:路由路径", "SORT:排序", "ENABLED:启用", "HIDDEN:隐藏", "CACHEABLE:缓存");
                break;
            case "role":
            case "grant":
            case "member":
                fields(values, logChangeMapper.roleSnapshot(id),
                        "ROLE_NAME:角色名称", "ROLE_CODE:角色编码", "ENABLED:启用");
                if ("grant".equals(module)) {
                    logChangeMapper.permissionsByRole(id).forEach(key -> values.put("权限" + " #" + key, "已关联"));
                } else if ("member".equals(module)) {
                    logChangeMapper.usersByRole(id).forEach(key -> values.put("成员" + " #" + key, "已关联"));
                }
                break;
            default:
                throw new IllegalArgumentException("未登记的审计模块");
        }
        return values;
    }

    /** 仅复制登记过的字段，保留空值用于识别清空操作。 */
    private void fields(Map<String, String> values, Map<String, Object> snapshot, String... labels) {
        if (snapshot != null) {
            for (String label : labels) {
                String[] parts = label.split(":", 2);
                values.put(parts[1], Objects.toString(snapshot.get(parts[0]), null));
            }
        }
    }

    /** 将新旧快照的差异批量写入审计表，敏感信息不进入数据库参数。 */
    private void record(AuditChange change, Long id, Map<String, String> before, Map<String, String> after) {
        Set<String> names = new LinkedHashSet<>(before.keySet());
        names.addAll(after.keySet());
        List<LogChange> rows = new ArrayList<>();
        String editor = SecurityUtils.getUserName();
        for (String name : names) {
            if (!Objects.equals(before.get(name), after.get(name))) {
                LogChange row = new LogChange();
                row.setTraceId(MDC.get("traceId"));
                row.setModule(change.module());
                row.setEditor(editor);
                row.setActionName(change.action());
                row.setBusinessId(id);
                row.setFieldName(name);
                row.setBeforeValue(display(name, before.get(name)));
                row.setAfterValue(display(name, after.get(name)));
                rows.add(row);
            }
        }
        if (!rows.isEmpty()) {
            logChangeMapper.saveChanges(rows);
        }
    }

    /** @return 敏感字段仅显示设置状态，普通字段限制长度 */
    private String display(String name, String value) {
        if (value == null) {
            return null;
        }
        if ("密码".equals(name) || "邮箱".equals(name)) {
            return value.isEmpty() ? "未设置" : "已隐藏";
        }
        return value.codePointCount(0, value.length()) > 128 ? value.substring(0, value.offsetByCodePoints(0, 127)) + "…" : value;
    }
}
