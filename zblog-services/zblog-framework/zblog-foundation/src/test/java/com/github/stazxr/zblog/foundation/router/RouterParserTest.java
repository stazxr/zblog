package com.github.stazxr.zblog.foundation.router;

import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** 验证两种 Spring MVC 路径匹配策略的一致性。 */
class RouterParserTest {
    @Router(name = "测试", code = "TESTQ001")
    public void endpoint() {}

    public void open() {}

    @Test
    void recognizesBothStrategies() throws Exception {
        for (boolean parsed : new boolean[]{false, true}) {
            RequestMappingInfo.BuilderConfiguration options = new RequestMappingInfo.BuilderConfiguration();
            options.setPatternParser(parsed ? new PathPatternParser() : null);
            Map<RequestMappingInfo, HandlerMethod> routes = new LinkedHashMap<>();
            routes.put(RequestMappingInfo.paths("/one").methods(RequestMethod.GET).options(options).build(),
                    new HandlerMethod(this, "endpoint"));
            assertEquals("/one", RouterParser.parse(routes).get(0).getResourceUri());
            routes.put(RequestMappingInfo.paths("/two").methods(RequestMethod.GET).options(options).build(),
                    new HandlerMethod(this, "endpoint"));
            assertThrows(IllegalStateException.class, () -> RouterParser.parse(routes));
        }
    }

    @Test
    void rejectsWildcardOverlapAndPathVariables() throws Exception {
        Map<RequestMappingInfo, HandlerMethod> routes = new LinkedHashMap<>();
        routes.put(RequestMappingInfo.paths("/one").build(), new HandlerMethod(this, "open"));
        routes.put(RequestMappingInfo.paths("/one").methods(RequestMethod.GET).build(), new HandlerMethod(this, "endpoint"));
        assertThrows(IllegalStateException.class, () -> RouterParser.parse(routes));
        assertThrows(IllegalStateException.class, () -> RouterParser.checkCustomRule("/one/{id}"));
    }
}
