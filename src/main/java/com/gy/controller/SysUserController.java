package com.gy.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gy.common.annotation.OperationLog;
import com.gy.common.context.UserContext;
import com.gy.common.exception.BusinessException;
import com.gy.common.result.ResultCode;
import com.gy.common.util.JwtUtil;
import com.gy.entity.SysUser;
import com.gy.model.dto.LoginDTO;
import com.gy.model.dto.RegisterDTO;
import com.gy.model.dto.UpdateUserRoleDTO;
import com.gy.model.vo.LoginVO;
import com.gy.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 用户管理 Controller
 *
 * @author gy
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
@Validated
public class SysUserController {

    private static final Logger log = LoggerFactory.getLogger(SysUserController.class);

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // Redis key for online users set
    private static final String ONLINE_USERS_KEY = "chestai:online:users";

    /**
     * 分页查询用户列表
     */
    @Operation(summary = "分页查询用户列表")
    @GetMapping("/page")
    public Page<SysUser> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "用户名(模糊)") @RequestParam(required = false) String username,
            @Parameter(description = "真实姓名(模糊)") @RequestParam(required = false) String realName) {
        
        Page<SysUser> page = new Page<>(current, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .like(username != null, SysUser::getUsername, username)
                .like(realName != null, SysUser::getRealName, realName)
                .orderByDesc(SysUser::getCreateTime);
        
        return sysUserService.page(page, wrapper);
    }

    /**
     * 获取所有用户列表
     */
    @Operation(summary = "获取所有用户列表")
    @GetMapping("/list")
    public List<SysUser> list() {
        return sysUserService.list(new LambdaQueryWrapper<SysUser>()
                .orderByDesc(SysUser::getCreateTime));
    }

    /**
     * 根据ID查询用户
     */
    @Operation(summary = "根据ID查询用户")
    @GetMapping("/{id}")
    public SysUser getById(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        // 脱敏：不返回密码
        user.setPassword(null);
        return user;
    }

    /**
     * 新增用户
     */
    @Operation(summary = "新增用户")
    @PostMapping
    @OperationLog(module = "用户管理", action = "新增用户")
    public Boolean save(@RequestBody SysUser user) {
        // 检查用户名是否已存在
        if (sysUserService.existsByUsername(user.getUsername())) {
            throw new BusinessException(ResultCode.USERNAME_EXIST);
        }
        // TODO: 密码加密（后续对接安全框架）
        return sysUserService.save(user);
    }

    /**
     * 更新用户
     */
    @Operation(summary = "更新用户")
    @PutMapping
    @OperationLog(module = "用户管理", action = "更新用户")
    public Boolean update(@RequestBody SysUser user) {
        // 检查用户是否存在
        SysUser existUser = sysUserService.getById(user.getId());
        if (existUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        // 如果修改了用户名，检查新用户名是否已存在
        if (!existUser.getUsername().equals(user.getUsername()) 
                && sysUserService.existsByUsername(user.getUsername())) {
            throw new BusinessException(ResultCode.USERNAME_EXIST);
        }
        return sysUserService.updateById(user);
    }

    /**
     * 更新用户权限（角色）
     * <p>
     * 只有管理员可以修改其他用户的角色
     * </p>
     */
    @Operation(summary = "更新用户权限（管理员）")
    @PutMapping("/{id}/role")
    @OperationLog(module = "用户管理", action = "更新用户权限")
    public String updateUserRole(
            @PathVariable Long id,
            @RequestBody @Validated UpdateUserRoleDTO roleDTO) {
        // 检查当前用户是否为管理员
        String currentRole = UserContext.getCurrentRole();
        if (!"ADMIN".equals(currentRole)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 不能修改自己的角色
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId.equals(id)) {
            throw new BusinessException(ResultCode.FAIL, "不能修改自己的权限");
        }

        // 检查用户是否存在
        SysUser user = sysUserService.getById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 更新角色
        user.setRole(roleDTO.getRole());
        sysUserService.updateById(user);

        // 如果用户在线，需要踢出让用户重新登录以应用新权限
        if (checkIsUserOnline(id)) {
            StpUtil.kickout(id);
            removeOnlineUser(id);
            log.info("用户角色已修改，用户被踢出: userId={}, newRole={}", id, roleDTO.getRole());
        }

        log.info("更新用户权限成功: userId={}, role={}, operator={}", 
                id, roleDTO.getRole(), currentUserId);
        return "用户权限已更新";
    }

    /**
     * 删除用户
     */
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    @OperationLog(module = "用户管理", action = "删除用户")
    public Boolean delete(@PathVariable Long id) {
        // 检查当前用户是否为管理员
        String currentRole = UserContext.getCurrentRole();
        if (!"ADMIN".equals(currentRole)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 不能删除自己
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId.equals(id)) {
            throw new BusinessException(ResultCode.FAIL, "不能删除自己");
        }

        // 如果用户在线，先踢出
        if (checkIsUserOnline(id)) {
            StpUtil.kickout(id);
            removeOnlineUser(id);
        }

        return sysUserService.removeById(id);
    }

    /**
     * 批量删除用户
     */
    @Operation(summary = "批量删除用户")
    @DeleteMapping("/batch")
    @OperationLog(module = "用户管理", action = "批量删除用户")
    public Boolean deleteBatch(@RequestBody List<Long> ids) {
        // 检查当前用户是否为管理员
        String currentRole = UserContext.getCurrentRole();
        if (!"ADMIN".equals(currentRole)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 不能删除自己
        Long currentUserId = UserContext.getCurrentUserId();
        ids.remove(currentUserId);

        // 踢出所有在线用户
        for (Long id : ids) {
            if (checkIsUserOnline(id)) {
                StpUtil.kickout(id);
                removeOnlineUser(id);
            }
        }

        return sysUserService.removeByIds(ids);
    }

    /**
     * 用户注册
     * <p>
     * 新用户注册，默认角色为 DOCTOR（医生）
     * </p>
     */
    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public String register(@RequestBody @Validated RegisterDTO registerDTO) {
        // 1. 校验验证码
        String cachedCaptcha = stringRedisTemplate.opsForValue().get(registerDTO.getCaptchaKey());
        if (cachedCaptcha == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "验证码已过期，请重新获取");
        }
        if (!cachedCaptcha.equals(registerDTO.getCaptchaCode())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "验证码错误");
        }
        // 验证码校验通过后删除
        stringRedisTemplate.delete(registerDTO.getCaptchaKey());

        // 2. 检查用户名是否已存在
        if (sysUserService.existsByUsername(registerDTO.getUsername())) {
            throw new BusinessException(ResultCode.USERNAME_EXIST);
        }

        // 3. 检查两次密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "两次输入的密码不一致");
        }

        // 4. 创建新用户，默认角色为 DOCTOR
        SysUser newUser = new SysUser();
        newUser.setUsername(registerDTO.getUsername());
        newUser.setRealName(registerDTO.getRealName());
        newUser.setPassword(registerDTO.getPassword());
        newUser.setRole("DOCTOR");  // 默认角色为医生
        
        sysUserService.save(newUser);
        
        log.info("用户注册成功: username={}, role=DOCTOR", registerDTO.getUsername());
        return "注册成功，请使用新账号登录";
    }

    /**
     * 生成图形验证码
     * <p>
     * 使用 Hutool 生成带干扰线的图片验证码
     * 返回 base64 编码的图片和验证码 key
     * </p>
     */
    @Operation(summary = "获取图形验证码")
    @GetMapping("/captcha")
    public Map<String, String> generateCaptcha() {
        // 使用 Hutool 生成 120x40 的图片验证码，4位数字，3条干扰线
        cn.hutool.captcha.ShearCaptcha captcha = cn.hutool.captcha.CaptchaUtil.createShearCaptcha(120, 40, 4, 3);
        String captchaCode = captcha.getCode();
        String captchaKey = "captcha:" + System.currentTimeMillis();
        
        // 将验证码存入 Redis，5 分钟有效
        stringRedisTemplate.opsForValue().set(captchaKey, captchaCode, 5, TimeUnit.MINUTES);
        
        // 获取 base64 编码的图片
        String base64Image = captcha.getImageBase64Data();
        
        log.info("生成图形验证码: key={}, code={}", captchaKey, captchaCode);
        
        return Map.of(
            "captchaKey", captchaKey,
            "captchaImage", base64Image  // base64 编码的图片，可直接显示在 img 标签中
        );
    }

    /**
     * 用户登录
     * <p>
     * 使用 JWT + Sa-Token 双认证：
     * 1. 验证用户名密码
     * 2. Sa-Token 创建会话（存储到 Redis）
     * 3. 生成 JWT Token 返回给前端
     * </p>
     */
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public LoginVO login(@RequestBody @Validated LoginDTO loginDTO) {
        // 1. 查询用户
        SysUser user = sysUserService.getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USERNAME_OR_PASSWORD_ERROR);
        }

        // 2. 验证密码（TODO: 生产环境需要加密验证）
        if (!loginDTO.getPassword().equals(user.getPassword())) {
            throw new BusinessException(ResultCode.USERNAME_OR_PASSWORD_ERROR);
        }

        // 3. Sa-Token 登录：创建会话并存储到 Redis
        // loginId 使用用户ID的字符串形式
        StpUtil.login(user.getId());
        log.info("用户登录成功: userId={}, username={}, Sa-Token 会话创建成功",
                user.getId(), user.getUsername());

        // 4. 将用户信息存入 Sa-Token 会话
        StpUtil.getSession().set("userId", user.getId());
        StpUtil.getSession().set("username", user.getUsername());
        StpUtil.getSession().set("role", user.getRole());

        // 5. 添加到在线用户集合
        addOnlineUser(user.getId());

        // 6. 生成 JWT Token（给前端使用）
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 7. 返回登录信息
        LoginVO.UserInfo userInfo = new LoginVO.UserInfo(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getRole()
        );

        return new LoginVO(token, "Bearer", 86400000L, userInfo);
    }

    /**
     * 用户登出
     * <p>
     * 注销 Sa-Token 会话，使 JWT Token 失效
     * </p>
     */
    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    @OperationLog(module = "用户管理", action = "用户登出")
    public String logout() {
        Long userId = UserContext.getCurrentUserId();

        // 从在线用户集合中移除
        removeOnlineUser(userId);

        // 注销 Sa-Token 会话
        if (StpUtil.isLogin()) {
            StpUtil.logout();
            log.info("用户登出成功: userId={}", userId);
        }

        return "登出成功";
    }

    /**
     * 踢人下线（管理员功能）
     * <p>
     * 强制指定用户下线，使其 JWT Token 失效
     * </p>
     */
    @Operation(summary = "踢人下线（管理员）")
    @PostMapping("/kickout/{userId}")
    @OperationLog(module = "用户管理", action = "踢人下线")
    public String kickout(@PathVariable Long userId) {
        // 检查当前用户是否为管理员
        String currentRole = UserContext.getCurrentRole();
        if (!"ADMIN".equals(currentRole)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 不能踢自己
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId.equals(userId)) {
            throw new BusinessException(ResultCode.FAIL, "不能踢自己下线");
        }

        // 从在线用户集合中移除
        removeOnlineUser(userId);

        // 踢人下线
        StpUtil.kickout(userId);
        log.info("管理员踢人下线: targetUserId={}, operator={}",
                userId, UserContext.getCurrentUsername());

        return "用户已被强制下线";
    }

    /**
     * 查询当前在线用户列表（管理员功能）
     * <p>
     * 从 Redis Set 中查询所有在线用户ID
     * </p>
     */
    @Operation(summary = "查询在线用户（管理员）")
    @GetMapping("/online")
    public List<Map<String, Object>> onlineUsers() {
        // 检查当前用户是否为管理员
        String currentRole = UserContext.getCurrentRole();
        if (!"ADMIN".equals(currentRole)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 从 Redis Set 中获取所有在线用户ID
        Set<String> onlineUserIds = stringRedisTemplate.opsForSet().members(ONLINE_USERS_KEY);
        
        List<Map<String, Object>> onlineUsers = new ArrayList<>();
        if (onlineUserIds != null) {
            for (String userIdStr : onlineUserIds) {
                Map<String, Object> userInfo = Map.of(
                    "userId", userIdStr,
                    "isOnline", true
                );
                onlineUsers.add(userInfo);
            }
        }

        log.info("查询在线用户列表: 共 {} 人", onlineUsers.size());
        return onlineUsers;
    }

    /**
     * 检查用户是否在线
     */
    @Operation(summary = "检查用户是否在线")
    @GetMapping("/online/{userId}")
    public Boolean checkUserOnline(@PathVariable Long userId) {
        boolean online = checkIsUserOnline(userId);
        return online;
    }

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/current")
    public SysUser getCurrentUser() {
        // 从 ThreadLocal 获取当前用户ID
        Long currentUserId = UserContext.getCurrentUserId();
        SysUser user = sysUserService.getById(currentUserId);
        if (user != null) {
            user.setPassword(null); // 脱敏
        }
        return user;
    }

    // ============ 私有方法 ============

    /**
     * 添加用户到在线用户集合
     */
    private void addOnlineUser(Long userId) {
        try {
            stringRedisTemplate.opsForSet().add(ONLINE_USERS_KEY, String.valueOf(userId));
            // 设置过期时间，防止数据残留
            stringRedisTemplate.expire(ONLINE_USERS_KEY, 30, TimeUnit.DAYS);
        } catch (Exception e) {
            log.error("添加在线用户失败: userId={}", userId, e);
        }
    }

    /**
     * 从在线用户集合中移除用户
     */
    private void removeOnlineUser(Long userId) {
        try {
            stringRedisTemplate.opsForSet().remove(ONLINE_USERS_KEY, String.valueOf(userId));
        } catch (Exception e) {
            log.error("移除在线用户失败: userId={}", userId, e);
        }
    }

    /**
     * 检查用户是否在线
     */
    private boolean checkIsUserOnline(Long userId) {
        try {
            Boolean isMember = stringRedisTemplate.opsForSet()
                    .isMember(ONLINE_USERS_KEY, String.valueOf(userId));
            return Boolean.TRUE.equals(isMember);
        } catch (Exception e) {
            log.error("检查用户在线状态失败: userId={}", userId, e);
            return false;
        }
    }
}
