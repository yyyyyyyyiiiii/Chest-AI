package com.gy.config.storage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MinIO 配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "storage.minio")
public class MinioProperties {
    
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucket;
}