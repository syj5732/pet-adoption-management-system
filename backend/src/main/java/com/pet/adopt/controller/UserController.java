package com.pet.adopt.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.adopt.annotation.Log;
import com.pet.adopt.common.JwtUtil;
import com.pet.adopt.common.R;
import com.pet.adopt.entity.User;
import com.pet.adopt.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求参数
     * @return 包含JWT令牌的响应
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        log.info("用户登录请求: username={}", loginRequest.getUsername());

        // 1. 验证用户名和密码
        User user = userService.login(loginRequest.getUsername(), loginRequest.getPassword());
        if (user == null) {
            return R.error("用户名或密码错误");
        }

        // 2. 生成JWT令牌
        String token = JwtUtil.generateToken(user.getUserId(), user.getUsername());

        // 3. 构建响应数据
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", String.valueOf(user.getUserId())); // 转为字符串，避免前端精度丢失
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());

        log.info("用户登录成功: userId={}, username={}", user.getUserId(), user.getUsername());
        return R.success(data);
    }

    /**
     * 用户注册
     *
     * @param user 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public R<String> register(@RequestBody User user) {
        log.info("用户注册请求: username={}", user.getUsername());

        // 调用服务层注册
        boolean success = userService.register(user);
        if (!success) {
            return R.error("用户名已存在");
        }

        log.info("用户注册成功: username={}", user.getUsername());
        return R.success("注册成功");
    }

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/info")
    public R<User> getUserInfo() {
        log.info("=== 开始执行 getUserInfo 接口 ===");

        // 1. 获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("用户未认证");
            return R.error("未登录或登录已过期");
        }

        // 2. 获取用户名 (Principal 通常存储的是用户名)
        String username = authentication.getName();
        log.info("从 SecurityContext 获取到用户名: {}", username);

        // 3. 查询数据库
        User user = userService.getUserByUsername(username);

        if (user == null) {
            log.error("数据库中未找到用户: {}", username);
            return R.error("用户不存在");
        }

        // 4. 隐藏敏感信息
        user.setPassword(null);

        log.info("=== 成功返回用户信息: {} ===", user.getNickname());
        return R.success(user);
    }

    /**
     * 修改当前用户自己的信息（昵称、电话、邮箱、密码等）
     *
     * @param request 修改请求（包含用户信息和密码）
     * @return 修改结果
     */
    @PutMapping("/updateSelf")
    public R<String> updateSelf(@RequestBody UpdateSelfRequest request) {
        log.info("=== 开始执行 updateSelf 接口 ===");

        // 1. 获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("用户未认证");
            return R.error("未登录或登录已过期");
        }

        // 2. 获取当前用户名
        String username = authentication.getName();
        log.info("当前用户: {}", username);

        // 3. 查询数据库中的用户
        User existUser = userService.getUserByUsername(username);
        if (existUser == null) {
            log.error("数据库中未找到用户: {}", username);
            return R.error("用户不存在");
        }

        // 4. 如果提供了密码，需要验证旧密码并更新新密码
        if (request.getOldPassword() != null && !request.getOldPassword().isEmpty()
            && request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {

            // 验证旧密码
            if (!passwordEncoder.matches(request.getOldPassword(), existUser.getPassword())) {
                log.warn("旧密码验证失败: {}", username);
                return R.error("旧密码错误");
            }

            // 加密新密码
            String encodedNewPassword = passwordEncoder.encode(request.getNewPassword());
            existUser.setPassword(encodedNewPassword);
            log.info("用户 {} 密码修改成功", username);
        }

        // 5. 更新其他字段：nickname, phone, email, sex, birthday
        User updateUser = new User();
        updateUser.setUserId(existUser.getUserId());
        updateUser.setNickname(request.getNickname());
        updateUser.setPhone(request.getPhone());
        updateUser.setEmail(request.getEmail());
        updateUser.setSex(request.getSex());
        updateUser.setBirthday(request.getBirthday());

        // 如果修改了密码，也需要更新
        if (existUser.getPassword() != null) {
            updateUser.setPassword(existUser.getPassword());
        }

        // 6. 更新数据库
        userService.updateById(updateUser);
        log.info("=== 用户 {} 信息修改成功 ===", username);
        return R.success("个人信息修改成功");
    }

    /**
     * 创建管理员账号（仅限超级管理员操作）
     *
     * @param request 创建请求
     * @return 创建结果
     */
    @PostMapping("/createAdmin")
    @PreAuthorize("hasRole('SUPER_ADMIN')")  // 强制要求 SUPER_ADMIN 角色
    public R<String> createAdmin(@RequestBody CreateAdminRequest request) {
        log.info("超级管理员 [{}] 正在创建新账号: {}, 角色: {}",
                getCurrentUsername(), request.getUsername(), request.getRoleKey());

        User adminUser = new User();
        adminUser.setUsername(request.getUsername());
        adminUser.setPassword(request.getPassword());
        adminUser.setNickname(request.getNickname());
        adminUser.setPhone(request.getPhone());
        adminUser.setEmail(request.getEmail());

        boolean success = userService.createAdmin(adminUser, request.getRoleKey());
        if (!success) {
            return R.error("创建失败，用户名可能已存在或角色配置错误");
        }

        return R.success("管理员账号创建成功");
    }

    /**
     * 退出登录
     *
     * @return 退出结果
     */
    @PostMapping("/logout")
    public R<String> logout() {
        // 获取当前用户名用于日志记录
        String username = getCurrentUsername();
        log.info("用户退出登录: {}", username);

        // 注意：JWT 是无状态的，后端通常不需要做额外操作。
        // 如果实现了 Token 黑名单机制，可以在这里将 Token 加入 Redis 黑名单。

        return R.success("退出成功");
    }

    /**
     * 获取当前登录用户的用户名
     */
    private String getCurrentUsername() {
        try {
            return org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getName();
        } catch (Exception e) {
            return "未知用户";
        }
    }

    // 6.1 用户分页查询（只查未删除）
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public R<Page<User>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username) {

        Page<User> page = new Page<>(pageNum, pageSize);
        Page<User> result = userService.lambdaQuery()
                .like(username != null, User::getUsername, username)
                .eq(User::getIsDeleted, 0) // 过滤已删除
                .page(page);

        // 为分页列表中的每个用户填充角色信息
        if (result.getRecords() != null) {
            result.getRecords().forEach(userService::fillUserRolePublic);
        }
        return R.success(result);
    }

    // 编辑用户信息（管理员及以上可操作）
    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Log(title = "用户管理", businessType = 2)
    public R<String> update(@RequestBody User user) {
        // 1. 判空
        if (user.getUserId() == null) {
            return R.error("用户ID不能为空");
        }

        // 🌟 调试日志：打印接收到的 userId
        System.out.println("🔍 更新用户 - 接收到的 userId: " + user.getUserId());
        System.out.println("🔍 更新用户 - userId 类型: " + user.getUserId().getClass().getName());

        // 2. 🌟 核心修复：使用 lambdaQuery 查询，只检查 isDeleted，不关心 status
        User exist = userService.lambdaQuery()
                .eq(User::getUserId, user.getUserId())
                .eq(User::getIsDeleted, 0)
                .one();

        System.out.println("🔍 更新用户 - 查询结果: " + (exist != null ? "找到用户: " + exist.getUsername() : "未找到用户"));

        if (exist == null) {
            return R.error("用户不存在或已被删除");
        }

        // 3. 只允许管理员修改部分字段
        User updateUser = new User();
        updateUser.setUserId(user.getUserId());
        updateUser.setUsername(user.getUsername());      // 用户名
        updateUser.setNickname(user.getNickname());      // 昵称
        updateUser.setPhone(user.getPhone());            // 电话
        updateUser.setEmail(user.getEmail());            // 邮箱
        updateUser.setSex(user.getSex());                // 性别
        updateUser.setBirthday(user.getBirthday());      // 生日
        updateUser.setRemark(user.getRemark());          // 备注

        // 禁止修改的字段（强制设为 null，防止被覆盖）
        updateUser.setPassword(null);                    // 密码
        updateUser.setStatus(null);                      // 状态
        updateUser.setIsDeleted(null);                   // 删除标志
        updateUser.setLastLoginIp(null);                 // 登录IP
        updateUser.setLastLoginTime(null);               // 登录时间
        updateUser.setCreateTime(null);                  // 创建时间
        updateUser.setUpdateTime(null);                  // 更新时间

        userService.updateById(updateUser);
        return R.success("修改成功");
    }

    // 用户状态修改（封禁/解封）
    @PutMapping("/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Log(title = "用户管理", businessType = 2)
    public R<String> updateStatus(
            @RequestParam Long userId,
            @RequestParam Integer status) {

        // 1. 校验状态值（假设 0=正常 1=封禁）
        if (status == null || (status != 0 && status != 1)) {
            return R.error("状态参数错误");
        }

        // 2. 🌟 核心修复：使用 lambdaQuery 查询，只检查 isDeleted，不关心 status
        User exist = userService.lambdaQuery()
                .eq(User::getUserId, userId)
                .eq(User::getIsDeleted, 0)
                .one();

        if (exist == null) {
            return R.error("用户不存在或已被删除");
        }

        // 3. 更新状态
        User user = new User();
        user.setUserId(userId);
        user.setStatus(status);
        userService.updateById(user);
        return R.success("状态修改成功");
    }

    // 删除用户（逻辑删除）
    @DeleteMapping("/delete/{userId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Log(title = "用户管理", businessType = 3)
    public R<String> delete(@PathVariable Long userId) {
        // 🌟 核心修复：使用 lambdaQuery 查询，只检查 isDeleted
        User exist = userService.lambdaQuery()
                .eq(User::getUserId, userId)
                .eq(User::getIsDeleted, 0)
                .one();

        if (exist == null) {
            return R.error("用户不存在或已被删除");
        }

        // 逻辑删除：isDeleted=1，同时禁用状态
        User user = new User();
        user.setUserId(userId);
        user.setIsDeleted(1);
        user.setStatus(1); // 标记封禁，防止登录
        userService.updateById(user);
        return R.success("删除成功");
    }

    /**
     * 登录请求参数DTO
     */
    @lombok.Data
    static class LoginRequest {
        private String username;
        private String password;
    }

    /**
     * 创建管理员请求参数DTO
     */
    @lombok.Data
    static class CreateAdminRequest {
        private String username;
        private String password;
        private String nickname;
        private String phone;
        private String email;
        private String roleKey; // admin=超级管理员, user=普通用户
    }

    /**
     * 修改自己信息的请求参数DTO
     */
    @lombok.Data
    static class UpdateSelfRequest {
        private String nickname;      // 昵称
        private String phone;         // 电话
        private String email;         // 邮箱
        private Integer sex;          // 性别
        private java.time.LocalDate birthday; // 生日
        private String oldPassword;   // 旧密码（选填）
        private String newPassword;   // 新密码（选填）
    }
}
