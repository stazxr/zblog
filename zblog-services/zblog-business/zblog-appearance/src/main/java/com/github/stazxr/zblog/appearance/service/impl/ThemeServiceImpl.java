package com.github.stazxr.zblog.appearance.service.impl;

import com.github.stazxr.zblog.file.api.FileApi;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.appearance.converter.ThemeConverter;
import com.github.stazxr.zblog.appearance.converter.ThemePageConverter;
import com.github.stazxr.zblog.appearance.domain.dto.ThemeDto;
import com.github.stazxr.zblog.appearance.domain.dto.ThemePageDto;
import com.github.stazxr.zblog.appearance.domain.dto.ThemeStatusDto;
import com.github.stazxr.zblog.appearance.domain.dto.query.ThemePageQueryDto;
import com.github.stazxr.zblog.appearance.domain.dto.query.ThemeQueryDto;
import com.github.stazxr.zblog.appearance.domain.entity.Theme;
import com.github.stazxr.zblog.appearance.domain.entity.ThemePage;
import com.github.stazxr.zblog.appearance.domain.enums.ThemeOwnerType;
import com.github.stazxr.zblog.appearance.domain.vo.ThemePageVo;
import com.github.stazxr.zblog.appearance.domain.vo.ThemeVo;
import com.github.stazxr.zblog.appearance.error.ThemeErrorCode;
import com.github.stazxr.zblog.appearance.mapper.ThemeMapper;
import com.github.stazxr.zblog.appearance.mapper.ThemePageMapper;
import com.github.stazxr.zblog.appearance.service.ThemeService;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 主题管理业务实现层
 *
 * @author SunTao
 * @since 2026-06-14
 */
@Service
public class ThemeServiceImpl extends BaseServiceImpl<ThemeMapper, Theme> implements ThemeService {
    /** 主题封面文件业务类型 */
    private static final int THEME_IMG = 12;

    /** 主题页面文件业务类型 */
    private static final int THEME_PAGE_IMG = 13;

    private final ThemeConverter themeConverter;

    private final ThemePageConverter themePageConverter;

    private final ThemePageMapper themePageMapper;

    private final FileApi fileApi;


    public ThemeServiceImpl(ThemeConverter themeConverter,
            ThemePageConverter themePageConverter,
            ThemePageMapper themePageMapper,
            FileApi fileApi) {
        this.themeConverter = themeConverter;
        this.themePageConverter = themePageConverter;
        this.themePageMapper = themePageMapper;
        this.fileApi = fileApi;
    }

    /**
     * 分页查询主题列表
     *
     * @param queryDto 查询参数
     * @return IPage<ThemeVo>
     */
    @Override
    public IPage<ThemeVo> queryThemeListByPage(ThemeQueryDto queryDto) {
        // 参数检查
        queryDto.checkPage();
        if (StringUtils.isNotBlank(queryDto.getThemeName())) {
            queryDto.setThemeName(queryDto.getThemeName().trim());
        }
        if (StringUtils.isNotBlank(queryDto.getOwnerName())) {
            queryDto.setOwnerName(queryDto.getOwnerName().trim());
        }

        // 分页查询
        Page<ThemeVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return baseMapper.selectThemeList(page, queryDto);
    }

    /**
     * 查询主题详情
     *
     * @param themeId 主题id
     * @return ThemeVo
     */
    @Override
    public ThemeVo queryThemeDetail(Long themeId) {
        ThemeVo themeVo = baseMapper.selectThemeDetail(themeId);
        if (themeVo != null) {
            List<ThemePageVo> pageList = themePageMapper.selectThemePage(themeId);
            themeVo.setPageList(pageList);
        }
        return ThrowUtils.requireNonNull(themeVo, BaseErrorCode.ECOREA001);
    }

