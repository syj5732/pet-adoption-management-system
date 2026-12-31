package com.pet.adopt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户与角色多对多关联桥梁表实体类
 * 对应数据库表：sys_user_role
 */
@Data
@TableName("sys_user_role")
public class UserRole implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID（外键关联 sys_user.user_id）
     */
    private Long userId;

    /**
     * 角色ID（外键关联 sys_role.role_id）
     */
    private Long roleId;
}
