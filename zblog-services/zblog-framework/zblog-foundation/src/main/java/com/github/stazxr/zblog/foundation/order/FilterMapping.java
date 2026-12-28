package com.github.stazxr.zblog.foundation.order;

import org.springframework.boot.web.servlet.AbstractFilterRegistrationBean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.DispatcherType;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 启动诊断使用的过滤器映射快照，不改变容器注册信息。
 *
 * @author SunTao
 * @since 2026-12-28
 */
final class FilterMapping {
    private final String name;
    private final Set<String> urls;
    private final Set<String> servlets;
    private final EnumSet<DispatcherType> dispatchers;

    FilterMapping(String beanName, FilterRegistrationBean<?> bean) {
        name = beanName + " (" + bean.getFilter().getClass().getSimpleName() + ")";
        urls = new LinkedHashSet<>(bean.getUrlPatterns());
        servlets = new LinkedHashSet<>(bean.getServletNames());
        bean.getServletRegistrationBeans().forEach(registration -> servlets.add(registration.getServletName()));
        if (urls.isEmpty() && servlets.isEmpty()) {
            urls.add("/*");
        }
        dispatchers = dispatcherTypes(bean);
    }

    /** 分发类型相交时检查映射。URL 与 Servlet 名称混用时保留潜在冲突提示。 */
    boolean overlaps(FilterMapping other) {
        if (Collections.disjoint(dispatchers, other.dispatchers)) {
            return false;
        }
        if (!Collections.disjoint(servlets, other.servlets)
                || (!servlets.isEmpty() && !other.urls.isEmpty())
                || (!urls.isEmpty() && !other.servlets.isEmpty())) {
            return true;
        }
        return urls.stream().anyMatch(left -> other.urls.stream().anyMatch(right -> intersects(left, right)));
    }

    // Spring Boot 2.6.3 只提供 setter，未配置时沿用其注册逻辑推断默认分发类型。
    private static EnumSet<DispatcherType> dispatcherTypes(FilterRegistrationBean<?> bean) {
        Field field = ReflectionUtils.findField(AbstractFilterRegistrationBean.class, "dispatcherTypes");
        if (field == null) {
            throw new IllegalStateException("无法读取 Spring Boot 过滤器分发类型");
        }
        ReflectionUtils.makeAccessible(field);
        Object configured = ReflectionUtils.getField(field, bean);
        if (configured == null) {
            return bean.getFilter() instanceof OncePerRequestFilter
                    ? EnumSet.allOf(DispatcherType.class) : EnumSet.of(DispatcherType.REQUEST);
        }
        EnumSet<DispatcherType> types = EnumSet.noneOf(DispatcherType.class);
        for (Object value : (Set<?>) configured) {
            types.add((DispatcherType) value);
        }
        return types;
    }

    // 按 Servlet 的精确路径、目录前缀和扩展名规则判断是否可能命中同一请求。
    private static boolean intersects(String left, String right) {
        return left.equals(right) || matches(left, right) || matches(right, left);
    }

    private static boolean matches(String pattern, String path) {
        if (pattern.endsWith("/*")) {
            String base = pattern.substring(0, pattern.length() - 2);
            return base.isEmpty() || path.startsWith("*.") || path.equals(base) || path.startsWith(base + "/");
        }
        return pattern.startsWith("*.") && path.endsWith(pattern.substring(1));
    }

    @Override
    public String toString() {
        return name + " urls=" + urls + (servlets.isEmpty() ? "" : ", servlets=" + servlets)
                + ", dispatchers=" + dispatchers;
    }
}
