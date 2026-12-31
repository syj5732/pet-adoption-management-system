package com.pet.adopt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 前台系统首页顶部动态轮播图配置表实体类
 * 对应数据库表：biz_banner
 */
@Data
@TableName("biz_banner")
public class Banner implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 轮播图唯一主键ID（统一采用雪花算法BIGINT，风格高度一致）
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long bannerId;

    /**
     * 轮播图的主题说明或悬浮文字提示
     */
    private String title;

    /**
     * 轮播图片在服务器或云存储上的绝对访问路径
     */
    private String imageUrl;

    /**
     * 点击该轮播图后跳转的站内路由页面或外部友情链接
     */
    private String linkUrl;

    /**
     * 在前台页面展现的排序先后（数值越小，在前台首页轮播时越靠前显示）
     */
    private Integer sortOrder;

    /**
     * 开关状态机枚举：0代表启用正常动态轮播，1代表隐藏停用
     */
    private Integer status;

    /**
     * 轮播图排期备注
     */
    private String remark;

    /**
     * 逻辑删除标志枚举：0未删除，1已删除
     */
    private Integer isDeleted;

    /**
     * 轮播图上传时间
     */
    private LocalDateTime createTime;

    /**
     * 轮播图修改时间
     */
    private LocalDateTime updateTime;
}
