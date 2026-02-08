package com.gy.config.storage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 腾讯云 COS 配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "storage.tencent")
public class TencentCosProperties {
    
    private String secretId;
    private String secretKey;
    private String region;
    private String bucket;
}