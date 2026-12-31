package com.pet.adopt.annotation;

import java.lang.annotation.*;

/**
 * 自定义日志注解
 * 用于标记需要记录操作日志的方法
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /**
     * 业务模块名称
     * 例如："宠物档案管理"、"用户管理"、"领养审核"
     */
    String title() default "";

    /**
     * 动作类型枚举
     * 0: 其他动作
     * 1: 新增数据
     * 2: 修改数据
     * 3: 删除数据
     * 4: 审核授权高危动作
     */
    int businessType() default 0;
}
