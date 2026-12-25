package com.github.stazxr.zblog.log.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 在业务写入方法上声明需要比较的对象和操作。 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditChange {
    /** @return 审计对象类型，由业务层提供快照 */
    String module();

    /** @return 操作名称 */
    String action();

    /** @return 首个参数的编号属性，空串表示参数本身，新增时从上下文获取 */
    String id() default "id";

    /** @return 是否为新建对象 */
    boolean create() default false;
}
