package com.pet.adopt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pet.adopt.entity.Role;
import com.pet.adopt.entity.User;
import com.pet.adopt.entity.UserRole;
import com.pet.adopt.exception.CustomException;
import com.pet.adopt.mapper.RoleMapper;
import com.pet.adopt.mapper.UserMapper;
import com.pet.adopt.mapper.UserRoleMapper;
import com.pet.adopt.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        wrapper.eq(User::getIsDeleted, 0); // 只查询未删除的用户
        User user = this.getOne(wrapper);

        if (user != null) {
            fillUserRole(user);
        }
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean register(User user) {
        log.info("开始注册用户: username={}", user.getUsername());

        // 检查用户名是否已存在
        User existingUser = getUserByUsername(user.getUsername());
        if (existingUser != null) {
            throw new CustomException("用户名已存在");
        }

        // 检查手机号是否已存在（数据库有唯一索引，加上更加友好）
        LambdaQueryWrapper<User> phoneWrapper = new LambdaQueryWrapper<>();
        phoneWrapper.eq(User::getPhone, user.getPhone());
        if (this.count(phoneWrapper) > 0) {
            throw new CustomException("该手机号已被注册");
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(0); // 默认正常状态
        }
        if (user.getIsDeleted() == null) {
            user.setIsDeleted(0); // 默认未删除
        }

        try {
            // 保存用户信息
            boolean saved = this.save(user);
            if (!saved) {
                throw new CustomException("注册失败，请稍后重试");
            }

            log.info("用户保存成功: userId={}, username={}", user.getUserId(), user.getUsername());

            // 分配默认角色（普通用户角色）
            assignDefaultRole(user.getUserId());

            return true;
        } catch (DuplicateKeyException e) {
            log.warn("注册数据冲突: {}", e.getMessage());
            throw new CustomException("注册失败：手机号或邮箱已被使用");
        }
    }

    /**
     * 为用户分配默认角色
     *
     * @param userId 用户ID
     */
    private void assignDefaultRole(Long userId) {
        try {
            // 查询“普通用户”角色（role_key = 'user'）
            LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
            roleWrapper.eq(Role::getRoleKey, "user");
            roleWrapper.eq(Role::getStatus, 0); // 只查询启用的角色
            Role defaultRole = roleMapper.selectOne(roleWrapper);

            if (defaultRole == null) {
                log.warn("未找到默认角色'user'，跳过角色分配");
                return;
            }

            // 创建用户角色关联
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(defaultRole.getRoleId());

            userRoleMapper.insert(userRole);

            log.info("为用户分配默认角色成功: userId={}, roleId={}, roleName={}",
                    userId, defaultRole.getRoleId(), defaultRole.getRoleName());
        } catch (Exception e) {
            log.error("分配默认角色失败: userId={}", userId, e);
            // 不抛出异常，避免影响注册流程
        }
    }

    @Override
    public User login(String username, String password) {
        // 查询用户
        User user = getUserByUsername(username);
        if (user == null) {
            log.warn("登录失败: 用户不存在 - {}", username);
            return null; // 用户不存在
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            log.warn("登录失败: 密码错误 - {}", username);
            return null; // 密码错误
        }

        // 检查账号状态
        if (user.getStatus() != 0) {
            log.warn("登录失败: 账号被禁用 - {}, status={}", username, user.getStatus());
            return null; // 账号被禁用
        }

        log.info("登录成功: {}", username);
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createAdmin(User adminUser, String roleKey) {
        log.info("开始创建管理账号: username={}, targetRole={}", adminUser.getUsername(), roleKey);

        // 1. 校验角色标识是否合法（兼容数字ID和字符串key）
        // 假设：1=super_admin, 2=admin, 3=user
        if (!"1".equals(roleKey) && !"super_admin".equals(roleKey) &&
            !"2".equals(roleKey) && !"admin".equals(roleKey) &&
            !"3".equals(roleKey) && !"user".equals(roleKey)) {
            log.error("非法的角色标识: {}", roleKey);
            return false;
        }

        // 2. 检查用户名是否已存在
        User existingUser = getUserByUsername(adminUser.getUsername());
        if (existingUser != null) {
            log.warn("创建失败: 用户名已存在 - {}", adminUser.getUsername());
            return false;
        }

        // 3. 加密密码并设置默认状态
        adminUser.setPassword(passwordEncoder.encode(adminUser.getPassword()));
        if (adminUser.getStatus() == null) adminUser.setStatus(0);
        if (adminUser.getIsDeleted() == null) adminUser.setIsDeleted(0);

        // 4. 保存用户信息
        boolean saved = this.save(adminUser);
        if (!saved) {
            log.error("账号保存失败: username={}", adminUser.getUsername());
            return false;
        }

        // 5. 分配指定角色
        assignRole(adminUser.getUserId(), roleKey);

        return true;
    }

    /**
     * 为用户分配指定角色
     *
     * @param userId 用户ID
     * @param roleKey 角色标识（兼容 ID 和 Key）
     */
    private void assignRole(Long userId, String roleKey) {
        try {
            LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();

            // 🌟 核心修复：同时支持通过 role_id 或 role_key 查询
            if ("1".equals(roleKey) || "super_admin".equals(roleKey)) {
                roleWrapper.eq(Role::getRoleKey, "super_admin");
            } else if ("2".equals(roleKey) || "admin".equals(roleKey)) {
                roleWrapper.eq(Role::getRoleKey, "admin");
            } else if ("3".equals(roleKey) || "user".equals(roleKey)) {
                roleWrapper.eq(Role::getRoleKey, "user");
            } else {
                // 如果传的是纯数字且不在上述范围，尝试直接查 ID
                try {
                    long roleId = Long.parseLong(roleKey);
                    roleWrapper.eq(Role::getRoleId, roleId);
                } catch (NumberFormatException e) {
                    log.error("无法解析的角色标识: {}", roleKey);
                    throw new CustomException("角色配置错误：" + roleKey);
                }
            }

            roleWrapper.eq(Role::getStatus, 0);
            Role role = roleMapper.selectOne(roleWrapper);

            if (role == null) {
                log.error("未找到角色: roleKey={}, 请检查 sys_role 表是否有对应数据", roleKey);
                throw new CustomException("系统错误：找不到对应的角色信息，请联系管理员");
            }

            // 创建用户角色关联
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(role.getRoleId());

            int rows = userRoleMapper.insert(userRole);
            if (rows <= 0) {
                throw new CustomException("角色关联写入失败");
            }

            log.info("为用户分配角色成功: userId={}, roleId={}, roleName={}",
                    userId, role.getRoleId(), role.getRoleName());
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            log.error("分配角色失败: userId={}, roleKey={}", userId, roleKey, e);
            throw new CustomException("分配角色时发生系统异常");
        }
    }

    /**
     * 填充用户的角色标识
     */
    private void fillUserRole(User user) {
        try {
            LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
            urWrapper.eq(UserRole::getUserId, user.getUserId());
            UserRole userRole = userRoleMapper.selectOne(urWrapper);

            if (userRole != null) {
                Role role = roleMapper.selectById(userRole.getRoleId());
                if (role != null) {
                    user.setRoleKey(role.getRoleKey());
                }
            }
        } catch (Exception e) {
            log.error("查询用户角色失败: userId={}", user.getUserId(), e);
        }
    }

    @Override
    public void fillUserRolePublic(User user) {
        fillUserRole(user);
    }
}