    /**
     * 新增主题
     *
     * @param themeDto 主题信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTheme(ThemeDto themeDto) {
        // 获取主题信息
        Theme theme = themeConverter.dtoToEntity(themeDto);
        // 新增时，不允许传入 ThemeId
        ThrowUtils.when(theme.getId() != null).system(BaseErrorCode.SCOREB001);
        // 主题信息检查
        checkTheme(theme);
        // 检查图片
        Long themeId = SequenceUtils.getId();
        if (themeDto.getPreviewCoverId() != null) {
            insertThemeImage(themeId, themeDto.getPreviewCoverId());
        }
        // 设置默认信息
        theme.setId(themeId);
        theme.setIsActive(false);
        theme.setIsDefault(false);
        theme.setOwnerType(ThemeOwnerType.USER);
        theme.setOwnerId(SecurityUtils.getLoginId());
        // 新增主题
        ThrowUtils.when(!save(theme)).system(BaseErrorCode.SCOREA001);
    }

    /**
     * 编辑主题
     *
     * @param themeDto 主题信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editTheme(ThemeDto themeDto) {
        // 获取主题信息
        Theme theme = themeConverter.dtoToEntity(themeDto);
        // 判断主题是否存在
        Theme dbTheme = baseMapper.selectById(theme.getId());
        ThrowUtils.throwIfNull(dbTheme, BaseErrorCode.ECOREA001);
        // 主题信息检查
        checkTheme(theme);
        // 编辑主题
        theme.setUpdateUser(SecurityUtils.getLoginId());
        theme.setUpdateTime(LocalDateTime.now());
        ThrowUtils.throwIf(theme.getVersion() == null || !baseMapper.updateThemeBaseInfo(theme), BaseErrorCode.ECOREA005);
        // 检查图片
        if (themeDto.getPreviewCoverId() != null) {
            if (StringUtils.isBlank(dbTheme.getPreviewCover()) || !dbTheme.getPreviewCover().equals(theme.getPreviewCover())) {
                deleteThemeImage(theme.getId());
                insertThemeImage(theme.getId(), themeDto.getPreviewCoverId());
            }
        } else {
            if (StringUtils.isBlank(themeDto.getPreviewCover())) {
                deleteThemeImage(theme.getId());
            }
        }
    }

    /**
     * 设置用户主题状态
     *
     * @param themeStatusDto 主题状态信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editUserThemeStatus(ThemeStatusDto themeStatusDto) {
        // 判断主题是否存在
        Theme dbTheme = baseMapper.selectById(themeStatusDto.getThemeId());
        ThrowUtils.throwIfNull(dbTheme, BaseErrorCode.ECOREA001);
        // 只允许编辑用户主题状态
        ThrowUtils.throwIf(!ThemeOwnerType.USER.equals(dbTheme.getOwnerType()), ThemeErrorCode.ETHEMA002);
        // 只允许编辑自己的主题
        Long loginId = SecurityUtils.getLoginId();
        ThrowUtils.throwIf(!loginId.equals(dbTheme.getOwnerId()), ThemeErrorCode.ETHEMA004);
        if (themeStatusDto.getStatus() && !Boolean.TRUE.equals(dbTheme.getIsActive())) {
            baseMapper.lockThemeGroup(dbTheme);
            // 将主题修改为已激活状态，需要将当前激活的主题置为未激活状态，用户名下每个类别只能有一个激活态的主题
            baseMapper.inactiveUserTheme(dbTheme.getThemeType(), dbTheme.getOwnerId());
        }

        ThrowUtils.throwIf(baseMapper.updateUserThemeStatus(themeStatusDto.getThemeId(), themeStatusDto.getStatus(),
                themeStatusDto.getVersion()) != 1, BaseErrorCode.ECOREA005);
    }

    /**
     * 设置系统主题状态
     *
     * @param themeStatusDto 主题状态信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editSystemThemeStatus(ThemeStatusDto themeStatusDto) {
        // 判断主题是否存在
        Theme dbTheme = baseMapper.selectById(themeStatusDto.getThemeId());
        ThrowUtils.throwIfNull(dbTheme, BaseErrorCode.ECOREA001);
        // 只允许编辑系统主题状态
        ThrowUtils.throwIf(!ThemeOwnerType.SYSTEM.equals(dbTheme.getOwnerType()), ThemeErrorCode.ETHEMA003);
        if (themeStatusDto.getStatus() && !Boolean.TRUE.equals(dbTheme.getIsDefault())) {
            baseMapper.lockThemeGroup(dbTheme);
            // 将主题修改为普通主题，系统主题每个类别下只能有一个默认主题
            baseMapper.inactiveSystemTheme(dbTheme.getThemeType());
        }

        ThrowUtils.throwIf(baseMapper.updateSystemThemeStatus(themeStatusDto.getThemeId(), themeStatusDto.getStatus(),
                themeStatusDto.getVersion()) != 1, BaseErrorCode.ECOREA005);
    }

    /**
     * 升级用户主题为系统主题
     *
     * @param themeId 主题id
     */
    @Override
    public void upgradeTheme(Long themeId) {
        // 判断主题是否存在
        Theme dbTheme = baseMapper.selectById(themeId);
        ThrowUtils.throwIfNull(dbTheme, BaseErrorCode.ECOREA001);
        // 只允许升级用户主题
        ThrowUtils.throwIf(!ThemeOwnerType.USER.equals(dbTheme.getOwnerType()), ThemeErrorCode.ETHEMA005);
        ThrowUtils.throwIf(baseMapper.upgradeTheme(themeId) != 1, BaseErrorCode.ECOREA005);
    }

