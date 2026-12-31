package com.pet.adopt.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pet.adopt.entity.User;

public interface UserService extends IService<User> {

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户对象
     */
    User getUserByUsername(String username);

    /**
     * 用户注册
     *
     * @param user 用户信息
     * @return 是否成功
     */
    boolean register(User user);

    /**
     * 用户登录验证
     *
     * @param username 用户名
     * @param password 密码
     * @return 用户对象（登录成功）或 null（登录失败）
     */
    User login(String username, String password);

    /**
     * 创建管理员账号（需要已有管理员权限）
     *
     * @param adminUser 管理员信息
     * @param roleKey 角色标识（admin=超级管理员，user=普通用户）
     * @return 是否成功
     */
    boolean createAdmin(User adminUser, String roleKey);

    /**
     * 填充用户角色信息（供 Controller 调用）
     */
    void fillUserRolePublic(User user);
}
