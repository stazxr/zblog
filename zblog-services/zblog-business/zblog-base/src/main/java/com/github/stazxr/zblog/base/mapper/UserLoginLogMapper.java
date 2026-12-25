package com.github.stazxr.zblog.base.mapper;

import com.github.stazxr.zblog.base.domain.vo.LoginFailureVo;
import com.github.stazxr.zblog.log.domain.entity.LogHistory;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.base.domain.dto.query.UserLoginLogQueryDto;
import com.github.stazxr.zblog.base.domain.entity.UserLoginLog;
import com.github.stazxr.zblog.base.domain.vo.UserLoginLogVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户登录日志数据层
 *
 * @author SunTao
 * @since 2025-10-17
 */
@Mapper
public interface UserLoginLogMapper extends BaseMapper<UserLoginLog> {

    /**
     * 分页查询登录日志列表
     *
     * @param page     分页参数
     * @param queryDto 查询参数
     * @return IPage<UserLoginLogVo>
     */
    IPage<UserLoginLogVo> selectUserLoginLogList(@Param("page") Page<UserLoginLogVo> page,
            @Param("query") UserLoginLogQueryDto queryDto);

    /** 按地址汇总失败登录次数。 */
    List<LoginFailureVo> loginFailures(@Param("minutes") int minutes);

    /** 统计到期记录。 */
    long countExpired(@Param("policy") Map<String,Integer> policy);

    /** 读取一批到期快照。 */
    List<Map<String,String>> selectExpired(@Param("policy") Map<String,Integer> policy);

    /** 仅删除已迁移的原始记录。 */
    int deleteArchived(@Param("keys") List<LogHistory> keys);
}
