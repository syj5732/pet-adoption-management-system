package com.pet.adopt.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 回访记录展示层数据传输对象 (VO)
 */
@Data
public class VisitRecordVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long visitId; // 任务ID

    @JsonSerialize(using = ToStringSerializer.class)
    private Long applyId; // 关联申请单号

    private String petName; // 宠物名称
    private String realName; // 领养人姓名
    private String phone; // 联系电话

    private String stageTag; // 回访阶段标签

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime visitTime; // 预计/实际回访时间

    private String visitContent; // 详细回访内容
    private String remark; // 回访备忘录
    private Integer visitStatus; // 回访状态
    private Integer taskType; // 任务类型：0-普通回访，1-紧急干预

    private LocalDateTime createTime;
}
