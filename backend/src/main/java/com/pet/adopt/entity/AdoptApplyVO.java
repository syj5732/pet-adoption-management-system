package com.pet.adopt.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 领养申请展示层数据传输对象 (VO)
 */
@Data
public class AdoptApplyVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long applyId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long petId;
    private String petName; // 🌟 新增：关联查询出的宠物名称
    private String realName;
    private String phone; // 🌟 新增：申请人联系电话
    private String job;
    private String address;
    private String liveType;
    private String petExperience;
    private String applyImg;
    private String contractUrl;
    private Integer applyStatus;
    private String auditOpinion;
    private Long auditUserId;
    private Integer isVisited;
    private LocalDateTime nextVisitTime;
    private String remark;
    private Integer isDeleted;
    private LocalDateTime applyTime;
    private LocalDateTime updateTime;
}
