package com.github.stazxr.zblog.foundation.swagger;

import org.junit.jupiter.api.Test;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.web.method.HandlerMethod;
import static org.junit.jupiter.api.Assertions.*;

class SwaggerGroupingTest {
    @ApiVersion("v1")
    static class Controller {
        public void first() {}
        @ApiVersion("v2")
        public void second() {}
    }

    @Test
    void methodVersionOverridesType() throws Exception {
        Controller c = new Controller();
        assertEquals("v1", SwaggerDocketRegistrar.extractVersion(new HandlerMethod(c, "first")));
        assertEquals("v2", SwaggerDocketRegistrar.extractVersion(new HandlerMethod(c, "second")));
    }

    @Test
    void disabledRegistrarNeedsNoMvcBeans() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(SwaggerDocketRegistrar.class)) {
            assertTrue(context.getBeansOfType(SwaggerDocketRegistrar.class).isEmpty());
        }
    }
}
