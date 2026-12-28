package com.github.stazxr.zblog.foundation.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.SmartLifecycle;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.util.TreeMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 启动后打印所有 Filter 执行顺序，方便排查过滤器链问题
 *
 * @author SunTao
 * @since 2026-02-04
 */
@Component
public class FilterOrderPrinter implements SmartLifecycle {
    private static final Logger log = LoggerFactory.getLogger(FilterOrderPrinter.class);

    private final ApplicationContext context;

    private volatile boolean running = false;

    public FilterOrderPrinter(ApplicationContext context) {
        this.context = context;
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void start() {
        try {
            Map<String, FilterRegistrationBean> beans = context.getBeansOfType(FilterRegistrationBean.class);
            log.info("========== Filter Execution Order ==========");
            groupByOrder(beans).forEach((order, mappings) -> {
                for (int i = 0; i < mappings.size(); i++) {
                    FilterMapping current = mappings.get(i);
                    log.info("order={} -> {}", order, current);
                    for (int k = 0; k < i; k++) {
                        FilterMapping previous = mappings.get(k);
                        if (current.overlaps(previous)) {
                            log.warn("过滤器同序且映射可能重叠，需核对执行顺序 order={}, filters=[{}, {}]", order, previous, current);
                        }
                    }
                }
            });
            log.info("=============================================");
        } catch (Exception e) {
            log.error("打印 Filter 顺序失败", e);
        }

        running = true;
    }

    /** 只对已启用的注册项分组，保留同序号的所有过滤器供冲突检查。 */
    @SuppressWarnings("rawtypes")
    static Map<Integer, List<FilterMapping>> groupByOrder(Map<String, FilterRegistrationBean> beans) {
        Map<Integer, List<FilterMapping>> orders = new TreeMap<>();
        beans.forEach((name, bean) -> {
            if (bean.isEnabled()) {
                try {
                    FilterMapping mapping = new FilterMapping(name, bean);
                    orders.computeIfAbsent(bean.getOrder(), key -> new ArrayList<>()).add(mapping);
                } catch (RuntimeException ex) {
                    log.error("读取过滤器注册信息失败，已跳过 {}", name, ex);
                }
            }
        });
        return orders;
    }

    @Override
    public void stop() {
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    /**
     * 确保 Spring 完全启动后执行
     */
    @Override
    public int getPhase() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
