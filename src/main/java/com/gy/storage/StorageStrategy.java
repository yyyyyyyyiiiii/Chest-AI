package com.gy.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * 存储策略接口
 * <p>
 * 所有存储实现（腾讯云COS、阿里云OSS、MinIO、本地）均需实现此接口
 */
public interface StorageStrategy {

    /**
     * 上传文件
     *
     * @param file     待上传的文件
     * @param filePath 存储路径 (如: medical/20260130/a3f8b2c1_chest.jpg)
     * @return 文件的完整访问 URL
     */
    String upload(MultipartFile file, String filePath);

    /**
     * 删除文件
     *
     * @param filePath 文件存储路径
     */
    void delete(String filePath);

    /**
     * 获取存储类型标识
     *
     * @return 存储类型 (tencent, aliyun, minio, local)
     */
    String getType();
}
