package com.gy.config.storage.cloudStorage;

import com.gy.config.storage.CloudStorageProperties;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 腾讯云 COS 配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "storage.tencent")
public class TencentCosProperties extends CloudStorageProperties {

    /**
     * 地域（如：ap-shanghai）
     */
    private String region;
}