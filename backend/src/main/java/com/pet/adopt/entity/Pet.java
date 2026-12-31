package com.pet.adopt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_pet")
public class Pet implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 宠物唯一动态ID（雪花算法生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long petId;

    /**
     * 流浪宠物起的名字
     */
    private String petName;

    /**
     * 宠物大类品类（如：猫、狗、其他）
     */
    private String petType;

    /**
     * 宠物具体品种（如：中华田园猫、金毛巡回猎犬）
     */
    private String petBreed;

    /**
     * 宠物性别枚举：0代表母，1代表公，2代表未知/未分辨
     */
    private Integer petGender;

    /**
     * 结构化年龄：年（默认值为0，代表该宠物年龄未知或入库时处于不满一年的幼崽期）
     */
    private Integer ageYear;

    /**
     * 结构化年龄：月（默认值为0，代表具体月龄未知或不满一个月，配合年字段实现精确范围检索）
     */
    private Integer ageMonth;

    /**
     * 疫苗接种状态枚举：0代表未接种，1代表已接种，2代表接种期未完成
     */
    private Integer isVaccine;

    /**
     * 是否已经执行绝育手术枚举：0代表否/尚未绝育，1代表是/已绝育
     */
    private Integer isSterile;

    /**
     * 健康病史、性格特点等详细描述文本
     */
    private String petDesc;

    /**
     * 宠物多张展示图片，采用标准 JSON 数组文本存储
     */
    private String petImg;

    /**
     * 生命周期状态机枚举：0待领养状态，1有申请在审批中，2已被成功领养，3救助医疗/隔离中不可领养，4紧急回收中
     */
    private Integer petStatus;

    /**
     * 流浪动物被救助入库的日期
     */
    private LocalDate rescueTime;

    /**
     * 最初流浪流落发现的具体地点
     */
    private String rescueAddress;

    /**
     * 救助站对宠物的特殊养护后台备注
     */
    private String remark;

    /**
     * 逻辑删除标志枚举：0代表在库正常，1代表已逻辑删除隐藏
     */
    private Integer isDeleted;

    /**
     * 宠物档案初始入库建档时间
     */
    private LocalDateTime createTime;

    /**
     * 宠物档案最后资料修正时间
     */
    private LocalDateTime updateTime;
}
