package com.github.stazxr.zblog.foundation.thread.autoconfigure;

import com.github.stazxr.zblog.foundation.thread.decorator.ContextTaskDecorator;
import com.github.stazxr.zblog.foundation.thread.monitor.TaskMetrics;
import com.github.stazxr.zblog.foundation.thread.handler.FastFailRejectedExecutionHandler;
import com.github.stazxr.zblog.foundation.thread.autoconfigure.properties.ThreadPoolProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 线程池配置
 *
 * @author SunTao
 * @since 2022-02-05
 */
@Configuration
@EnableConfigurationProperties(ThreadPoolProperties.class)
public class ThreadPoolAutoConfiguration {
    @Bean
    public TaskMetrics taskMetrics() {
        return new TaskMetrics();
    }

    /**
     * 创建通用线程池，统一传递异步上下文并记录任务拒绝事件。
     *
     * @param properties 线程池配置
     * @param metrics 任务统计指标
     * @return 配置完成的线程池
     * @throws IllegalArgumentException 线程池参数无效
     */
    @Bean
    @Primary
    public ThreadPoolTaskExecutor threadPoolTaskExecutor(ThreadPoolProperties properties, TaskMetrics metrics) {
        properties.validate();
        // 创建线程池
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 设置核心线程数（可根据自己的服务器配置进行适当调整）
        executor.setCorePoolSize(properties.getCoreSize());
        // 设置最大线程数
        executor.setMaxPoolSize(properties.getMaxSize());
        // 设置队列容量
        executor.setQueueCapacity(properties.getQueueCapacity());
        // 设置线程活跃时间（秒）
        executor.setKeepAliveSeconds(properties.getKeepAliveSeconds());
        // 设置默认线程名称
        executor.setThreadNamePrefix(properties.getThreadNamePrefix());
        executor.setTaskDecorator(new ContextTaskDecorator(metrics, properties::isMonitorEnabled));
        FastFailRejectedExecutionHandler handler = new FastFailRejectedExecutionHandler();
        executor.setRejectedExecutionHandler((task, pool) -> {
            metrics.recordRejection();
            handler.rejectedExecution(task, pool);
        });
        // 等待所有任务结束后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(properties.isWaitForTasksToCompleteOnShutdown());
        executor.setAwaitTerminationSeconds(properties.getAwaitTerminationSeconds());
        return executor;
    }

    @Bean("ttlExecutor")
    public Executor ttlExecutor(ThreadPoolTaskExecutor threadPoolTaskExecutor) {
        // 兼容原有注入名称，统一由线程池装饰任务。
        return threadPoolTaskExecutor;
    }
}
