package com.github.stazxr.zblog.user.service.impl;

import com.github.stazxr.zblog.user.api.LoginLogApi;
import com.github.stazxr.zblog.log.domain.entity.LogHistory;
import com.github.stazxr.zblog.user.domain.vo.LoginFailureVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.user.domain.dto.query.UserLoginLogQueryDto;
import com.github.stazxr.zblog.user.domain.vo.UserLoginLogVo;
import com.github.stazxr.zblog.user.mapper.UserLoginLogMapper;
import com.github.stazxr.zblog.user.service.UserLoginLogService;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.log.util.LogExcelWriter;
import com.github.stazxr.zblog.util.time.DateUtils;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录日志业务实现层
 *
 * @author SunTao
 * @since 2026-01-23
 */
@Service
public class UserLoginLogServiceImpl implements UserLoginLogService, LoginLogApi {
    private final UserLoginLogMapper userLoginLogMapper;

    public UserLoginLogServiceImpl(UserLoginLogMapper userLoginLogMapper) {
        this.userLoginLogMapper = userLoginLogMapper;
    }

    /**
     * 分页查询登录日志列表
     *
     * @param queryDto 查询参数
     * @return IPage<UserLoginLogVo>
     */
    @Override
    public IPage<UserLoginLogVo> pageUserLoginLogList(UserLoginLogQueryDto queryDto) {
        // 参数检查
        queryDto.checkPage();
        if (StringUtils.isNotBlank(queryDto.getUsername())) {
            queryDto.setUsername(queryDto.getUsername().trim());
        }
        // 分页查询
        Page<UserLoginLogVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return userLoginLogMapper.selectUserLoginLogList(page, queryDto);
    }

    /**
     * 导出登录日志
     *
     * @param queryDto 查询参数
     * @param response Response
     */
    @Override
    public void exportUserLoginLog(UserLoginLogQueryDto queryDto, HttpServletResponse response) {
        // 参数检查
        if (StringUtils.isNotBlank(queryDto.getUsername())) {
            queryDto.setUsername(queryDto.getUsername().trim());
        }
        // 查询并遍历数据
        LogExcelWriter.<UserLoginLogVo>write(response, page -> userLoginLogMapper.selectUserLoginLogList(page, queryDto), vo -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("登录用户", vo.getUsername());
            item.put("登录时间", DateUtils.format(vo.getLoginTime(), DateUtils.YMD_HMS_PATTERN));
            item.put("登录IP", vo.getLoginIp());
            item.put("登录地址", vo.getLoginAddress());
            item.put("登录平台", vo.getLoginPlatform());
            item.put("登录方式", parseLoginType(vo.getLoginType()));
            item.put("浏览器", vo.getLoginBrowser());
            item.put("浏览器版本", vo.getLoginBrowserVersion());
            item.put("登录结果", vo.getIsSuccess() ? "成功" : "失败");
            item.put("备注", vo.getRemark());
            return item;
        });
    }

    private Object parseLoginType(String loginType) {
        if (loginType != null) {
            switch (loginType) {
                case "LT00":
                    return "访客";
                case "LT01":
                    return "密码";
                case "LT02":
                    return "QQ互信";
                case "LT99":
                    return "未知";
                default:
                    return "-";
            }
        }
        return null;
    }

    @Override
    public List<LoginFailureVo> loginFailures(int minutes) {
        return userLoginLogMapper.loginFailures(minutes);
    }

    @Override
    public long countExpired(Map<String, Integer> policy) {
        return userLoginLogMapper.countExpired(policy);
    }

    @Override
    public List<Map<String, String>> selectExpired(Map<String, Integer> policy) {
        return userLoginLogMapper.selectExpired(policy);
    }

    @Override
    public int deleteArchived(List<LogHistory> keys) {
        return userLoginLogMapper.deleteArchived(keys);
    }
}
