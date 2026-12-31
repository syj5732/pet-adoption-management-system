package com.pet.adopt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Data
@TableName("sys_user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户唯一ID（全局唯一雪花算法生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    /**
     * 唯一登录账号/用户名
     */
    private String username;

    /**
     * 密码密文（支持MD5+Salt或BCrypt强哈希存储）
     */
    private String password;

    /**
     * 用户昵称或真实姓名
     */
    private String nickname;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 电子邮箱地址
     */
    private String email;

    /**
     * 用户性别枚举：0代表女，1代表男，2代表未知
     */
    private Integer sex;

    /**
     * 用户生日
     */
    private LocalDate birthday;

    /**
     * 账号状态枚举：0正常可用，1封禁停用，2高危黑名单状态
     */
    private Integer status;

    /**
     * 最后一次登录的客户端IP地址（安全性审计必备）
     */
    private String lastLoginIp;

    /**
     * 最后一次登录的精确服务器时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 管理员对该用户的后台备注信息（增强系统扩展性）
     */
    private String remark;

    /**
     * 逻辑删除标志枚举：0代表未删除（在存），1代表已删除（隐藏）
     */
    private Integer isDeleted;

    /**
     * 账号注册创建时间（MySQL自动生成，后端无需手动插入）
     */
    private LocalDateTime createTime;

    /**
     * 资料最后更新时间（MySQL依据数据变动自动联动更新）
     */
    private LocalDateTime updateTime;

    /**
     * 用户角色标识（非数据库字段，用于前端展示权限）
     */
    @TableField(exist = false)
    private String roleKey;
}
