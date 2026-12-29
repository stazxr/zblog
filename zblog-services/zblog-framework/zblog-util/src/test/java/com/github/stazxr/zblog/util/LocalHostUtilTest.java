package com.github.stazxr.zblog.util;

import com.github.stazxr.zblog.util.net.LocalHostUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

@Tag("manual")
@Disabled("历史手工示例，运行前检查本机环境和文件路径")
public class LocalHostUtilTest {
    @Test
    public void testAllMethod() throws Exception {
        System.out.println(LocalHostUtils.getLocalHostName());
        System.out.println(LocalHostUtils.getLocalHostAddress());
        System.out.println(LocalHostUtils.getLocalIp());
        System.out.println(Arrays.toString(LocalHostUtils.getLocalIps()));
        System.out.println(LocalHostUtils.getMacAddress());
    }
}
