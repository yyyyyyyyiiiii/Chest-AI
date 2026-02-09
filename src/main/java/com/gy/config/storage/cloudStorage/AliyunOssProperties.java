package com.gy.config.storage.cloudStorage;

import com.gy.config.storage.CloudStorageProperties;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 阿里云 OSS 配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "storage.aliyun")
public class AliyunOssProperties extends CloudStorageProperties {
}