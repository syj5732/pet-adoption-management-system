package com.pet.adopt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 领养在线申请审批流转表实体类
 */
@Data
@TableName("biz_adopt_apply")
public class AdoptApply implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 领养申请业务唯一流水单号（雪花算法生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long applyId;

    /**
     * 发起申请的用户ID（外键关联 sys_user.user_id）
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    /**
     * 目标领养宠物ID（外键关联 biz_pet.pet_id）
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long petId;

    /**
     * 申请人填写的真实姓名（实名认证）
     */
    private String realName;

    /**
     * 申请人的职业及工作经济状况自述
     */
    private String job;

    /**
     * 申请人当前的常住详细居住地址
     */
    private String address;

    /**
     * 现居住环境类型（如：单身独居、合租、与父母同住）
     */
    private String liveType;

    /**
     * 申请人以往的养宠经验详细自述文本
     */
    private String petExperience;

    /**
     * 身份证明及常住家庭环境实景多图路径，JSON串存储
     */
    private String applyImg;

    /**
     * 审核通过后自动渲染生成的 PDF 电子领养协议下载路径
     */
    private String contractUrl;

    /**
     * 单据审批状态机枚举：0待初审，1初审通过，2审批驳回，3电子签约/领养全流程完成
     */
    private Integer applyStatus;

    /**
     * 管理员给出的审核批注或驳回的具体原因
     */
    private String auditOpinion;

    /**
     * 执行本次审核动作的管理员/操作人ID（外键关联 sys_user.user_id）
     */
    private Long auditUserId;

    /**
     * 长效追踪闭环状态枚举：0代表该成功单据从未进行过后期回访，1代表已完成至少一次首次跟踪回访
     */
    private Integer isVisited;

    /**
     * 下一次预计定期回访截止时间（领养全流程完成时初始化及后续回访递增，用于回访任务逾期提醒催办）
     */
    private LocalDateTime nextVisitTime;

    /**
     * 管理员对该笔申请单流转过程中的内部补充批注
     */
    private String remark;

    /**
     * 逻辑删除标志枚举：0未删除，1已删除
     */
    private Integer isDeleted;

    /**
     * 用户提交此领养申请的服务器精确时间
     */
    private LocalDateTime applyTime;

    /**
     * 单据状态及信息最后更新时间
     */
    private LocalDateTime updateTime;
}
