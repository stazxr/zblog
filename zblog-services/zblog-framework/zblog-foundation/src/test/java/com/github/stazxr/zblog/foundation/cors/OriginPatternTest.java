package com.github.stazxr.zblog.foundation.cors;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import static org.junit.jupiter.api.Assertions.*;

class OriginPatternTest {
    @Test
    void preservesPortListsAndProtectsBoundConfiguration() {
        CorsProperties props = new CorsProperties();
        props.setAllowedOriginPatterns(" https://*.example.org/,http://localhost:[80,8080],https://*.example.org");
        String[] origins = props.getAllowedOriginPatternArray();
        assertArrayEquals(new String[]{"https://*.example.org", "http://localhost:[80,8080]"}, origins);
        origins[0] = "*";
        assertEquals("https://*.example.org", props.getAllowedOriginPatternArray()[0]);
    }

    @Test
    void rejectsInvalidOrigins() {
        CorsProperties props = new CorsProperties();
        for (String invalid : new String[]{"ftp://host", "https://a:b@host", "http://h/path",
                "http://h:0", "http://h:65536", "http://h:[80,99999]", "https://*"}) {
            assertThrows(IllegalArgumentException.class, () -> props.setAllowedOriginPatterns(invalid), invalid);
        }
    }

    @Test
    void configuredPortAndTraceHeaderAreAcceptedBySpring() throws Exception {
        CorsProperties props = new CorsProperties();
        props.setAllowedOriginPatterns("http://localhost:[80,8080]");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api");
        request.addHeader("Origin", "http://localhost:8080");
        MockHttpServletResponse response = new MockHttpServletResponse();
        new CorsFilterAutoConfiguration(props).corsFilter().doFilter(request, response, (req, res) -> {});
        assertEquals("http://localhost:8080", response.getHeader("Access-Control-Allow-Origin"));
        assertTrue(response.getHeader("Access-Control-Expose-Headers").contains("X-Trace-Id"));
    }
}
