package com.gy.common.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * <p>
 * 标注此注解的 Controller 方法会自动记录操作日志到 sys_log 表
 * 通过 AOP 切面实现，无需手动编写日志代码
 * </p>
 *
 * @author gy
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /**
     * 模块名称
     * <p>例如：用户管理、诊断中心、文件管理</p>
     */
    String module() default "";

    /**
     * 操作动作
     * <p>例如：新增用户、删除用户、确认报告</p>
     */
    String action() default "";
}
