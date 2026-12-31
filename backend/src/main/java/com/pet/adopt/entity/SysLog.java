package com.pet.adopt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统后台高危敏感操作行为审计日志表实体类
 * 对应数据库表：sys_log
 */
@Data
@TableName("sys_log")
public class SysLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 操作日志的全局唯一业务ID（雪花算法生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long logId;

    /**
     * 当前进行操作的业务模块中文名称（如：宠物档案管理）
     */
    private String title;

    /**
     * 动作分类编码枚举：0其他动作，1新增数据，2修改数据，3删除数据，4审核授权高危动作
     */
    private Integer businessType;

    /**
     * 后端执行该操作的后台控制层（Controller）类及方法全限定名
     */
    private String method;

    /**
     * HTTP请求方式（如 POST, PUT, DELETE）
     */
    private String requestMethod;

    /**
     * 执行本次高危敏感操作的用户或管理员ID（外键关联 sys_user.user_id）
     */
    private Long operatorId;

    /**
     * 冗余存储：操作人的真实姓名/昵称（免去高频拉取日志页面时的连表Join查询，全面提升查询性能）
     */
    private String operatorName;

    /**
     * 操作发起者的客户端实际 IP 地址
     */
    private String operIp;

    /**
     * 被请求调用的后端 API 接口路由地址
     */
    private String operUrl;

    /**
     * 该接口方法从执行开始到完成响应的系统消耗时间（单位：毫秒数，用于高危接口性能审计）
     */
    private Integer costTime;

    /**
     * 后端执行发生异常时拦截并捕获的完整堆栈错误信息（执行成功则为NULL）
     */
    private String errorMsg;

    /**
     * 操作执行最终结果机枚举：0代表操作成功完成，1代表操作失败/触发了代码级报错
     */
    private Integer status;

    /**
     * 该笔高危操作发生的精确服务器时间（MySQL字段默认拦截时戳）
     */
    private LocalDateTime logTime;
}
