package com.github.stazxr.zblog.content.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.stazxr.zblog.content.converter.ColumnConverter;
import com.github.stazxr.zblog.content.domain.dto.ArticleColumnDto;
import com.github.stazxr.zblog.content.domain.dto.ColumnDto;
import com.github.stazxr.zblog.content.domain.dto.query.ColumnQueryDto;
import com.github.stazxr.zblog.content.domain.entity.Article;
import com.github.stazxr.zblog.content.domain.entity.ArticleColumn;
import com.github.stazxr.zblog.content.domain.entity.Column;
import com.github.stazxr.zblog.content.domain.enums.ArticleDeleteFlag;
import com.github.stazxr.zblog.content.domain.enums.ArticleStatus;
import com.github.stazxr.zblog.content.domain.error.ColumnErrorCode;
import com.github.stazxr.zblog.content.domain.vo.ArticleColumnVo;
import com.github.stazxr.zblog.content.domain.vo.ColumnVo;
import com.github.stazxr.zblog.content.mapper.ArticleColumnMapper;
import com.github.stazxr.zblog.content.mapper.ArticleMapper;
import com.github.stazxr.zblog.content.mapper.ColumnMapper;
import com.github.stazxr.zblog.content.service.ColumnService;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.util.StringUtils;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class ColumnServiceImpl extends ServiceImpl<ColumnMapper, Column> implements ColumnService {
    private final ArticleColumnMapper articleColumnMapper;

    private final ArticleMapper articleMapper;

    private final ColumnConverter columnConverter;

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
        // 编辑专栏
        ThrowUtils.when(!updateById(column)).system(BaseErrorCode.SCOREA002);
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
        column.setName(column.getName().trim());
        column.setSlug(column.getSlug().trim());
        column.setDescription(column.getDescription() == null ? "" : column.getDescription().trim());
        ThrowUtils.throwIf(baseMapper.existsColumnName(column), ColumnErrorCode.ECOLUA000);
        ThrowUtils.throwIf(baseMapper.existsColumnSlug(column), ColumnErrorCode.ECOLUA001);
        ThrowUtils.throwIf(column.getEnabled() && articleColumns.isEmpty(), ColumnErrorCode.ECOLUA002);
    }

    // 校验文章可见性，按提交顺序保存目录标题，未指定时沿用已发布标题
    private void saveArticles(Long columnId, List<ArticleColumnDto> articles) {
        articleColumnMapper.deleteByColumnId(columnId);
        if (articles.isEmpty()) {
            return;
        }

        Set<Long> ids = new LinkedHashSet<>();
        List<ArticleColumn> items = new ArrayList<>();
        for (ArticleColumnDto article : articles) {
            Long articleId = article.getArticleId();
            String articleTitle = article.getArticleTitle();

            ThrowUtils.throwIf(articleId == null, ColumnErrorCode.ECOLUA003);
            ThrowUtils.throwIf(StringUtils.isBlank(articleTitle), ColumnErrorCode.ECOLUA004);

            Article dbArticle = articleMapper.selectById(articleId);
            ThrowUtils.throwIf(dbArticle == null
                    || !ArticleDeleteFlag.DEFAULT.getValue().equals(dbArticle.getDeleteFlag())
                    || ArticleStatus.OFFLINE.getValue().equals(dbArticle.getArticleStatus()),
                    ColumnErrorCode.ECOLUA003);
            ThrowUtils.throwIf(!ids.add(articleId), ColumnErrorCode.ECOLUA005);

            ArticleColumn item = new ArticleColumn();
            item.setId(SequenceUtils.getId());
            item.setColumnId(columnId);
            item.setArticleId(articleId);
            item.setArticleTitle(articleTitle.trim());
            item.setSort(items.size() + 1);
            items.add(item);
        }

        ThrowUtils.when(articleColumnMapper.insertRelations(items) != items.size()).system(BaseErrorCode.SCOREA001);
    }
}
