package com.gy.storage;
import com.gy.config.storage.cloudStorage.RustfsProperties;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * RustFS 存储策略实现
 * <p>
 * RustFS 是完全兼容 S3 协议的对象存储系统，使用 MinIO SDK 进行访问
 * </p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "storage.type", havingValue = "rustfs")
public class RustfsStrategy implements StorageStrategy {

    private final RustfsProperties rustfsProperties;
    private MinioClient minioClient;

    @PostConstruct
    public void init() {
        this.minioClient = MinioClient.builder()
                .endpoint(rustfsProperties.getEndpoint())
                .credentials(rustfsProperties.getAccessKey(), rustfsProperties.getSecretKey())
                .build();
        log.info("RustFS 客户端初始化完成, endpoint: {}", rustfsProperties.getEndpoint());
    }

    @Override
    public String upload(MultipartFile file, String filePath) {
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(rustfsProperties.getBucket())
                    .object(filePath)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            // 拼接完整访问 URL
            String url = String.format("%s/%s/%s", rustfsProperties.getEndpoint(), rustfsProperties.getBucket(), filePath);

            log.info("文件上传成功: {}", url);
            return url;
        } catch (IOException e) {
            throw new RuntimeException("RustFS 上传失败", e);
        } catch (Exception e) {
            throw new RuntimeException("RustFS 上传异常", e);
        }
    }

    @Override
    public void delete(String filePath) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(rustfsProperties.getBucket())
                    .object(filePath)
                    .build());
            log.info("文件删除成功: {}", filePath);
        } catch (Exception e) {
            throw new RuntimeException("RustFS 删除失败", e);
        }
    }

    @Override
    public String getUrl(String filePath) {
        return String.format("%s/%s/%s", rustfsProperties.getEndpoint(), rustfsProperties.getBucket(), filePath);
    }

    @Override
    public InputStream download(String filePath) {
        try {
            return minioClient.getObject(
                io.minio.GetObjectArgs.builder()
                    .bucket(rustfsProperties.getBucket())
                    .object(filePath)
                    .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("RustFS 下载失败: " + filePath, e);
        }
    }

    @Override
    public String getType() {
        return "rustfs";
    }

    @Override
    public String uploadBytes(byte[] data, String filePath, String contentType) {
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(rustfsProperties.getBucket())
                    .object(filePath)
                    .stream(new java.io.ByteArrayInputStream(data), data.length, -1)
                    .contentType(contentType)
                    .build());

            // 拼接完整访问 URL
            String url = String.format("%s/%s/%s", rustfsProperties.getEndpoint(), rustfsProperties.getBucket(), filePath);

            log.info("字节数组上传成功: {}", url);
            return url;
        } catch (Exception e) {
            log.error("RustFS 字节数组上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("RustFS 字节数组上传失败: " + e.getMessage(), e);
        }
    }
}
