package com.pet.adopt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 角色权限配置表实体类
 */
@Data
@TableName("sys_role")
public class Role implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 角色唯一ID（雪花算法生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long roleId;

    /**
     * 角色的中文名称（如：超级管理员、救助志愿者）
     */
    private String roleName;

    /**
     * 角色的权限唯一字符串标识（如：admin, volunteer，用于代码中注解鉴权）
     */
    private String roleKey;

    /**
     * 角色启用状态枚举：0正常启用，1停用锁死
     */
    private Integer status;

    /**
     * 角色职责备注描述
     */
    private String remark;

    /**
     * 逻辑删除标志枚举：0未删除，1已删除
     */
    private Integer isDeleted;

    /**
     * 角色配置创建时间
     */
    private LocalDateTime createTime;

    /**
     * 角色配置修改时间
     */
    private LocalDateTime updateTime;
}
