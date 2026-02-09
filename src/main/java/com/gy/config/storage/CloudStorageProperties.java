package com.gy.config.storage;

import lombok.Data;

/**
 * 云存储配置抽象基类
 * <p>
 * 腾讯云 COS、阿里云 OSS、RustFS 等云存储服务的公共配置字段
 * </p>
 */
@Data
public abstract class CloudStorageProperties {

    /**
     * 服务端点 URL
     */
    private String endpoint;

    /**
     * 访问密钥 ID / Secret ID
     */
    private String accessKey;

    /**
     * 访问密钥 Secret / Secret Key
     */
    private String secretKey;

    /**
     * 存储桶名称
     */
    private String bucket;
}
