package com.github.stazxr.zblog.permission.service.impl;

import com.github.stazxr.zblog.permission.mapper.ResourceMapper;
import com.github.stazxr.zblog.foundation.context.util.SpringContextHolder;
import com.github.stazxr.zblog.foundation.router.Resource;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 验证资源同步通过 Spring 事务代理执行，避免使用业务数据库。 */
class DatabaseResourceServiceImplTest {
    public void endpoint() {}

    @Test
    void emptyMappingsAndSecondBatchFailureNeverCommit() throws Exception {
        Object previous = ReflectionTestUtils.getField(SpringContextHolder.class, "applicationContext");
        ApplicationContext context = mock(ApplicationContext.class);
        RequestMappingHandlerMapping mapping = mock(RequestMappingHandlerMapping.class);
        when(context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class)).thenReturn(mapping);
        Map<RequestMappingInfo, HandlerMethod> routes = new LinkedHashMap<>();
        when(mapping.getHandlerMethods()).thenReturn(routes);
        ResourceMapper mapper = mock(ResourceMapper.class);
        when(mapper.lockForSync()).thenReturn(null, 1);
        PlatformTransactionManager manager = mock(PlatformTransactionManager.class);
        when(manager.getTransaction(any())).thenAnswer(invocation -> new SimpleTransactionStatus());
        ProxyFactory proxy = new ProxyFactory(new DatabaseResourceServiceImpl(mapper));
        proxy.addAdvice(new TransactionInterceptor(manager, new AnnotationTransactionAttributeSource()));
        CommandLineRunner runner = (CommandLineRunner) proxy.getProxy();
        ReflectionTestUtils.setField(SpringContextHolder.class, "applicationContext", context);
        try {
            assertThrows(IllegalStateException.class, runner::run);
            verify(mapper, never()).deleteAll();
            HandlerMethod handler = new HandlerMethod(this, "endpoint");
            for (int i = 0; i < 51; i++) {
                routes.put(RequestMappingInfo.paths("/test/" + i).build(), handler);
            }
            assertThrows(IllegalStateException.class, runner::run);
            verify(mapper, never()).deleteAll();
            doNothing().doThrow(new IllegalStateException("second batch")).when(mapper).insertBatch(anyList());
            assertThrows(IllegalStateException.class, runner::run);
            org.mockito.InOrder calls = inOrder(mapper);
            calls.verify(mapper, times(2)).lockForSync();
            calls.verify(mapper).deleteAll();
            verify(mapper, times(2)).insertBatch(anyList());
            verify(manager, times(3)).rollback(any());
            verify(manager, never()).commit(any());
        } finally {
            ReflectionTestUtils.setField(SpringContextHolder.class, "applicationContext", previous);
        }
    }

    /**
     * 只有受控接口缺少同编码权限时才应出现在缺失清单中。
     */
    @Test
    void reportsOnlyControlledRoutesMissingPermissionCodes() {
        Resource addUser = new Resource();
        addUser.setResourceCode("USERA001");
        addUser.setResourceLevel(RouterLevel.PERM);
        Resource queryUser = new Resource();
        queryUser.setResourceCode("USERQ001");
        queryUser.setResourceLevel(RouterLevel.PERM);
        Resource loginOnly = new Resource();
        loginOnly.setResourceCode("USERQ002");
        loginOnly.setResourceLevel(RouterLevel.PUBLIC);
        Resource open = new Resource();
        open.setResourceLevel(RouterLevel.OPEN);

        List<Resource> routes = Arrays.asList(addUser, queryUser, loginOnly, open);
        assertEquals(Collections.singletonList(addUser), DatabaseResourceServiceImpl.findMissingPermissions(
                routes, Collections.singleton("USERQ001")));
        assertTrue(DatabaseResourceServiceImpl.findMissingPermissions(
                Collections.singletonList(addUser), Collections.singleton("USERA001")).isEmpty());
    }
}
