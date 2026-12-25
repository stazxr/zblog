package com.github.stazxr.zblog.log.context;

/** 同步业务方法内传递新增对象编号，退出作用域时恢复外层上下文。 */
public final class LogContext implements AutoCloseable {
    private static final ThreadLocal<LogContext> CURRENT = new ThreadLocal<>();
    private final LogContext parent;
    private Long businessId;

    /** 开启一个独立的审计作用域。 */
    public LogContext() {
        parent = CURRENT.get();
        CURRENT.set(this);
    }

    /** @param id 持久化后生成的业务编号 */
    public static void created(Long id) {
        LogContext context = CURRENT.get();
        if (context != null) {
            context.businessId = id;
        }
    }

    /** @return 当前作用域中新建对象的编号 */
    public Long getBusinessId() {
        return businessId;
    }

    /** 清除线程变量，防止线程复用后读取到前一请求的编号。 */
    @Override
    public void close() {
        if (parent == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(parent);
        }
    }
}
