package com.gy.config;

import cn.hutool.extra.servlet.JakartaServletUtil;
import com.gy.common.annotation.OperationLog;
import com.gy.common.context.UserContext;
import com.gy.entity.SysLog;
import com.gy.mapper.SysLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志 AOP 切面
 * <p>
 * 拦截所有标注 @OperationLog 注解的方法，自动记录操作日志
 * </p>
 *
 * @author gy
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final SysLogMapper sysLogMapper;

    /**
     * 切点：所有标注 @OperationLog 的方法
     */
    @Pointcut("@annotation(com.gy.common.annotation.OperationLog)")
    public void operationLogPointcut() {
    }

    /**
     * 环绕通知：记录操作日志
     */
    @Around("operationLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog operationLog = method.getAnnotation(OperationLog.class);

        // 获取请求信息
        HttpServletRequest request = getRequest();
        String ip = request != null ? JakartaServletUtil.getClientIP(request) : "unknown";

        // 获取当前用户信息
        Long userId = UserContext.getCurrentUserId();
        String username = UserContext.getCurrentUsername();

        // 执行目标方法
        Object result = joinPoint.proceed();

        // 异步保存日志（不阻塞主业务）
        saveLogAsync(SysLog.builder()
                .userId(userId)
                .username(username)
                .module(operationLog.module())
                .action(operationLog.action())
                .ip(ip)
                .createTime(LocalDateTime.now())
                .build());

        return result;
    }

    /**
     * 异步保存日志
     */
    @Async
    public void saveLogAsync(SysLog sysLog) {
        try {
            sysLogMapper.insert(sysLog);
            log.debug("操作日志保存成功: {} - {}", sysLog.getModule(), sysLog.getAction());
        } catch (Exception e) {
            // 日志保存失败不应影响主业务
            log.error("操作日志保存失败", e);
        }
    }

    /**
     * 获取当前请求
     */
    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }
}
