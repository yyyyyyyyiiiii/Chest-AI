package com.gy.storage;

import com.gy.config.storage.cloudStorage.TencentCosProperties;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.region.Region;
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
 * 腾讯云 COS 存储策略实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "storage.type", havingValue = "tencent")
public class TencentCosStrategy implements StorageStrategy {

    private final TencentCosProperties tencentCosProperties;
    private COSClient cosClient;

    @PostConstruct
    public void init() {
        COSCredentials credentials = new BasicCOSCredentials(tencentCosProperties.getAccessKey(), tencentCosProperties.getSecretKey());
        ClientConfig clientConfig = new ClientConfig(new Region(tencentCosProperties.getRegion()));
        this.cosClient = new COSClient(credentials, clientConfig);
        log.info("腾讯云 COS 客户端初始化完成, bucket: {}", tencentCosProperties.getBucket());
    }

    @PreDestroy
    public void destroy() {
        if (cosClient != null) {
            cosClient.shutdown();
        }
    }

    @Override
    public String upload(MultipartFile file, String filePath) {
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());

            PutObjectRequest putRequest = new PutObjectRequest(
                    tencentCosProperties.getBucket(),
                    filePath,
                    file.getInputStream(),
                    metadata
            );
            
            cosClient.putObject(putRequest);

            // 拼接完整访问 URL
            String url = String.format("https://%s.cos.%s.myqcloud.com/%s",
                    tencentCosProperties.getBucket(), tencentCosProperties.getRegion(), filePath);
            
            log.info("文件上传成功: {}", url);
            return url;
        } catch (IOException e) {
            throw new RuntimeException("腾讯云 COS 上传失败", e);
        }
    }

    @Override
    public void delete(String filePath) {
        cosClient.deleteObject(tencentCosProperties.getBucket(), filePath);
        log.info("文件删除成功: {}", filePath);
    }

    @Override
    public String getUrl(String filePath) {
        return String.format("https://%s.cos.%s.myqcloud.com/%s",
                tencentCosProperties.getBucket(), tencentCosProperties.getRegion(), filePath);
    }

    @Override
    public InputStream download(String filePath) {
        return cosClient.getObject(tencentCosProperties.getBucket(), filePath).getObjectContent();
    }

    @Override
    public String getType() {
        return "tencent";
    }
}