    /**
     * 删除主题
     *
     * @param themeId 主题id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTheme(Long themeId) {
        // 判断主题是否存在
        Theme dbTheme = baseMapper.selectById(themeId);
        ThrowUtils.throwIfNull(dbTheme, BaseErrorCode.ECOREA001);
        // 删除主题
        ThrowUtils.when(!removeById(themeId)).system(BaseErrorCode.SCOREA003);
        deleteThemeImage(themeId);
        List<ThemePageVo> themePageVos = themePageMapper.selectThemePage(themeId);
        for (ThemePageVo themePageVo : themePageVos) {
            deleteThemePageImage(themePageVo.getId());
        }
        themePageMapper.deleteByThemeId(themeId);
    }

    /**
     * 查询主题页面配置列表
     *
     * @param queryDto 查询参数
     * @return List<ThemePageVo>
     */
    @Override
    public List<ThemePageVo> queryThemePageList(ThemePageQueryDto queryDto) {
        return themePageMapper.selectThemePage(queryDto.getThemeId());
    }

    /**
     * 查询主题页面详情
     *
     * @param themePageId 主题页面id
     * @return ThemePageVo
     */
    @Override
    public ThemePageVo queryThemePageDetail(Long themePageId) {
        ThemePageVo themePageVo = themePageMapper.selectThemePageDetail(themePageId);
        return ThrowUtils.requireNonNull(themePageVo, BaseErrorCode.ECOREA001);
    }

    /**
     * 新增主题页面
     *
     * @param themePageDto 主题页面信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addThemePage(ThemePageDto themePageDto) {
        // 获取主题页面信息
        ThemePage themePage = themePageConverter.dtoToEntity(themePageDto);
        // 新增时，不允许传入 ThemePageId
        ThrowUtils.when(themePageDto.getId() != null).system(BaseErrorCode.SCOREB001);
        // 检查图片
        ThrowUtils.throwIfNull(themePageDto.getPageCoverId(), ThemeErrorCode.ETHEMA006);
        Long themePageId = SequenceUtils.getId();
        insertThemePageImage(themePageId, themePageDto.getPageCoverId());
        themePage.setId(themePageId);
        // 新增主题页面
        ThrowUtils.when(themePageMapper.insert(themePage) != 1).system(BaseErrorCode.SCOREA001);
    }

    /**
     * 编辑主题页面
     *
     * @param themePageDto 主题页面信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editThemePage(ThemePageDto themePageDto) {
        // 获取主题页面信息
        ThemePage themePage = themePageConverter.dtoToEntity(themePageDto);
        // 判断主题页面是否存在
        ThemePage dbThemePage = themePageMapper.selectById(themePage.getId());
        ThrowUtils.throwIfNull(dbThemePage, BaseErrorCode.ECOREA001);
        // 检查图片
        ThrowUtils.throwIfBlank(themePageDto.getPageCover(), ThemeErrorCode.ETHEMA006);
        // 编辑主题页面
        ThrowUtils.throwIf(themePage.getVersion() == null || themePageMapper.updateById(themePage) != 1, BaseErrorCode.ECOREA005);
        if (themePageDto.getPageCoverId() != null) {
            deleteThemePageImage(themePage.getId());
            insertThemePageImage(themePage.getId(), themePageDto.getPageCoverId());
        }
    }

    /**
     * 删除主题页面
     *
     * @param themePageId 主题页面id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteThemePage(Long themePageId) {
        // 判断主题页面是否存在
        ThemePage dbThemePage = themePageMapper.selectById(themePageId);
        ThrowUtils.throwIfNull(dbThemePage, BaseErrorCode.ECOREA001);
        // 删除主题页面
        ThrowUtils.when(themePageMapper.deleteById(themePageId) != 1).system(BaseErrorCode.SCOREA003);
        deleteThemePageImage(themePageId);
    }

    private void checkTheme(Theme theme) {
        theme.setThemeName(theme.getThemeName().trim());
        boolean exists = existsByField(Theme::getThemeName, theme.getThemeName(), Theme::getId, theme.getId());
        ThrowUtils.throwIf(exists, ThemeErrorCode.ETHEMA001);
    }

    private void insertThemeImage(Long themeId, Long previewCoverId) {
        fileApi.bind(previewCoverId, themeId, THEME_IMG);
    }

    private void deleteThemeImage(Long themeId) {
        fileApi.removeUnshared(themeId, THEME_IMG);
    }

    private void insertThemePageImage(Long themePageId, Long pageCoverId) {
        fileApi.bind(pageCoverId, themePageId, THEME_PAGE_IMG);
    }

    private void deleteThemePageImage(Long themePageId) {
        fileApi.removeUnshared(themePageId, THEME_PAGE_IMG);
    }
}
