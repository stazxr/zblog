package com.github.stazxr.zblog.foundation.security.cache;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** 安全缓存失效时机控制 */
public final class SecurityCacheInvalidation {
    private SecurityCacheInvalidation() {
    }

    /**
     * 事务提交成功后清理缓存，避免并发请求回填尚未提交的旧授权
     *
     * @param action 缓存清理操作，无事务时立即执行
     */
    public static void afterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()
                || !TransactionSynchronizationManager.isActualTransactionActive()) {
            action.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                action.run();
            }
        });
    }
}
