package com.github.stazxr.zblog.appearance.api.impl;

import com.github.stazxr.zblog.appearance.api.AppearanceApi;
import com.github.stazxr.zblog.appearance.api.model.PortalPage;
import com.github.stazxr.zblog.appearance.domain.enums.ThemeType;
import com.github.stazxr.zblog.appearance.mapper.ThemeMapper;
import com.github.stazxr.zblog.appearance.mapper.ThemePageMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 门户外观查询实现 */
@Service
public class AppearanceApiImpl implements AppearanceApi {
    private final ThemeMapper themeMapper;
    private final ThemePageMapper themePageMapper;

    public AppearanceApiImpl(ThemeMapper themeMapper, ThemePageMapper themePageMapper) {
        this.themeMapper = themeMapper;
        this.themePageMapper = themePageMapper;
    }

    @Override
    public Map<String, List<PortalPage>> queryPageInfo(Long userId, String clientType) {
        ThemeType type = "01".equals(clientType) ? ThemeType.MOBILE : ThemeType.PC;
        // 没有可用主题时仍返回基础页面配置
        Long themeId = themeMapper.selectPortalThemeId(userId, type);
        Map<String, List<PortalPage>> pages = new LinkedHashMap<>();
        for (PortalPage page : themePageMapper.selectPortalPages(themeId)) {
            pages.computeIfAbsent(page.getPageLabel(), key -> new ArrayList<>()).add(page);
        }
        return pages;
    }
}
