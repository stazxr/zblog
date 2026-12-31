package com.github.stazxr.zblog.column.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.column.converter.ColumnConverter;
import com.github.stazxr.zblog.column.domain.dto.ArticleColumnDto;
import com.github.stazxr.zblog.column.domain.dto.ColumnDto;
import com.github.stazxr.zblog.column.domain.dto.query.ColumnQueryDto;
import com.github.stazxr.zblog.column.domain.entity.ArticleColumn;
import com.github.stazxr.zblog.column.domain.entity.Column;
import com.github.stazxr.zblog.column.error.ColumnErrorCode;
import com.github.stazxr.zblog.column.domain.vo.ArticleColumnVo;
import com.github.stazxr.zblog.column.domain.vo.ColumnVo;
import com.github.stazxr.zblog.column.mapper.ArticleColumnMapper;
import com.github.stazxr.zblog.column.spi.ColumnArticleProvider;
import com.github.stazxr.zblog.column.mapper.ColumnMapper;
import com.github.stazxr.zblog.column.service.ColumnService;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 专栏管理业务实现层
 */
@Service
public class ColumnServiceImpl extends BaseServiceImpl<ColumnMapper, Column> implements ColumnService {
    private final ArticleColumnMapper articleColumnMapper;

    private final ColumnArticleProvider articleProvider;

    private final ColumnConverter columnConverter;

    public ColumnServiceImpl(ArticleColumnMapper articleColumnMapper,
            ColumnArticleProvider articleProvider,
            ColumnConverter columnConverter) {
        this.articleColumnMapper = articleColumnMapper;
        this.articleProvider = articleProvider;
        this.columnConverter = columnConverter;
    }

    /**
     * 分页查询专栏列表
     *
     * @param queryDto 查询参数
     * @return IPage<ColumnVo>
     */
    @Override
    public IPage<ColumnVo> queryColumnListByPage(ColumnQueryDto queryDto) {
        // 参数检查
        queryDto.checkPage();
        if (StringUtils.isNotBlank(queryDto.getName())) {
            queryDto.setName(queryDto.getName().trim());
        }
        if (StringUtils.isNotBlank(queryDto.getSlug())) {
            queryDto.setSlug(queryDto.getSlug().trim());
        }
        // 分页查询
        Page<ColumnVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return baseMapper.selectColumnList(page, queryDto);
    }

    /**
     * 查询专栏详情
     *
     * @param columnId 专栏id
     * @return ColumnVo
     */
    @Override
    @Transactional(readOnly = true)
    public ColumnVo queryColumnDetail(Long columnId) {
        ColumnVo column = baseMapper.selectColumnDetail(columnId);
        ThrowUtils.throwIfNull(column, BaseErrorCode.ECOREA001);
        List<ArticleColumnVo> articles = articleColumnMapper.selectColumnArticles(columnId);
        column.setArticleList(articles);
        column.setArticleCount(articles.size());
        return column;
    }

    /**
     * 新增专栏
     *
     * @param columnDto 专栏信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addColumn(ColumnDto columnDto) {
        // 获取专栏信息
        Column column = columnConverter.dtoToEntity(columnDto);
        // 专栏信息检查
        checkColumn(column, columnDto.getArticleList());
        // 新增专栏
        ThrowUtils.when(!save(column)).system(BaseErrorCode.SCOREA001);
        // 保存专栏文章信息
        saveArticles(column.getId(), columnDto.getArticleList());
    }

    /**
     * 编辑专栏
     *
     * @param columnDto 专栏信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editColumn(ColumnDto columnDto) {
        // 获取专栏信息
        Column column = columnConverter.dtoToEntity(columnDto);
        // 判断专栏是否存在
        Column dbColumn = baseMapper.selectById(columnDto.getId());
        ThrowUtils.throwIfNull(dbColumn, BaseErrorCode.ECOREA001);
        // 专栏信息检查
        checkColumn(column, columnDto.getArticleList());
        // 使用客户端读取的版本执行乐观锁更新，冲突时保留原目录。
        ThrowUtils.throwIf(column.getVersion() == null || !updateById(column), ColumnErrorCode.ECOLUA007);
        // 保存专栏文章信息
        saveArticles(column.getId(), columnDto.getArticleList());
    }

    /**
     * 删除专栏
     *
     * @param columnId 专栏ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteColumn(Long columnId) {
        // 判断专栏是否存在
        Column dbColumn = baseMapper.selectById(columnId);
        ThrowUtils.throwIfNull(dbColumn, BaseErrorCode.ECOREA001);
        // 删除专栏
        ThrowUtils.when(!removeById(columnId)).system(BaseErrorCode.SCOREA003);
        // 删除专栏文章
        articleColumnMapper.deleteByColumnId(columnId);
    }

    private void checkColumn(Column column, List<ArticleColumnDto> articleColumns) {
        ThrowUtils.throwIfNull(articleColumns, ColumnErrorCode.ECOLUA002);
        for (ArticleColumnDto article : articleColumns) {
            ThrowUtils.throwIfNull(article, ColumnErrorCode.ECOLUA003);
        }
        column.setName(column.getName().trim());
        column.setSlug(column.getSlug().trim());
        column.setDescription(column.getDescription() == null ? "" : column.getDescription().trim());
        ThrowUtils.throwIf(baseMapper.existsColumnName(column), ColumnErrorCode.ECOLUA000);
        ThrowUtils.throwIf(baseMapper.existsColumnSlug(column), ColumnErrorCode.ECOLUA001);
        ThrowUtils.throwIf(column.getEnabled() && articleColumns.isEmpty(), ColumnErrorCode.ECOLUA002);
    }

    /**
     * 按提交顺序替换专栏目录，显式提交空列表时清空草稿目录。
     *
     * @param columnId 专栏 ID
     * @param articles 选文列表
     */
    private void saveArticles(Long columnId, List<ArticleColumnDto> articles) {
        Set<Long> ids = new LinkedHashSet<>();
        for (ArticleColumnDto article : articles) {
            ThrowUtils.throwIfNull(article.getArticleId(), ColumnErrorCode.ECOLUA003);
            ThrowUtils.throwIf(StringUtils.isBlank(article.getArticleTitle()), ColumnErrorCode.ECOLUA004);
            ThrowUtils.throwIf(!ids.add(article.getArticleId()), ColumnErrorCode.ECOLUA005);
        }
        if (!ids.isEmpty()) {
            ThrowUtils.throwIf(articleProvider.selectColumnCandidateIds(ids).size() != ids.size(), ColumnErrorCode.ECOLUA003);
        }

        articleColumnMapper.deleteByColumnId(columnId);
        if (ids.isEmpty()) {
            return;
        }
        List<ArticleColumn> items = new ArrayList<>(ids.size());
        for (ArticleColumnDto article : articles) {
            ArticleColumn item = new ArticleColumn();
            item.setId(SequenceUtils.getId());
            item.setColumnId(columnId);
            item.setArticleId(article.getArticleId());
            item.setArticleTitle(article.getArticleTitle().trim());
            item.setSort(items.size() + 1);
            items.add(item);
        }

        ThrowUtils.when(articleColumnMapper.insertRelations(items) != items.size()).system(BaseErrorCode.SCOREA001);
    }
}
