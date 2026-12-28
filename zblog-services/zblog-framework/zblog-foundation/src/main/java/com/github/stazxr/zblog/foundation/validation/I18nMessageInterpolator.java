package com.github.stazxr.zblog.foundation.validation;

import com.github.stazxr.zblog.foundation.i18n.I18nUtils;
import org.springframework.context.i18n.LocaleContextHolder;

import javax.validation.MessageInterpolator;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 按请求语言读取最新校验提示，消息缓存统一由 MessageSource 管理。 */
public class I18nMessageInterpolator implements MessageInterpolator {
    private static final Pattern CODE = Pattern.compile("\\{([^{}]+)\\}");
    private static final Pattern ATTRIBUTE = Pattern.compile("\\{(\\w+)\\}");

    @Override
    public String interpolate(String template, Context context) {
        return interpolate(template, context, LocaleContextHolder.getLocale());
    }

    @Override
    public String interpolate(String template, Context context, Locale locale) {
        if (template == null || template.isEmpty()) {
            return template;
        }
        Locale target = locale == null ? LocaleContextHolder.getLocale() : locale;
        Matcher code = CODE.matcher(template);
        String message = code.matches() ? I18nUtils.getMessage(code.group(1), target) : template;
        if (context == null || context.getConstraintDescriptor() == null) {
            return message;
        }
        Map<String, Object> attributes = context.getConstraintDescriptor().getAttributes();
        Matcher matcher = ATTRIBUTE.matcher(message);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            Object value = attributes.get(matcher.group(1));
            if (value != null) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(value.toString()));
            }
        }
        matcher.appendTail(result);
        String text = result.toString();
        if (text.contains("{0") && context.getValidatedValue() != null) {
            try {
                return new MessageFormat(text, target).format(new Object[]{context.getValidatedValue()});
            } catch (IllegalArgumentException ignored) {
                // 无效模板不应覆盖原始参数校验错误。
            }
        }
        return text;
    }
}
