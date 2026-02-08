package com.gy.config.storage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 存储主配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "storage")
public class StorageProperties {
    
    /**
     * 存储类型: tencent, aliyun, minio, local
     */
    private String type = "local";
    
    // 各个存储服务的具体配置通过依赖注入获取
}