package com.github.stazxr.zblog.category.service.impl;

import com.github.stazxr.zblog.file.api.FileApi;
import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.category.converter.CategoryConverter;
import com.github.stazxr.zblog.category.domain.dto.CategoryDto;
import com.github.stazxr.zblog.category.domain.dto.query.CategoryQueryDto;
import com.github.stazxr.zblog.category.domain.entity.Category;
import com.github.stazxr.zblog.category.error.CategoryErrorCode;
import com.github.stazxr.zblog.category.domain.vo.CategoryVo;
import com.github.stazxr.zblog.category.mapper.CategoryMapper;
import com.github.stazxr.zblog.category.service.CategoryService;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.math.MathUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 分类管理业务实现层
 *
 * @author SunTao
 * @since 2021-01-17
 */
@Service
public class CategoryServiceImpl extends BaseServiceImpl<CategoryMapper, Category> implements CategoryService {
    private static final int CATEGORY_IMG = 11;

    private final CategoryConverter categoryConverter;

    private final FileApi fileApi;

    public CategoryServiceImpl(CategoryConverter categoryConverter,
            FileApi fileApi) {
        this.categoryConverter = categoryConverter;
        this.fileApi = fileApi;
    }


    /**
     * 查询分类树列表
     *
     * @param queryDto 查询参数
     * @return List<CategoryVo>
     */
    @Override
    public List<CategoryVo> queryCategoryTree(CategoryQueryDto queryDto) {
        // 参数检查
        if (StringUtils.isNotBlank(queryDto.getName())) {
            queryDto.setName(queryDto.getName().trim());
        }
        if (StringUtils.isNotBlank(queryDto.getSlug())) {
            queryDto.setSlug(queryDto.getSlug().trim());
        }

        // 查询分类列表
        List<CategoryVo> categoryVos = baseMapper.selectCategoryList(queryDto);

        // 按 PID 对分类进行分组
        Map<Long, List<CategoryVo>> categoryPidGroupMap = categoryVos.stream().collect(
            Collectors.groupingBy(CategoryVo::getPid)
        );

        // 构建分类树
        List<CategoryVo> result = new ArrayList<>();
        Map<Long, Set<Long>> pidIdsMap = parseCategoryPidGroupMap(categoryPidGroupMap);
        Set<Long> firstPid = MathUtils.calculateFirstPid(pidIdsMap);
        for (Long pid : firstPid) {
            List<CategoryVo> categoryList = categoryPidGroupMap.get(pid);
            fetchCategoryVoChildren(categoryList, categoryPidGroupMap);
            result.addAll(categoryList);
        }

        // 返回分类树
        return result;
    }

    /**
     * 查询一级分类列表
     *
     * @param queryDto 查询参数
     * @return List<CategoryVo>
     */
    @Override
    public List<CategoryVo> queryFirstCategoryList(CategoryQueryDto queryDto) {
        queryDto.setPid(0L);
        return baseMapper.selectCategoryList(queryDto);
    }

    /**
     * 查询分类详情
     *
     * @param categoryId 分类id
     * @return CategoryVo
     */
    @Override
    public CategoryVo queryCategoryDetail(Long categoryId) {
        CategoryVo categoryVo = baseMapper.selectCategoryDetail(categoryId);
        return ThrowUtils.requireNonNull(categoryVo, BaseErrorCode.ECOREA001);
    }

