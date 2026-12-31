package com.pet.adopt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 回访记录表实体类
 */
@Data
@TableName("biz_visit_record")
public class VisitRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 回访记录唯一主键ID（雪花算法生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long visitId;

    /**
     * 关联的成功领养申请单号（外键关联 biz_adopt_apply.apply_id）
     */
    private Long applyId;

    /**
     * 执行本次回访登记的管理员/操作人ID（外键关联 sys_user.user_id）
     */
    private Long operatorUserId;

    /**
     * 当前所处的回访阶段标签（如：7天回访、百日回访、年度回访）
     */
    private String stageTag;

    /**
     * 实际执行回访并登记结果的具体时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime visitTime;

    /**
     * 详细的回访面谈谈话内容或文字近况登记
     */
    private String visitContent;

    /**
     * 回访现场传回或领养人提供最新的宠物近照（JSON多图路径）
     */
    private String visitImages;

    /**
     * 回访状态健康度评估枚举：0代表宠物正常健在且生活良好，1代表出现异常/虐待隐患需机构立刻强制干预
     */
    private Integer visitStatus;

    /**
     * 任务类型枚举：0-普通回访，1-紧急干预任务（虐猫等异常情况）
     */
    private Integer taskType;

    /**
     * 后期追加的回访备忘录
     */
    private String remark;

    /**
     * 逻辑删除标志枚举：0未删除，1已删除
     */
    private Integer isDeleted;

    /**
     * 本条回访记录初始录入时间
     */
    private LocalDateTime createTime;

    /**
     * 本条回访记录最后修改时间
     */
    private LocalDateTime updateTime;
}
