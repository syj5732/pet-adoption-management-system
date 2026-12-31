package com.pet.adopt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜单及按钮级别权限控制表实体类
 * 对应数据库表：sys_menu
 */
@Data
@TableName("sys_menu")
public class Menu implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 权限或菜单的唯一ID（雪花算法生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long menuId;

    /**
     * 父级菜单ID（顶层菜单或根路由为0）
     */
    private Long parentId;

    /**
     * 菜单项或按钮在前台显示的中文名称
     */
    private String menuName;

    /**
     * 菜单类型标识枚举：M代表左侧目录，C代表具体前端菜单页面，F代表控制按钮/接口权限
     */
    private String menuType;

    /**
     * 前端路由的访问路径地址（如 /pet/list）
     */
    private String path;

    /**
     * 前端Vue组件对应的物理路径位置（如 pet/index，实现Vue动态组件懒加载）
     */
    private String component;

    /**
     * 后端接口鉴权所需的权限标识符（如 pet:delete，对应后端Security安全注解）
     */
    private String perms;

    /**
     * 前端菜单显示的图标样式名称（如 el-icon-dog）
     */
    private String icon;

    /**
     * 同级菜单展现的升序排序先后（数值越小，在前端导航栏中越靠前显示）
     */
    private Integer orderNum;

    /**
     * 菜单是否在左侧可见枚举：0代表在前台显示，1代表隐藏不可见但拥有权限
     */
    private Integer visible;

    /**
     * 菜单权限项的补充说明
     */
    private String remark;

    /**
     * 逻辑删除标志枚举：0未删除，1已删除
     */
    private Integer isDeleted;

    /**
     * 菜单权限录入时间
     */
    private LocalDateTime createTime;

    /**
     * 菜单权限修改时间
     */
    private LocalDateTime updateTime;

    /**
     * 子菜单列表（用于构建前端路由树）
     */
    private List<Menu> children;
}
