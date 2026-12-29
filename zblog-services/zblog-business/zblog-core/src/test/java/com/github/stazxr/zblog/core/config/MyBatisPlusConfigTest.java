package com.github.stazxr.zblog.core.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MyBatisPlusConfigTest {
    @Test
    void registersPaginationOptimisticLockAndFullTableWriteGuard() {
        MybatisPlusInterceptor chain = new MyBatisPlusConfig().mybatisPlusInterceptor();
        assertTrue(chain.getInterceptors().stream().anyMatch(PaginationInnerInterceptor.class::isInstance));
        assertTrue(chain.getInterceptors().stream().anyMatch(OptimisticLockerInnerInterceptor.class::isInstance));
        assertTrue(chain.getInterceptors().stream().anyMatch(BlockAttackInnerInterceptor.class::isInstance));
    }
}
