package com.github.stazxr.zblog.foundation.validation;

import com.github.stazxr.zblog.foundation.i18n.I18nUtils;
import com.github.stazxr.zblog.foundation.i18n.autoconfigure.I18nAutoConfiguration;
import com.github.stazxr.zblog.foundation.i18n.autoconfigure.properties.I18nProperties;
import com.github.stazxr.zblog.foundation.i18n.source.CompositeMessageSource;
import com.github.stazxr.zblog.foundation.validation.ext.PhoneValidator;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.test.util.ReflectionTestUtils;

import javax.validation.MessageInterpolator;
import javax.validation.metadata.ConstraintDescriptor;
import java.util.Collections;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MessageRefreshTest {
    @Test
    void usesFreshMessagesAndRequestLocale() {
        Object previous = ReflectionTestUtils.getField(I18nUtils.class, "messageSource");
        org.springframework.context.i18n.LocaleContext old = LocaleContextHolder.getLocaleContext();
        try {
            StaticMessageSource source = new StaticMessageSource();
            I18nUtils.setMessageSource(source);
            LocaleContextHolder.setLocale(Locale.US);
            I18nMessageInterpolator interpolator = new I18nMessageInterpolator();
            source.addMessage("size", Locale.US, "first");
            assertEquals("first", interpolator.interpolate("{size}", null));
            source.addMessage("size", Locale.US, "min {min}");
            MessageInterpolator.Context context = mock(MessageInterpolator.Context.class);
            ConstraintDescriptor<?> descriptor = mock(ConstraintDescriptor.class);
            doReturn(descriptor).when(context).getConstraintDescriptor();
            when(descriptor.getAttributes()).thenReturn(Collections.singletonMap("min", 2));
            assertEquals("min 2", interpolator.interpolate("{size}", context));
            assertEquals("missing", interpolator.interpolate("{missing}", null, Locale.CHINA));
        } finally {
            ReflectionTestUtils.setField(I18nUtils.class, "messageSource", previous);
            LocaleContextHolder.setLocaleContext(old);
        }
    }

    @Test
    void optionalPhoneOnlyChecksSuppliedNumbers() {
        PhoneValidator validator = new PhoneValidator();
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("", null));
        assertFalse(validator.isValid("123", null));
        assertTrue(validator.isValid("13800000000", null));
    }

    @Test
    void missingMessageUsesCallerDefault() {
        CompositeMessageSource source = new CompositeMessageSource(new StaticMessageSource(),
                new I18nAutoConfiguration().bundleMessageSource(new I18nProperties()));
        assertEquals("fallback 2", source.getMessage("test.missing", new Object[]{2}, "fallback {0}", Locale.US));
        assertEquals("test.missing", source.getMessage("test.missing", null, null, Locale.US));
    }
}
