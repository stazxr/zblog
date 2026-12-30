package com.github.stazxr.zblog.core.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.github.stazxr.zblog.core.base.PageParam;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MybatisPlus配置
 *
 * @author SunTao
 * @since 2020-12-09
 */
@Configuration(proxyBeanMethods = false)
@MapperScan("com.github.stazxr.zblog.**.mapper")
public class MyBatisPlusConfig {
    /**
     * 拦截器配置
     *
     * @return MybatisPlusInterceptor
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        interceptor.addInnerInterceptor(new RequiredVersionInterceptor());
        interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());

        // 分页放在最后，基于前置插件处理后的 SQL 统计总数。
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);
        pagination.setMaxLimit((long) PageParam.MAX_PAGE_SIZE);
        pagination.setOverflow(true);
        interceptor.addInnerInterceptor(pagination);
        return interceptor;
    }

    @Bean
    public IdentifierGenerator identifierGenerator() {
        return entity -> SequenceUtils.getId();
    }
}
