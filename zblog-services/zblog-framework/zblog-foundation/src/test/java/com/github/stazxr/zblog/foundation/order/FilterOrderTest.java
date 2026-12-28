package com.github.stazxr.zblog.foundation.order;

import org.junit.jupiter.api.Test;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/** 同序号过滤器仅在可能处理同一次分发时告警。 */
class FilterOrderTest {
    @Test
    void duplicateOrderDoesNotBlockStartupAndDisabledFilterIsIgnored() {
        try (GenericApplicationContext context = new GenericApplicationContext()) {
            for (int i = 0; i < 3; i++) {
                FilterRegistrationBean<Filter> bean = registration();
                bean.setOrder(10);
                bean.setEnabled(i != 2);
                context.getBeanFactory().registerSingleton("filter" + i, bean);
            }
            context.refresh();
            FilterOrderPrinter printer = new FilterOrderPrinter(context);
            printer.start();
            assertTrue(printer.isRunning());
            List<FilterMapping> mappings = FilterOrderPrinter.groupByOrder(
                    context.getBeansOfType(FilterRegistrationBean.class)).get(10);
            assertEquals(2, mappings.size());
            assertTrue(mappings.get(0).overlaps(mappings.get(1)));
            assertFalse(mappings.toString().contains("filter2 ("));
            printer.stop();
            assertFalse(printer.isRunning());
        }
    }

    @Test
    void webStatAndErrorPageHaveSeparateDispatchers() {
        FilterRegistrationBean<Filter> stat = registration("/api/*");
        FilterRegistrationBean<Filter> error = registration();
        error.setDispatcherTypes(DispatcherType.ERROR);
        assertEquals(stat.getOrder(), error.getOrder());
        FilterMapping request = new FilterMapping("webStatFilterRegistrationBean", stat);
        FilterMapping errorPage = new FilterMapping("errorPageSecurityInterceptor", error);
        assertFalse(request.overlaps(errorPage));
        assertTrue(request.toString().contains("urls=[/api/*], dispatchers=[REQUEST]"));
        assertTrue(errorPage.toString().contains("urls=[/*], dispatchers=[ERROR]"));
        error.setDispatcherTypes(DispatcherType.ERROR, DispatcherType.REQUEST);
        assertTrue(request.overlaps(new FilterMapping("both", error)));
    }

    @Test
    void matchesServletPathsInBothDirections() {
        check(false, "/api/*", "/api2/*");
        check(false, "/api/a", "/api/b");
        check(false, "*.js", "*.css");
        check(true, "/api/*", "/api");
        check(true, "/api/*", "/api/user/*");
        check(true, "*.js", "/api/*");
        check(true, "*.js", "/assets/app.js");
        check(true, "/*", "/api/*");
        assertTrue(new FilterMapping("multiple", registration("/a", "/b"))
                .overlaps(new FilterMapping("b", registration("/b"))));
    }

    @Test
    void servletNamesDoNotAcquireCatchAllUrl() {
        FilterRegistrationBean<Filter> first = registration();
        FilterRegistrationBean<Filter> second = registration();
        first.addServletNames("one");
        second.addServletNames("two");
        FilterMapping one = new FilterMapping("first", first);
        assertFalse(one.overlaps(new FilterMapping("second", second)));
        second.addServletNames("one");
        assertTrue(one.overlaps(new FilterMapping("second", second)));
    }

    @Test
    void bootDefaultsOncePerRequestFiltersToAllDispatchers() {
        FilterRegistrationBean<Filter> error = registration();
        error.setDispatcherTypes(DispatcherType.ERROR);
        FilterRegistrationBean<OncePerRequestFilter> once =
                new FilterRegistrationBean<>(mock(OncePerRequestFilter.class));
        assertTrue(new FilterMapping("once", once).overlaps(new FilterMapping("error", error)));
    }

    private void check(boolean expected, String left, String right) {
        FilterMapping a = new FilterMapping("a", registration(left));
        FilterMapping b = new FilterMapping("b", registration(right));
        assertEquals(expected, a.overlaps(b));
        assertEquals(expected, b.overlaps(a));
    }

    private FilterRegistrationBean<Filter> registration(String... patterns) {
        FilterRegistrationBean<Filter> bean = new FilterRegistrationBean<>(mock(Filter.class));
        bean.addUrlPatterns(patterns);
        return bean;
    }
}
