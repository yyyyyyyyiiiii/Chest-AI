package com.gy.config.storage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 本地存储配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "storage.local")
public class LocalStorageProperties {
    
    private String basePath = "./uploads";
    private String baseUrl = "http://localhost:8080/uploads";
}