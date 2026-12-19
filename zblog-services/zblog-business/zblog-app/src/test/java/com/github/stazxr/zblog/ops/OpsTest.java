package com.github.stazxr.zblog.ops;

import com.github.stazxr.zblog.foundation.ratelimit.core.RateLimitService;
import com.github.stazxr.zblog.ops.domain.vo.OpsVo;
import com.github.stazxr.zblog.ops.guard.VisitorGuard;
import com.github.stazxr.zblog.ops.mapper.OpsMapper;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.InputStream;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OpsTest {
    @Test
    void parseMapper() throws Exception {
        Configuration config = new Configuration();
        try (InputStream stream = getClass().getResourceAsStream("/mapper/OpsMapper.xml")) {
            new XMLMapperBuilder(stream, config, "mapper/OpsMapper.xml", config.getSqlFragments()).parse();
            for (java.lang.reflect.Method method : OpsMapper.class.getDeclaredMethods()) {
                assertTrue(config.hasStatement(OpsMapper.class.getName() + "." + method.getName()), method.getName());
            }
        }
    }

    @Test
    void guard() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> VisitorGuard.normalize("localhost"));
        assertEquals(VisitorGuard.normalize("::1"), VisitorGuard.normalize("0:0:0:0:0:0:0:1"));
        OpsMapper mapper = mock(OpsMapper.class);
        RateLimitService limiter = mock(RateLimitService.class);
        VisitorGuard guard = new VisitorGuard(mapper, limiter);
        OpsVo.Block block = new OpsVo.Block();
        block.setIp("192.0.2.1");
        when(mapper.blocks()).thenReturn(Collections.singletonList(block));
        OpsVo.Rule rule = new OpsVo.Rule();
        rule.setEnabled(true);
        when(mapper.rule()).thenReturn(rule);
        guard.refresh();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/portal/test");
        request.setRemoteAddr(block.getIp());
        request.addHeader("X-Forwarded-For", "192.0.2.2");
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertFalse(guard.preHandle(request, response, this));
        assertEquals(403, response.getStatus());
        request.setRemoteAddr("192.0.2.2");
        response = new MockHttpServletResponse();
        assertFalse(guard.preHandle(request, response, this));
        assertEquals(429, response.getStatus());
        when(limiter.tryAcquire("zblog:ops:visitor:0:192.0.2.2", 60, 120)).thenThrow(new IllegalStateException());
        assertTrue(guard.preHandle(request, new MockHttpServletResponse(), this));
        assertEquals(1, guard.degraded());
    }
}
