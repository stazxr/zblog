package com.github.stazxr.zblog.foundation.log.mdc;

import com.github.stazxr.zblog.foundation.context.util.HeaderContextHolder;
import org.slf4j.MDC;
import com.github.stazxr.zblog.foundation.log.util.LogUtil;

/**
 * Utility class for managing Mapped Diagnostic Context (MDC) in logging.
 * MDC allows storing contextual information related to log messages.
 * This class provides methods to put, initialize, and clear MDC entries.
 *
 * @author SunTao
 * @since 2024-05-20
 */
public class LogMdcUtil {
    /**
     * Initializes the MDC.
     */
    public static void initMdc() {
        MDC.put("sysCode", LogUtil.field(HeaderContextHolder.getSysCode()));
        MDC.put("appCode", LogUtil.field(HeaderContextHolder.getAppCode()));
        MDC.put("deployCode", LogUtil.field(HeaderContextHolder.getDeployCode()));
    }

    /**
     * Clears the MDC.
     */
    public static void clearMdc() {
        MDC.remove("sysCode");
        MDC.remove("appCode");
        MDC.remove("deployCode");
    }

    /**
     * Puts a system property value into the MDC.
     *
     * @param mdcKey The key to associate the system property value with in MDC
     */
    public static void putSystemProperty(String mdcKey) {
        MDC.put(mdcKey, LogUtil.field(System.getProperty(mdcKey)));
    }
}
