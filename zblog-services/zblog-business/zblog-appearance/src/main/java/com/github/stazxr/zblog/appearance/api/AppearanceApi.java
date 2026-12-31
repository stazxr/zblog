package com.github.stazxr.zblog.appearance.api;

import com.github.stazxr.zblog.appearance.api.model.PortalPage;

import java.util.List;
import java.util.Map;

/** 门户外观查询 */
public interface AppearanceApi {
    /**
     * 按设备选择已启用的用户主题，无匹配时使用系统默认主题
     *
     * @param userId 登录用户编号，游客为空
     * @param clientType 客户端类型，01 为移动端
     * @return 按页面标签分组的展示规则
     */
    Map<String, List<PortalPage>> queryPageInfo(Long userId, String clientType);
}
