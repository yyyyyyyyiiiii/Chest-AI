package com.gy.storage;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.gy.config.storage.cloudStorage.AliyunOssProperties;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * 阿里云 OSS 存储策略实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "storage.type", havingValue = "aliyun")
public class AliyunOssStrategy implements StorageStrategy {

    private final AliyunOssProperties aliyunOssProperties;
    private OSS ossClient;

    @PostConstruct
    public void init() {
        this.ossClient = new OSSClientBuilder().build(
                aliyunOssProperties.getEndpoint(),
                aliyunOssProperties.getAccessKey(),
                aliyunOssProperties.getSecretKey()
        );
        log.info("阿里云 OSS 客户端初始化完成, bucket: {}", aliyunOssProperties.getBucket());
    }

    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
        }
    }

    @Override
    public String upload(MultipartFile file, String filePath) {
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());

            ossClient.putObject(aliyunOssProperties.getBucket(), filePath, file.getInputStream(), metadata);

            // 拼接完整访问 URL
            // endpoint 格式: https://oss-cn-shanghai.aliyuncs.com
            String endpoint = aliyunOssProperties.getEndpoint().replace("https://", "").replace("http://", "");
            String url = String.format("https://%s.%s/%s", aliyunOssProperties.getBucket(), endpoint, filePath);

            log.info("文件上传成功: {}", url);
            return url;
        } catch (IOException e) {
            throw new RuntimeException("阿里云 OSS 上传失败", e);
        }
    }

    @Override
    public void delete(String filePath) {
        ossClient.deleteObject(aliyunOssProperties.getBucket(), filePath);
        log.info("文件删除成功: {}", filePath);
    }

    @Override
    public String getUrl(String filePath) {
        String endpoint = aliyunOssProperties.getEndpoint().replace("https://", "").replace("http://", "");
        return String.format("https://%s.%s/%s", aliyunOssProperties.getBucket(), endpoint, filePath);
    }

    @Override
    public InputStream download(String filePath) {
        return ossClient.getObject(aliyunOssProperties.getBucket(), filePath).getObjectContent();
    }

    @Override
    public String getType() {
        return "aliyun";
    }
}
