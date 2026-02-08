package com.gy.model.vo;

import lombok.Data;

/**
 * AI 服务通用响应包装类
 */
@Data
public class AiResult<T> {
    private Integer code;
    private String msg;
    private T data;
}
