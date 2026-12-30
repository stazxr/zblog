package com.github.stazxr.zblog.base.service.impl;

import com.github.stazxr.zblog.log.annotation.AuditChange;
import com.github.stazxr.zblog.log.context.LogContext;

import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.notify.mail.MailReceiver;
import com.github.stazxr.zblog.foundation.security.SecurityExtProperties;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.foundation.security.cache.SecurityUserCache;
import com.github.stazxr.zblog.foundation.security.core.SecurityUser;
import com.github.stazxr.zblog.foundation.security.core.UserStatus;
import com.github.stazxr.zblog.foundation.security.core.UserType;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.base.converter.UserConverter;
import com.github.stazxr.zblog.base.domain.dto.UserDto;
import com.github.stazxr.zblog.base.domain.dto.query.UserQueryDto;
import com.github.stazxr.zblog.base.domain.entity.Role;
import com.github.stazxr.zblog.base.domain.entity.User;
import com.github.stazxr.zblog.base.domain.entity.UserLoginLog;
import com.github.stazxr.zblog.base.domain.entity.UserRoleRelation;
import com.github.stazxr.zblog.base.domain.enums.Gender;
import com.github.stazxr.zblog.base.domain.enums.LoginChan;
import com.github.stazxr.zblog.base.domain.enums.LoginType;
import com.github.stazxr.zblog.base.domain.enums.MailTemplate;
import com.github.stazxr.zblog.base.domain.error.UserErrorCode;
import com.github.stazxr.zblog.base.domain.vo.UserVo;
import com.github.stazxr.zblog.base.mapper.UserLoginLogMapper;
import com.github.stazxr.zblog.base.mapper.UserMapper;
import com.github.stazxr.zblog.base.mapper.UserRoleMapper;
import com.github.stazxr.zblog.base.service.UserService;
import com.github.stazxr.zblog.base.util.MailTemplateSender;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.util.RegexUtils;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.UuidUtils;
import com.github.stazxr.zblog.util.net.IpRegionUtils;
import com.github.stazxr.zblog.util.net.IpUtils;
import com.github.stazxr.zblog.util.time.DateUtils;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 用户管理业务实现层
 *
 * @author SunTao
 * @since 2020-11-15
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    private final com.github.stazxr.zblog.base.operations.PolicyService policies;
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserMapper userMapper;

    private final UserConverter userConverter;

    private final UserLoginLogMapper userLoginLogMapper;

    private final UserRoleMapper userRoleMapper;

    private final PasswordEncoder passwordEncoder;

    private final SecurityExtProperties securityExtProperties;

    private final MailTemplateSender mailTemplateSender;

    /**
     * 根据 {@code userId} 查询用户信息。
     *
     * @param userId 用户 ID
     * @return 用户的 {@link SecurityUser} 实例
     */
    @Override
    public SecurityUser loadUserInfo(String userId) {
        // 根据用户ID查询用户信息
        ThrowUtils.when(StringUtils.isBlank(userId)).system(BaseErrorCode.SCOREB000);
        User user = userMapper.selectUserById(Long.parseLong(userId));
        ThrowUtils.throwIfNull(user, UserErrorCode.EUSERA008);
        loadUserAuthorities(user);
        return user;
    }

    /**
     * 根据用户名 {@code username} 登录并返回登录用户信息。
     *
     * @param username 用户名
     * @return 用户的 {@link SecurityUser} 实例
     */
    @Override
    public SecurityUser loginWithUsername(String username) {
        // 登录认证必须读取最新的密码和账号状态
        User user = userMapper.selectUserByUsername(username);
        if (user != null) {
            loadUserAuthorities(user);
        }
        return user;
    }

    /**
     * 更新用户的登录信息。
     *
     * @param username 用户名
     * @param type     用户登录类型
     * @param request  用户的请求信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserLoginInfo(String username, int type, HttpServletRequest request) {
        // 获取用户信息
        User user = userMapper.selectUserByUsername(username);
        ThrowUtils.throwIfNull(user, UserErrorCode.EUSERA008);
        Long userId = user.getId();
        // 获取代理信息
        String loginIp = IpUtils.getTrustedIp(request);
        String ua = IpUtils.getUserAgent(request);
        UserAgent userAgent = UserAgentUtil.parse(ua);
        // 获取用户登录信息
        UserLoginLog loginLog = new UserLoginLog();
        LocalDateTime loginTime = LocalDateTime.now();
        loginLog.setId(SequenceUtils.getId());
        loginLog.setUserId(userId);
        loginLog.setLoginTime(loginTime);
        loginLog.setLoginIp(loginIp);
        loginLog.setLoginChan(userAgent.isMobile() ? LoginChan.MOBILE.getChan() : LoginChan.PC.getChan());
        loginLog.setLoginAddress(IpRegionUtils.getRegion(loginIp));
        loginLog.setLoginBrowser(userAgent.getBrowser().getName());
        loginLog.setLoginBrowserVersion(userAgent.getVersion());
        loginLog.setLoginPlatform(userAgent.getPlatform().getName());
        loginLog.setUserAgent(ua);
        loginLog.setCreateDate(DateUtils.formatNow(DateUtils.YMD_PATTERN));
        loginLog.setCreateTime(DateUtils.formatNow(DateUtils.YMD_HMS_PATTERN));
        // 记录用户登录信息
        if (type == 1) {
            // 密码登录成功
            loginLog.setLoginType(LoginType.PASSWORD.getType());
            loginLog.setIsSuccess(true);
            loginLog.setRemark("用户登录成功");
            userMapper.updateLoginInfoWhenSuccess(userId, loginTime);
        } else if (type == 2) {
            // 登录失败，使用了错误的密码
            loginLog.setLoginType(LoginType.PASSWORD.getType());
            loginLog.setIsSuccess(false);
            loginLog.setRemark("用户登录失败，使用了错误的密码");
            SecurityExtProperties.UserLockConfig lockConfig = securityExtProperties.getLockConfig();
            com.fasterxml.jackson.databind.JsonNode rules = policies.system();
            LocalDateTime lockedExpireTime = LocalDateTime.now().plus(rules.has("lockMinutes")
                ? java.time.Duration.ofMinutes(rules.get("lockMinutes").asInt()) : lockConfig.getLockDuration());
            int maxFailCount = rules.path("maxFailCount").asInt(lockConfig.getMaxFailCount());
            if (UserStatus.LOCKED.getStatus().equals(user.getUserStatus()) && user.isAccountNonLocked()) {
                // 用户状态为已锁定，但是校验逻辑为非锁定状态
                boolean locked = maxFailCount == 1;
                userMapper.resetLoginInfoWhenFailed(userId, locked, lockedExpireTime);
            } else {
                userMapper.updateLoginInfoWhenFailed(userId, maxFailCount, lockedExpireTime);
            }
        } else {
            // 有其他场景后续在扩展，目前默认为 UNKNOWN
            loginLog.setLoginType(LoginType.UNKNOWN.getType());
            loginLog.setIsSuccess(false);
        }

        // 数据入库
        userLoginLogMapper.insert(loginLog);
    }

    /**
     * 分页查询用户列表
     *
     * @param queryDto 查询参数
     * @return PageInfo<UserVo>
     */
    @Override
    public IPage<UserVo> queryUserListByPage(UserQueryDto queryDto) {
        // 参数检查
        queryDto.checkPage();
        if (StringUtils.isNotBlank(queryDto.getUsername())) {
            queryDto.setUsername(queryDto.getUsername().trim());
        }
        if (StringUtils.isNotBlank(queryDto.getNickname())) {
            queryDto.setNickname(queryDto.getNickname().trim());
        }
        if (StringUtils.isNotBlank(queryDto.getEmail())) {
            queryDto.setEmail(queryDto.getEmail().trim());
        }
        if (StringUtils.isNotBlank(queryDto.getLoginAddress())) {
            queryDto.setLoginAddress(queryDto.getLoginAddress().trim());
        }
        // 分页查询
        Page<UserVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return userMapper.selectUserList(page, queryDto);
    }

    /**
     * 查询用户详情
     *
     * @param userId 用户序列
     * @return UserVo
     */
    @Override
    public UserVo queryUserDetail(Long userId) {
        UserVo userVo = userMapper.selectUserDetail(userId);
        return ThrowUtils.requireNonNull(userVo, BaseErrorCode.ECOREA001);
    }

    /**
     * 新增用户
     *
     * @param userDto 用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @AuditChange(module = "user", action = "新增", create = true)
    public void addUser(UserDto userDto) {
        // 获取用户信息
        User user = userConverter.dtoToEntity(userDto);
        // 新增时，不允许传入 UserId
        ThrowUtils.when(user.getId() != null).system(BaseErrorCode.SCOREB001);
        // 设置用户默认值
        Long userId = SequenceUtils.getId();
        user.setId(userId);
        user.setGender(Gender.HIDE.getType());
        user.setNickname(user.getUsername());
        String password = UuidUtils.gen8BitUuidStr().toLowerCase(Locale.ROOT);
        user.setPassword(passwordEncoder.encode(password));
        // 权限检查
        checkPermission(user);
        // 用户基本信息检查
        checkUser(user);
        // 新增用户
        ThrowUtils.when(!save(user)).system(BaseErrorCode.SCOREA001);
        LogContext.created(user.getId());
        // 保存角色信息
        insertUserRoleData(userId, userDto.getRoleIds(), false);
        // 邮件通知（邮件发送失败也回滚，因为没有人知道新用户密码是多少）
        sendAddUserNoticeEmail(user.getEmail(), user.getUsername(), password);
        log.info("add user {} success", user.getUsername());
    }

    /**
     * 编辑用户
     *
     * @param userDto 用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @AuditChange(module = "user", action = "编辑")
    public void editUser(UserDto userDto) {
        // 获取用户信息
        User user = userConverter.dtoToEntity(userDto);
        // 判断用户是否存在
        User dbUser = userMapper.selectUserById(user.getId());
        ThrowUtils.throwIfNull(dbUser, BaseErrorCode.ECOREA001);
        // 判断用户名是否被修改
        ThrowUtils.throwIfNonEquals(dbUser.getUsername(), user.getUsername(), UserErrorCode.EUSERA009);
        // 权限检查
        checkPermission(dbUser);
        // 用户信息检查
        checkUser(user);
        // 编辑用户
        ThrowUtils.throwIf(user.getVersion() == null || !updateById(user), BaseErrorCode.ECOREA005);
        // 保存角色信息
        insertUserRoleData(user.getId(), userDto.getRoleIds(), false);
        // 清除用户缓存信息
        SecurityUserCache.remove(String.valueOf(user.getId()));
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @AuditChange(module = "user", action = "删除", id = "")
    public void deleteUser(Long userId) {
        // 判断用户是否存在
        User dbUser = userMapper.selectUserById(userId);
        ThrowUtils.throwIfNull(dbUser, BaseErrorCode.ECOREA001);
        // 不允许删除自己
        SecurityUser loginUser = SecurityUtils.getLoginUser();
        ThrowUtils.when(userId.equals(loginUser.getId())).service(UserErrorCode.EUSERA007);
        // 权限检查
        checkPermission(dbUser);
        // 删除用户
        ThrowUtils.when(!removeById(userId)).system(BaseErrorCode.SCOREA003);
        // 删除角色信息
        insertUserRoleData(userId, null, true);
        // 清除用户缓存信息
        SecurityUserCache.remove(String.valueOf(userId));
    }

    private void checkUser(User user) {
        // 用户名检查
        String username = user.getUsername().trim();
        user.setUsername(username);
        ThrowUtils.throwIf(!RegexUtils.match(username, RegexUtils.Regex.USERNAME_REGEX), UserErrorCode.EUSERA001);
        ThrowUtils.throwIf(checkUsernameExist(user), UserErrorCode.EUSERA000);

        // 邮箱检查
        String email = user.getEmail().trim();
        user.setEmail(email);
        ThrowUtils.throwIf(!RegexUtils.match(email, RegexUtils.Regex.EMAIL_REGEX), UserErrorCode.EUSERA003);
        ThrowUtils.throwIf(checkEmailExist(user), UserErrorCode.EUSERA002);

        // 昵称检查
        AtomicInteger count = new AtomicInteger(1);
        while (checkNicknameExist(user)) {
            if (count.get() < Byte.MAX_VALUE) {
                user.setNickname(user.getNickname() + count.getAndIncrement());
            } else {
                ThrowUtils.service(UserErrorCode.EUSERA004);
            }
        }

        // 账号过期时间检查
        if (UserType.TEMP_USER.getType().equals(user.getUserType())) {
            ThrowUtils.throwIfNull(user.getExpireTime(), UserErrorCode.EUSERA005);
        } else {
            // BUGS: NULL字段不会被 mybatis 更新，暂不影响功能，忽略
            user.setExpireTime(null);
        }
    }

    private void checkPermission(User user) {
        // 获取当前登录用户信息
        SecurityUser loginUser = SecurityUtils.getLoginUser();
        Integer newUserType = user.getUserType();
        // 普通用户：无法新增或编辑管理员，系统用户
        if (UserType.NORMAL_USER.getType().equals(loginUser.getUserType())) {
            if (UserType.ADMIN_USER.getType().equals(newUserType) || UserType.SYSTEM_USER.getType().equals(newUserType)) {
                ThrowUtils.service(UserErrorCode.EUSERA006);
            }
        }
        // 临时用户：只能新增或编辑临时用户
        if (UserType.TEMP_USER.getType().equals(loginUser.getUserType())) {
            if (!UserType.TEMP_USER.getType().equals(newUserType)) {
                ThrowUtils.service(UserErrorCode.EUSERA006);
            }
        }
        // 测试用户（匿名用户）：只能新增或编辑测试用户
        if (UserType.TEST_USER.getType().equals(loginUser.getUserType())) {
            if (!UserType.TEST_USER.getType().equals(newUserType)) {
                ThrowUtils.service(UserErrorCode.EUSERA006);
            }
        }
    }

    private boolean checkEmailExist(User user) {
        if (user.getEmail() != null) {
            LambdaQueryWrapper<User> queryWrapper = queryBuild().eq(User::getEmail, user.getEmail());
            if (user.getId() != null) {
                queryWrapper.ne(User::getId, user.getId());
            }
            queryWrapper.eq(User::getDeleted, Boolean.FALSE);
            return userMapper.exists(queryWrapper);
        }
        return false;
    }

    private boolean checkUsernameExist(User user) {
        // 用户名全局唯一，不允许重复
        if (user.getUsername() != null) {
            LambdaQueryWrapper<User> queryWrapper = queryBuild().eq(User::getUsername, user.getUsername());
            if (user.getId() != null) {
                queryWrapper.ne(User::getId, user.getId());
            }
            return userMapper.existsIgnoreDeleted(queryWrapper);
        }
        return false;
    }

    private boolean checkNicknameExist(User user) {
        // 昵称全局唯一，不允许重复
        if (user.getNickname() != null) {
            LambdaQueryWrapper<User> queryWrapper = queryBuild().eq(User::getNickname, user.getNickname());
            if (user.getId() != null) {
                queryWrapper.ne(User::getId, user.getId());
            }
            return userMapper.existsIgnoreDeleted(queryWrapper);
        }
        return false;
    }

    private void insertUserRoleData(Long userId, List<Long> roleIds, boolean softDelete) {
        if (softDelete) {
            userRoleMapper.deleteByUserIdSoft(userId);
        } else {
            userRoleMapper.deleteByUserIdHard(userId);
        }
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                UserRoleRelation userRole = new UserRoleRelation();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRole.setDeleted(Boolean.FALSE);
                userRoleMapper.insert(userRole);
            }
        }
    }

    private void sendAddUserNoticeEmail(String email, String username, String password) {
        MailTemplate emailCode = MailTemplate.ADD_USER_NOTICE;
        MailReceiver receiver = MailReceiver.setReceive(email);
        Map<String, Object> variables = new LinkedHashMap<>();
        variables.put("username", username);
        variables.put("password", password);
        mailTemplateSender.send(receiver, emailCode, variables);
    }

    // 登录和 JWT 缓存未命中时共用同一套角色、权限装配逻辑
    private void loadUserAuthorities(User user) {
        // 查询用户角色列表
        List<Role> roles = userMapper.selectRolesByUserId(user.getId());
        user.setAuthorities(roles);
        boolean admin = UserType.ADMIN_USER.getType().equals(user.getUserType());
        user.setPerms(userMapper.selectPermCodesByUserId(user.getId(), admin));
    }

    private LambdaQueryWrapper<User> queryBuild() {
        return Wrappers.lambdaQuery();
    }
}
