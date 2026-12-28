package com.github.stazxr.zblog.foundation.context;

import com.github.stazxr.zblog.foundation.context.constant.TagConstants;
import com.github.stazxr.zblog.foundation.context.entity.ContextTag;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.Set;

/**
 * Utility class for managing CoreContext based on HTTP request headers.
 *
 * <p>
 * 根据请求头构建 CoreContext，并支持清理上下文。
 * 只读取当前允许的请求头，系统标签由服务端维护。
 * </p>
 *
 * @author SunTao
 * @since 2024-07-02
 */
public class ContextHelper implements AutoCloseable {

    /**
     * 创建请求上下文，读取自定义请求头并生成服务端流水号。
     *
     * @param request HTTP 请求对象，可为空
     * @param allowedHeaders 允许读取的小写请求头名称，仅可缩小配置中的自定义标签范围
     */
    public static void createContext(HttpServletRequest request, Set<String> allowedHeaders) {
        CoreContext context = CoreContextHolder.get();
        if (request != null) {
            // Servlet 按大小写不敏感的方式查找请求头，无需遍历客户端提交的全部名称。
            for (String name : context.getAllowedHeaders()) {
                if (allowedHeaders.contains(name)) {
                    String value = request.getHeader(name);
                    if (value != null) {
                        context.put(new ContextTag(name, value));
                    }
                }
            }
        }
        context.put(new ContextTag(TagConstants.TRACE_ID_TAG, String.valueOf(SequenceUtils.getId())));
    }

    /**
     * 清空当前线程的上下文。
     */
    public static void clearContext() {
        CoreContextHolder.clear();
    }

    /**
     * AutoCloseable 接口实现，清理上下文。
     */
    @Override
    public void close() {
        clearContext();
    }
}
