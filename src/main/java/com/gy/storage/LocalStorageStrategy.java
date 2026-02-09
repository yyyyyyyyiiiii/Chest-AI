package com.gy.storage;

import com.gy.config.storage.LocalStorageProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 本地存储策略实现 (开发调试用)
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "storage.type", havingValue = "local", matchIfMissing = true)
public class LocalStorageStrategy implements StorageStrategy {

    private final LocalStorageProperties localStorageProperties;

    @Override
    public String upload(MultipartFile file, String filePath) {
        try {
            Path fullPath = Paths.get(localStorageProperties.getBasePath(), filePath);
            Files.createDirectories(fullPath.getParent());
            Files.write(fullPath, file.getBytes());

            // 拼接完整访问 URL
            String url = localStorageProperties.getBaseUrl() + "/" + filePath;

            log.info("文件上传成功(本地): {}", url);
            return url;
        } catch (IOException e) {
            throw new RuntimeException("本地存储上传失败", e);
        }
    }

    @Override
    public void delete(String filePath) {
        try {
            Path fullPath = Paths.get(localStorageProperties.getBasePath(), filePath);
            Files.deleteIfExists(fullPath);
            log.info("文件删除成功(本地): {}", filePath);
        } catch (IOException e) {
            throw new RuntimeException("本地存储删除失败", e);
        }
    }

    @Override
    public String getUrl(String filePath) {
        return localStorageProperties.getBaseUrl() + "/" + filePath;
    }

    @Override
    public InputStream download(String filePath) {
        try {
            Path fullPath = Paths.get(localStorageProperties.getBasePath(), filePath);
            return Files.newInputStream(fullPath);
        } catch (IOException e) {
            throw new RuntimeException("本地文件下载失败: " + filePath, e);
        }
    }

    @Override
    public String getType() {
        return "local";
    }
}
