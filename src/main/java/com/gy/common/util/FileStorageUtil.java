package com.gy.common.util;

import com.gy.common.exception.BusinessException;
import com.gy.common.result.ResultCode;
import com.gy.storage.StorageStrategy;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件存储工具类
 * <p>
 * 提供统一的文件操作接口，业务代码无需关心底层存储实现（本地、OSS、COS、RustFS等）
 * 自动根据配置文件中的 storage.type 选择对应的存储策略
 * </p>
 *
 * @author gy
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FileStorageUtil {

    @Resource
    private StorageStrategy storageStrategy;

    /**
     * 生成文件存储路径
     * <p>
     * 格式：moduleName/yyyyMMdd/uuid_filename.ext
     * 示例：medical/20260209/a1b2c3d4_chest_xray.jpg
     * </p>
     *
     * @param moduleName 业务模块名（如：medical, avatar, report）
     * @param fileName   原始文件名
     * @return 存储路径
     */
    public String generateFilePath(String moduleName, String fileName) {
        // 获取文件扩展名
        String extension = "";
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = fileName.substring(dotIndex);
        }

        // 生成唯一文件名：uuid_原文件名（去除扩展名）
        String uniqueId = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String baseName = dotIndex > 0 ? fileName.substring(0, dotIndex) : fileName;
        String uniqueFileName = uniqueId + "_" + baseName + extension;

        // 按日期分目录
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        return String.format("%s/%s/%s", moduleName, datePath, uniqueFileName);
    }

    /**
     * 上传文件
     *
     * @param file       待上传的文件
     * @param moduleName 业务模块名
     * @return 文件的完整访问 URL
     * @throws BusinessException 上传失败时抛出
     */
    public String upload(MultipartFile file, String moduleName) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_IS_EMPTY);
        }

        try {
            String filePath = generateFilePath(moduleName, file.getOriginalFilename());
            String url = storageStrategy.upload(file, filePath);
            log.info("文件上传成功 [type={}]: {}", storageStrategy.getType(), url);
            return url;
        } catch (Exception e) {
            log.error("文件上传失败 [type={}]: {}", storageStrategy.getType(), e.getMessage(), e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传文件（指定完整路径）
     *
     * @param file     待上传的文件
     * @param filePath 指定的存储路径
     * @return 文件的完整访问 URL
     * @throws BusinessException 上传失败时抛出
     */
    public String uploadWithPath(MultipartFile file, String filePath) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_IS_EMPTY);
        }

        try {
            String url = storageStrategy.upload(file, filePath);
            log.info("文件上传成功 [type={}]: {}", storageStrategy.getType(), url);
            return url;
        } catch (Exception e) {
            log.error("文件上传失败 [type={}]: {}", storageStrategy.getType(), e.getMessage(), e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除文件
     *
     * @param filePath 文件存储路径（相对路径）
     * @throws BusinessException 删除失败时抛出
     */
    public void delete(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            log.warn("删除文件失败：文件路径为空");
            return;
        }

        try {
            storageStrategy.delete(filePath);
            log.info("文件删除成功 [type={}]: {}", storageStrategy.getType(), filePath);
        } catch (Exception e) {
            log.error("文件删除失败 [type={}]: {}", storageStrategy.getType(), e.getMessage(), e);
            throw new BusinessException("文件删除失败: " + e.getMessage());
        }
    }

    /**
     * 根据文件名/路径获取完整访问 URL
     * <p>
     * 如果传入的是完整 URL，则直接返回
     * 如果传入的是相对路径，则拼接成完整 URL
     * </p>
     *
     * @param filePath 文件路径或文件名
     * @return 完整的访问 URL
     */
    public String getUrl(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return null;
        }

        // 如果已经是完整 URL，直接返回
        if (filePath.startsWith("http://") || filePath.startsWith("https://")) {
            return filePath;
        }

        // 根据不同存储类型构建 URL
        return storageStrategy.getUrl(filePath);
    }

    /**
     * 下载文件
     *
     * @param filePath 文件存储路径（相对路径）
     * @return 文件输入流
     * @throws BusinessException 下载失败时抛出
     */
    public InputStream download(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new BusinessException("文件路径不能为空");
        }

        try {
            InputStream inputStream = storageStrategy.download(filePath);
            log.info("文件下载成功 [type={}]: {}", storageStrategy.getType(), filePath);
            return inputStream;
        } catch (Exception e) {
            log.error("文件下载失败 [type={}]: {}", storageStrategy.getType(), e.getMessage(), e);
            throw new BusinessException("文件下载失败: " + e.getMessage());
        }
    }

    /**
     * 获取文件扩展名
     *
     * @param fileName 文件名
     * @return 扩展名（不含点号），如：jpg, png
     */
    public String getExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf('.') == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }

    /**
     * 检查是否为图片文件
     *
     * @param fileName 文件名
     * @return true 如果是图片文件
     */
    public boolean isImage(String fileName) {
        String ext = getExtension(fileName);
        return "jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext)
                || "gif".equals(ext) || "bmp".equals(ext) || "webp".equals(ext);
    }

    /**
     * 检查是否为医学影像文件（DICOM）
     *
     * @param fileName 文件名
     * @return true 如果是 DICOM 文件
     */
    public boolean isDicom(String fileName) {
        String ext = getExtension(fileName);
        return "dcm".equals(ext) || "dicom".equals(ext);
    }

    /**
     * 获取当前使用的存储类型
     *
     * @return 存储类型标识
     */
    public String getStorageType() {
        return storageStrategy.getType();
    }
}
