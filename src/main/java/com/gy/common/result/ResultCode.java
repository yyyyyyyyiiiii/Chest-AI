package com.gy.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 *
 * @author gy
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // ==================== 成功 ====================
    SUCCESS(200, "操作成功"),

    // ==================== 客户端错误 4xx ====================
    FAIL(400, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未认证或Token已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    // ==================== 服务端错误 5xx ====================
    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    // ==================== 业务错误 1xxx ====================
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码错误"),
    USER_DISABLED(1003, "用户已被禁用"),
    USERNAME_EXIST(1004, "用户名已存在"),
    USERNAME_OR_PASSWORD_ERROR(1005, "用户名或密码错误"),

    // ==================== 文件错误 2xxx ====================
    FILE_NOT_EXIST(2001, "文件不存在"),
    FILE_UPLOAD_FAIL(2002, "文件上传失败"),
    FILE_TYPE_NOT_SUPPORT(2003, "不支持的文件类型"),
    FILE_IS_EMPTY(2004, "文件不能为空"),

    // ==================== 诊断任务错误 3xxx ====================
    TASK_NOT_EXIST(3001, "诊断任务不存在"),
    TASK_STATUS_ERROR(3002, "任务状态异常"),
    AI_SERVICE_ERROR(3003, "AI服务调用失败");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 消息
     */
    private final String msg;
}
