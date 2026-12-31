package com.github.stazxr.zblog.category.mapper;

import com.github.stazxr.zblog.category.domain.dto.query.CategoryQueryDto;
import com.github.stazxr.zblog.category.domain.entity.Category;
import com.github.stazxr.zblog.category.domain.vo.CategoryVo;
import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分类管理数据层
 *
 * @author SunTao
 * @since 2021-01-17
 */
public interface CategoryMapper extends BaseMapper<Category> {
    /**
     * 查询分类列表
     *
     * @param queryDto 查询参数
     * @return List<CategoryVo>
     */
    List<CategoryVo> selectCategoryList(CategoryQueryDto queryDto);

    /**
     * 查询分类详情
     *
     * @param categoryId 分类id
     * @return CategoryVo
     */
    CategoryVo selectCategoryDetail(@Param("categoryId") Long categoryId);
}
