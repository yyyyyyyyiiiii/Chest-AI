package com.gy.config.storage.cloudStorage;

import com.gy.config.storage.CloudStorageProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * RustFS 配置属性类
 */
@Component
@ConfigurationProperties(prefix = "storage.rustfs")
public class RustfsProperties extends CloudStorageProperties {
}
