package com.github.stazxr.zblog.foundation.context;

import com.github.stazxr.zblog.foundation.context.autoconfigure.properties.ContextProperties;
import com.github.stazxr.zblog.foundation.context.constant.TagConstants;
import com.github.stazxr.zblog.foundation.context.entity.ContextTag;
import com.github.stazxr.zblog.foundation.context.exception.ContextException;
import com.github.stazxr.zblog.foundation.context.filter.ContextFilter;
import com.github.stazxr.zblog.foundation.sequence.core.id.IdGenerator;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 验证配置绑定、请求头白名单和系统标签隔离。 */
class ContextHeadersTest {
    private static final List<String> CUSTOM = Arrays.asList(
            "x-client-type", "x-visitor-id", "x-page-path", "x-page-title", "x-page-type");

    private ContextProperties configuredTags() {
        MapConfigurationPropertySource source = new MapConfigurationPropertySource();
        String prefix = ContextProperties.CONFIG_PREFIX;
        for (int i = 0; i < CUSTOM.size(); i++) {
            source.put(prefix + ".tags[" + i + "].tag-name", CUSTOM.get(i));
        }
        source.put(prefix + ".tags[5].tag-name", " X-Page-Path ");
        source.put(prefix + ".tags[6].tag-name", " ZBLOG-LoginId ");
        ContextProperties properties = new Binder(source).bind(prefix, ContextProperties.class).get();
        ReflectionTestUtils.invokeMethod(properties, "initializeTags");
        return properties;
    }

    @Test
    void bindsCustomTagsWithoutAllowingSystemOverrides() throws Exception {
        ContextProperties properties = configuredTags();
        assertEquals(new LinkedHashSet<>(CUSTOM), properties.getAllowedHeaders());
        for (Field field : TagConstants.class.getFields()) {
            String name = (String) field.get(null);
            assertTrue(properties.getAllowedTags().contains(name), name);
            assertFalse(properties.getAllowedHeaders().contains(name), name);
        }
        assertThrows(UnsupportedOperationException.class, () -> properties.getAllowedTags().clear());
        assertThrows(UnsupportedOperationException.class, () -> properties.getAllowedHeaders().add("other"));
    }

    @Test
    void defaultsAllowNoClientHeadersAndRejectBlankNames() {
        ContextProperties properties = new ContextProperties();
        ReflectionTestUtils.invokeMethod(properties, "initializeTags");
        assertTrue(properties.getAllowedHeaders().isEmpty());
        ContextProperties invalid = new ContextProperties();
        invalid.setTags(Collections.singletonList(new ContextTag("  ", null)));
        assertThrows(ContextException.class, () -> ReflectionTestUtils.invokeMethod(invalid, "initializeTags"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void filterUsesCustomHeadersAndPreservesServerValues() throws Exception {
        ContextProperties properties = configuredTags();
        CoreContext core = new CoreContext(properties);
        core.put(new ContextTag(TagConstants.SYS_CODE_TAG, "ST"));
        ThreadLocal<CoreContext> holder = (ThreadLocal<CoreContext>)
                ReflectionTestUtils.getField(CoreContextHolder.class, "CONTEXT");
        CoreContext previous = holder.get();
        Object generator = ReflectionTestUtils.getField(SequenceUtils.class, "idGenerator");
        IdGenerator ids = mock(IdGenerator.class);
        when(ids.generateId()).thenReturn("12345");
        MockHttpServletRequest request = new MockHttpServletRequest();
        for (String name : CUSTOM) {
            request.addHeader(name.toUpperCase(java.util.Locale.ROOT), "value-" + name);
        }
        request.addHeader("ZBLOG-LoginId", "forged");
        request.addHeader("zblog-syscode", "forged");
        request.addHeader("zblog-traceid", "forged");
        request.addHeader("x-unknown", "ignored");
        try {
            holder.set(core);
            ReflectionTestUtils.setField(SequenceUtils.class, "idGenerator", ids);
            new ContextFilter(properties).doFilter(request, new MockHttpServletResponse(), (req, res) -> {
                for (String name : CUSTOM) {
                    assertEquals("value-" + name, Context.get(name));
                }
                assertEquals("ST", Context.get(TagConstants.SYS_CODE_TAG));
                assertNull(Context.get(TagConstants.LOGIN_ID_TAG));
                assertEquals("12345", Context.getTraceId());
                assertNull(Context.get("x-unknown"));
            });
            assertNull(holder.get());
        } finally {
            ReflectionTestUtils.setField(SequenceUtils.class, "idGenerator", generator);
            if (previous == null) {
                holder.remove();
            } else {
                holder.set(previous);
            }
        }
    }
}
