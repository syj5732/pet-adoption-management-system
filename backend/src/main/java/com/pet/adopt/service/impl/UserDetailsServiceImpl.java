package com.pet.adopt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.adopt.entity.Role;
import com.pet.adopt.entity.User;
import com.pet.adopt.entity.UserRole;
import com.pet.adopt.mapper.RoleMapper;
import com.pet.adopt.mapper.UserRoleMapper;
import com.pet.adopt.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * Spring Security用户详情服务实现类
 * 用于从数据库加载用户信息和角色权限
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RoleMapper roleMapper;

    /**
     * 根据用户名加载用户详细信息
     * Spring Security在认证时会自动调用此方法
     *
     * @param username 用户名
     * @return UserDetails对象，包含用户信息和权限
     * @throws UsernameNotFoundException 用户不存在时抛出异常
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 通过UserService查询用户基本信息
        User user = userService.getUserByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 2. 检查账号状态
        if (user.getStatus() != 0) {
            throw new UsernameNotFoundException("账号已被禁用: " + username);
        }

        // 3. 查询用户的角色列表
        List<GrantedAuthority> authorities = getUserAuthorities(user.getUserId());
        log.info("用户 [{}] 加载到的权限列表: {}", username, authorities);

        // 4. 构建Spring Security的UserDetails对象
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }

    /**
     * 获取用户的角色权限列表
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    private List<GrantedAuthority> getUserAuthorities(Long userId) {
        List<GrantedAuthority> authorities = new ArrayList<>();

        // 1. 查询用户关联的所有角色ID
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleMapper.selectList(wrapper);

        // 2. 根据角色ID查询角色详情
        for (UserRole userRole : userRoles) {
            Role role = roleMapper.selectById(userRole.getRoleId());
            if (role != null && role.getStatus() == 0) { // 只添加启用的角色
                // 将角色key转换为Spring Security的权限格式（ROLE_前缀）
                String authority = "ROLE_" + role.getRoleKey().toUpperCase();
                authorities.add(new SimpleGrantedAuthority(authority));
            }
        }

        return authorities;
    }
}
