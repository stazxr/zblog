package com.github.stazxr.zblog.foundation.context;

import com.github.stazxr.zblog.foundation.context.constant.TagConstants;
import com.github.stazxr.zblog.foundation.context.entity.ContextTag;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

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

    private static final Set<String> RESERVED = new HashSet<>(Arrays.asList(
            TagConstants.LOGIN_ID_TAG, TagConstants.TRACE_ID_TAG, TagConstants.SYS_CODE_TAG,
            TagConstants.APP_CODE_TAG, TagConstants.DEPLOY_AREA_TAG, TagConstants.DEPLOY_CENTER_TAG,
            TagConstants.DEPLOY_UNIT_TAG, TagConstants.DEPLOY_IP_TAG, TagConstants.DEPLOY_CODE_TAG));

    /**
     * 根据请求头创建 CoreContext。
     *
     * @param request HTTP 请求对象
     * @param allowedHeaders 小写允许 header 集合，由 Filter 初始化
     */
    public static void createContext(HttpServletRequest request, Set<String> allowedHeaders) {
        CoreContextHolder.init();
        List<ContextTag> tags = new ArrayList<>();
        if (request != null && !allowedHeaders.isEmpty()) {
            Enumeration<String> headerNames = request.getHeaderNames();
            if (headerNames != null) {
                while (headerNames.hasMoreElements()) {
                    String headerName = headerNames.nextElement();
                    String keyLower = headerName.toLowerCase(Locale.ROOT);
                    // 登录用户ID只能由认证成功后的服务端代码写入，不信任客户端请求头。
                    if (!RESERVED.contains(keyLower) && allowedHeaders.contains(keyLower)) {
                        String value = request.getHeader(headerName);
                        if (value != null) {
                            tags.add(new ContextTag(headerName, value));
                        }
                    }
                }
            }
        }

        // 生成 traceId
        tags.add(new ContextTag(TagConstants.TRACE_ID_TAG, String.valueOf(SequenceUtils.getId())));

        // 写入 CoreContext
        Context.putAll(tags);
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
