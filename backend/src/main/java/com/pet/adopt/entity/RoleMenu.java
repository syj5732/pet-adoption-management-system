package com.pet.adopt.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 角色与菜单权限多对多关联桥梁表实体类
 * 对应数据库表：sys_role_menu
 */
@Data
@TableName("sys_role_menu")
public class RoleMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 角色ID（外键关联 sys_role.role_id）
     */
    private Long roleId;

    /**
     * 菜单权限ID（外键关联 sys_menu.menu_id）
     */
    private Long menuId;
}