    /**
     * 新增分类
     *
     * @param categoryDto 分类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCategory(CategoryDto categoryDto) {
        // 获取分类信息
        Category category = categoryConverter.dtoToEntity(categoryDto);
        // 新增时，不允许传入 CategoryId
        ThrowUtils.when(category.getId() != null).system(BaseErrorCode.SCOREB001);
        // 分类信息检查
        checkCategory(category);
        // 检查图片
        category.setId(SequenceUtils.getId());
        if (categoryDto.getImageId() != null) {
            insertCategoryImage(category.getId(), categoryDto.getImageId());
        }
        // 新增分类
        ThrowUtils.when(!save(category)).system(BaseErrorCode.SCOREA001);
    }

    /**
     * 编辑分类
     *
     * @param categoryDto 分类
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editCategory(CategoryDto categoryDto) {
        // 获取分类信息
        Category category = categoryConverter.dtoToEntity(categoryDto);
        // 判断分类是否存在
        Category dbCategory = baseMapper.selectById(category.getId());
        ThrowUtils.throwIfNull(dbCategory, BaseErrorCode.ECOREA001);
        // 分类信息检查
        checkCategory(category);
        // 上级分类校验
        ThrowUtils.throwIf(dbCategory.getPid() == 0 && category.getPid() != 0, CategoryErrorCode.ECATEA006);
        ThrowUtils.throwIf(dbCategory.getPid() != 0 && category.getPid() == 0, CategoryErrorCode.ECATEA006);
        // 编辑分类
        ThrowUtils.throwIf(category.getVersion() == null || !updateById(category), BaseErrorCode.ECOREA005);
        // 检查图片
        if (categoryDto.getImageId() != null) {
            if (StringUtils.isBlank(dbCategory.getImageUrl()) || !dbCategory.getImageUrl().equals(category.getImageUrl())) {
                deleteCategoryImage(category.getId());
                insertCategoryImage(category.getId(), categoryDto.getImageId());
            }
        } else {
            if (StringUtils.isBlank(categoryDto.getImageUrl())) {
                deleteCategoryImage(category.getId());
            }
        }
    }

    /**
     * 删除分类
     *
     * @param categoryId 分类id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long categoryId) {
        // 判断分类是否存在
        CategoryVo dbCategory = queryCategoryDetail(categoryId);
        // 判断分类是否存在子分类
        ThrowUtils.when(dbCategory.getHasChildren()).service(CategoryErrorCode.ECATEA002);
        // 判断分类是否关联文章
        ThrowUtils.when(dbCategory.getArticleCount() > 0).service(CategoryErrorCode.ECATEA003);
        // 删除分类
        ThrowUtils.when(!removeById(categoryId)).system(BaseErrorCode.SCOREA003);
        deleteCategoryImage(categoryId);
    }

    private Map<Long, Set<Long>> parseCategoryPidGroupMap(Map<Long, List<CategoryVo>> categoryPidGroupMap) {
        Map<Long, Set<Long>> result = new HashMap<>(categoryPidGroupMap.size());
        for (Long pid : categoryPidGroupMap.keySet()) {
            Set<Long> ids = new HashSet<>();
            for (CategoryVo categoryVo : categoryPidGroupMap.get(pid)) {
                ids.add(categoryVo.getId());
            }
            result.put(pid, ids);
        }
        return result;
    }

    private void fetchCategoryVoChildren(List<CategoryVo> categoryList, Map<Long, List<CategoryVo>> categoryPidGroupMap) {
        if (categoryList != null && !categoryList.isEmpty()) {
            for (CategoryVo category : categoryList) {
                List<CategoryVo> childrenList = categoryPidGroupMap.get(category.getId());
                fetchCategoryVoChildren(childrenList, categoryPidGroupMap);
                category.setChildren(childrenList);
            }
        }
    }

    private void checkCategory(Category category) {
        // 检查分类名称
        category.setName(category.getName().trim());
        ThrowUtils.when(existsByField(Category::getName, category.getName(), Category::getId, category.getId())).service(CategoryErrorCode.ECATEA000);

        // 检查路径标识
        category.setSlug(category.getSlug().trim());
        ThrowUtils.throwIf(existsByField(Category::getSlug, category.getSlug(), Category::getId, category.getId()), CategoryErrorCode.ECATEA001);

        if (category.getPid() != 0) {
            // 非一级分类，判断上级分类是否存在
            Category parentCategory = baseMapper.selectById(category.getPid());
            ThrowUtils.throwIfNull(parentCategory, CategoryErrorCode.ECATEA004);
            ThrowUtils.throwIf(parentCategory.getPid() != 0, CategoryErrorCode.ECATEA005);
        }
    }

    private void insertCategoryImage(Long categoryId, Long imageId) {
        fileApi.bind(imageId, categoryId, CATEGORY_IMG);
    }

    private void deleteCategoryImage(Long categoryId) {
        fileApi.removeUnshared(categoryId, CATEGORY_IMG);
    }

}
