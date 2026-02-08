package com.gy.common.annotation;

import java.lang.annotation.*;

/**
 * 跳过统一响应包装注解
 * <p>
 * 标注此注解的 Controller 方法或类将不会被 Result 包装
 * 适用于：文件下载、重定向、第三方回调等特殊场景
 * </p>
 *
 * @author gy
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RawResponse {
}
