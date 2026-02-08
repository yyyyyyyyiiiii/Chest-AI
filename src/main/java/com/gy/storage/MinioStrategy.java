package com.gy.storage;

import com.gy.config.storage.MinioProperties;
import com.gy.config.storage.StorageProperties;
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

/**
 * MinIO 存储策略实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "storage.type", havingValue = "minio")
public class MinioStrategy implements StorageStrategy {

    private final StorageProperties storageProperties;
    private final MinioProperties minioProperties;
    private MinioClient minioClient;

    @PostConstruct
    public void init() {
        this.minioClient = MinioClient.builder()
                .endpoint(minioProperties.getEndpoint())
                .credentials(minioProperties.getAccessKey(), minioProperties.getSecretKey())
                .build();
        log.info("MinIO 客户端初始化完成, endpoint: {}", minioProperties.getEndpoint());
    }

    @Override
    public String upload(MultipartFile file, String filePath) {
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioProperties.getBucket())
                    .object(filePath)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            // 拼接完整访问 URL
            String url = String.format("%s/%s/%s", minioProperties.getEndpoint(), minioProperties.getBucket(), filePath);

            log.info("文件上传成功: {}", url);
            return url;
        } catch (IOException e) {
            throw new RuntimeException("MinIO 上传失败", e);
        } catch (Exception e) {
            throw new RuntimeException("MinIO 上传异常", e);
        }
    }

    @Override
    public void delete(String filePath) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioProperties.getBucket())
                    .object(filePath)
                    .build());
            log.info("文件删除成功: {}", filePath);
        } catch (Exception e) {
            throw new RuntimeException("MinIO 删除失败", e);
        }
    }

    @Override
    public String getType() {
        return "minio";
    }
}
