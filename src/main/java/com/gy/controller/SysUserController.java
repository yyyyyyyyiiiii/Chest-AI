package com.gy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gy.common.annotation.OperationLog;
import com.gy.common.context.UserContext;
import com.gy.common.exception.BusinessException;
import com.gy.common.result.ResultCode;
import com.gy.common.util.JwtUtil;
import com.gy.entity.SysUser;
import com.gy.model.dto.LoginDTO;
import com.gy.model.vo.LoginVO;
import com.gy.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理 Controller
 *
 * @author gy
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Validated
public class SysUserController {

    private final SysUserService sysUserService;
    private final JwtUtil jwtUtil;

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
     * 删除用户
     */
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    @OperationLog(module = "用户管理", action = "删除用户")
    public Boolean delete(@PathVariable Long id) {
        return sysUserService.removeById(id);
    }

    /**
     * 批量删除用户
     */
    @Operation(summary = "批量删除用户")
    @DeleteMapping("/batch")
    @OperationLog(module = "用户管理", action = "批量删除用户")
    public Boolean deleteBatch(@RequestBody List<Long> ids) {
        return sysUserService.removeByIds(ids);
    }

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public LoginVO login(@RequestBody @Validated LoginDTO loginDTO) {
        // 查询用户
        SysUser user = sysUserService.getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USERNAME_OR_PASSWORD_ERROR);
        }
        
        // TODO: 后续需要密码加密验证
        // 暂时简单比较密码（生产环境必须使用BCrypt等加密）
        if (!loginDTO.getPassword().equals(user.getPassword())) {
            throw new BusinessException(ResultCode.USERNAME_OR_PASSWORD_ERROR);
        }
        
        // 生成 JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        // 返回登录信息
        LoginVO.UserInfo userInfo = new LoginVO.UserInfo(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getRole()
        );
        
        return new LoginVO(token, "Bearer", 86400000L, userInfo);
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
}
