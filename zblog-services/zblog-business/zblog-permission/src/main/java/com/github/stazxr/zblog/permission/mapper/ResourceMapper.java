package com.github.stazxr.zblog.permission.mapper;

import com.github.stazxr.zblog.foundation.router.Resource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资源管理数据层
 *
 * @author SunTao
 * @since 2025-07-06
 */
@Mapper
public interface ResourceMapper {
    /**
     * 在当前事务内锁定资源同步行，提交或回滚时释放。
     *
     * @return 同步行 ID，未初始化时为 null
     */
    Integer lockForSync();

    /**
     * 根据资源请求地址和资源请求方式查找资源
     *
     * @param requestUri    资源请求地址
     * @param requestMethod 资源请求方式
     * @return Resource
     */
    Resource selectByUriAndMethod(@Param("requestUri") String requestUri, @Param("requestMethod") String requestMethod);

    /**
     * 删除所有资源信息
     */
    void deleteAll();

    /**
     * 批量插入资源列表
     *
     * @param resources 资源列表
     */
    void insertBatch(@Param("resources") List<Resource> resources);

    /**
     * 查询参与资源关联的未删除权限编码
     */
    List<String> selectPermissionCodes();
}
