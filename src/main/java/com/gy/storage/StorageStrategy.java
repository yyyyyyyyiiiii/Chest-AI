package com.gy.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 存储策略接口
 * <p>
 * 所有存储实现（腾讯云COS、阿里云OSS、RustFS、本地）均需实现此接口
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
     * 根据文件路径获取完整访问 URL
     *
     * @param filePath 文件存储路径（相对路径）
     * @return 完整的访问 URL
     */
    String getUrl(String filePath);

    /**
     * 下载文件
     *
     * @param filePath 文件存储路径（相对路径）
     * @return 文件输入流
     */
    InputStream download(String filePath);

    /**
     * 获取存储类型标识
     *
     * @return 存储类型 (tencent, aliyun, rustfs, local)
     */
    String getType();

    /**
     * 上传字节数组
     *
     * @param data     字节数组
     * @param filePath 存储路径
     * @param contentType 内容类型
     * @return 文件的完整访问 URL
     */
    default String uploadBytes(byte[] data, String filePath, String contentType) {
        throw new UnsupportedOperationException("当前存储策略不支持字节数组上传");
    }
}
