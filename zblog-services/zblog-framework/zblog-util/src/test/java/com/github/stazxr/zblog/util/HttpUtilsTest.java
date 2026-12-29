package com.github.stazxr.zblog.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.github.stazxr.zblog.util.http.HttpUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试HTTP请求工具类
 *
 * @author Thomas Sun
 * @since 2022-09-07
 */
@Tag("manual")
@Disabled("历史手工示例，运行前检查本机环境和文件路径")
public class HttpUtilsTest {
    @Test

    public void test1() throws Exception {
        Map<String, Object> param = new HashMap<>();
        param.put("corpid", "corpid");
        param.put("corpsecret", "corpsecret");
        String result = HttpUtils.get("http://httpbin.org/get", param, null);
        System.out.println(result);
        JSONObject jsonObject = JSON.parseObject(result);
        System.out.println(jsonObject);
    }
}
