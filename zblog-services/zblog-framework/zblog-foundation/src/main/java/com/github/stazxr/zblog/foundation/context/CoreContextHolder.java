package com.github.stazxr.zblog.foundation.context;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.github.stazxr.zblog.foundation.context.constant.TagConstants;
import com.github.stazxr.zblog.foundation.context.entity.ContextTag;
import com.github.stazxr.zblog.foundation.context.autoconfigure.properties.ContextProperties;
import com.github.stazxr.zblog.foundation.context.util.HeaderContextHolder;
import com.github.stazxr.zblog.foundation.context.util.SpringContextHolder;

/**
 * Thread-local holder for CoreContext instances.
 *
 * <p>
 * Ensures each thread has its own CoreContext instance.
 * Automatically injects system-level tags on creation.
 * </p>
 *
 * @author SunTao
 * @since 2024-07-02
 */
class CoreContextHolder {
    private static final TransmittableThreadLocal<CoreContext> CONTEXT = new TransmittableThreadLocal<CoreContext>() {
        @Override
        public CoreContext copy(CoreContext parent) {
            return parent == null ? null : parent.copy();
        }

        // 工作线程只能在任务提交时接收快照，不能永久继承创建者的请求。
        @Override
        protected CoreContext childValue(CoreContext parent) {
            return null;
        }
    };

    /** 初始化 CoreContext */
    public static void init() {
        CoreContext coreContext = CONTEXT.get();
        if (coreContext == null) {
            ContextProperties contextProperties = SpringContextHolder.getBean(ContextProperties.class);
            coreContext = new CoreContext(contextProperties);
            addSystemTags(coreContext);
            CONTEXT.set(coreContext);
        }
    }

    /** 获取 CoreContext */
    public static CoreContext get() {
        CoreContext coreContext = CONTEXT.get();
        if (coreContext == null) {
            init();
        }
        return CONTEXT.get();
    }

    /** 复制 CoreContext */
    public static CoreContext copy() {
        CoreContext current = CONTEXT.get();
        return current == null ? null : current.copy();
    }

    /** 清理 CoreContext */
    public static void clear() {
        CoreContext coreContext = CONTEXT.get();
        if (coreContext != null) {
            coreContext.clear();
        }
        CONTEXT.remove();
    }

    /** Inject system-level tags into CoreContext */
    private static void addSystemTags(CoreContext coreContext) {
        ContextProperties contextProperties = SpringContextHolder.getBean(ContextProperties.class);

        coreContext.put(new ContextTag(TagConstants.SYS_CODE_TAG, HeaderContextHolder.getSysCode()));
        coreContext.put(new ContextTag(TagConstants.APP_CODE_TAG, HeaderContextHolder.getAppCode()));
        String deployCode = HeaderContextHolder.getDeployCode();
        if (deployCode != null) {
            coreContext.put(new ContextTag(TagConstants.DEPLOY_CODE_TAG, deployCode));
        }

        ContextProperties.Deploy deploy = contextProperties.getDeploy();
        coreContext.put(new ContextTag(TagConstants.DEPLOY_AREA_TAG, deploy.getDeployArea()));
        coreContext.put(new ContextTag(TagConstants.DEPLOY_CENTER_TAG, deploy.getDeployCenter()));
        coreContext.put(new ContextTag(TagConstants.DEPLOY_UNIT_TAG, String.valueOf(deploy.getDeployUnit())));
        coreContext.put(new ContextTag(TagConstants.DEPLOY_IP_TAG, deploy.getDeployIp()));
    }
}
