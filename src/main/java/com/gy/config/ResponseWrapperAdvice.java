package com.gy.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gy.common.annotation.RawResponse;
import com.gy.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 统一响应体包装器
 * <p>
 * 实现 Controller 返回值自动包装为 Result<T> 格式
 * Controller 方法只需返回业务数据，无需显式包装 Result
 * </p>
 * <p>
 * 排除场景：
 * 1. 已经是 Result 类型的返回值
 * 2. 标注 @RawResponse 注解的方法或类
 * 3. Swagger/Knife4j 相关接口
 * </p>
 *
 * @author gy
 */
@Slf4j
@RestControllerAdvice(basePackages = "com.gy.controller")
@RequiredArgsConstructor
public class ResponseWrapperAdvice implements ResponseBodyAdvice<Object> {

    private final ObjectMapper objectMapper;

    /**
     * 判断是否需要包装
     */
    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // 排除已标注 @RawResponse 的方法
        if (returnType.hasMethodAnnotation(RawResponse.class)) {
            return false;
        }
        
        // 排除类级别标注 @RawResponse 的
        if (returnType.getContainingClass().isAnnotationPresent(RawResponse.class)) {
            return false;
        }
        
        // 排除已经是 Result 类型的返回值
        Class<?> returnClass = returnType.getParameterType();
        return !Result.class.isAssignableFrom(returnClass);
    }

    /**
     * 包装响应体
     */
    @Override
    @SneakyThrows
    public Object beforeBodyWrite(Object body, 
                                   MethodParameter returnType,
                                   MediaType selectedContentType, 
                                   Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                   ServerHttpRequest request, 
                                   ServerHttpResponse response) {
        
        // 如果返回值是 null，包装为成功响应
        if (body == null) {
            return Result.success();
        }
        
        // 如果已经是 Result 类型，直接返回
        if (body instanceof Result) {
            return body;
        }
        
        // 特殊处理 String 类型（因为 StringHttpMessageConverter 会在 JSON 转换前处理）
        if (body instanceof String) {
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return objectMapper.writeValueAsString(Result.success(body));
        }
        
        // 包装为成功响应
        return Result.success(body);
    }
}
