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
 * 前台展示的资讯、公告及科普常识表实体类
 * 对应数据库表：biz_news
 */
@Data
@TableName("biz_news")
public class News implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 资讯或公告的唯一主键ID（雪花算法生成）
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long newsId;

    /**
     * 发布/最后编辑该文章的管理员ID（外键关联 sys_user.user_id）
     */
    private Long publisherId;

    /**
     * 资讯公告的标题文字
     */
    private String title;

    /**
     * 富文本正文内容（包含富文本 HTML 标签或 Markdown 代码）
     */
    private String content;

    /**
     * 资讯分类枚举：0代表系统紧急公告，1代表救助站感人故事，2代表科学养宠常识科普
     */
    private Integer category;

    /**
     * 该篇文章在前台被点击浏览的总次数统计（用于热门排序）
     */
    private Integer viewCount;

    /**
     * 发布展示状态机枚举：0代表草稿箱暂存，1代表正式上线前台可见，2代表强制下架隐藏
     */
    private Integer status;

    /**
     * 文章内部审核备注
     */
    private String remark;

    /**
     * 逻辑删除标志枚举：0未删除，1已删除
     */
    private Integer isDeleted;

    /**
     * 资讯初始创建时间
     */
    private LocalDateTime createTime;

    /**
     * 资讯最后编辑修改时间
     */
    private LocalDateTime updateTime;
}
