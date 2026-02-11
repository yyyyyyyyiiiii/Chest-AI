package com.gy.common.util;

import com.gy.common.exception.BusinessException;
import com.gy.common.result.ResultCode;
import com.gy.storage.StorageStrategy;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
 * <p>
 * 使用方式：FileStorageUtil.upload(file, "medical")
 * 无需注入，直接调用静态方法
 * </p>
 *
 * @author gy
 */
@Slf4j
@Component
public class FileStorageUtil {

    // ========== 静态实例持有器 ==========
    private static StorageStrategy staticStorageStrategy;
    private static String staticUrl;
    
    // ========== 实例字段（用于Spring注入）==========
    private final StorageStrategy storageStrategy;
    
    @Value("${storage.remote.url:}")
    private String url;

    /**
     * 构造器注入 StorageStrategy
     */
    public FileStorageUtil(StorageStrategy storageStrategy) {
        this.storageStrategy = storageStrategy;
    }

    /**
     * Bean 创建完成后，将实例赋值给静态变量
     */
    @PostConstruct
    public void init() {
        FileStorageUtil.staticStorageStrategy = this.storageStrategy;
        FileStorageUtil.staticUrl = this.url;
        log.info("FileStorageUtil 初始化完成，存储类型: {}", storageStrategy.getType());
    }

    // ========== 静态工具方法 ==========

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
    public static String generateFilePath(String moduleName, String fileName) {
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
    public static String upload(MultipartFile file, String moduleName) {
        checkInitialized();
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_IS_EMPTY);
        }

        try {
            if(file.getOriginalFilename() == null || file.getOriginalFilename().isEmpty())
                throw new BusinessException("文件名不能为空");
            String filePath = generateFilePath(moduleName, file.getOriginalFilename());
            String url = staticStorageStrategy.upload(file, filePath);
            log.info("文件上传成功 [type={}]: {}", staticStorageStrategy.getType(), url);
            return url;
        } catch (Exception e) {
            log.error("文件上传失败 [type={}]: {}", staticStorageStrategy.getType(), e.getMessage(), e);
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
    public static String uploadWithPath(MultipartFile file, String filePath) {
        checkInitialized();
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_IS_EMPTY);
        }

        try {
            String url = staticStorageStrategy.upload(file, filePath);
            log.info("文件上传成功 [type={}]: {}", staticStorageStrategy.getType(), url);
            return url;
        } catch (Exception e) {
            log.error("文件上传失败 [type={}]: {}", staticStorageStrategy.getType(), e.getMessage(), e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传字节数组
     *
     * @param data     字节数组
     * @param filePath 存储路径
     * @param contentType 内容类型
     * @return 文件的完整访问 URL
     */
    public static String uploadBytes(byte[] data, String filePath, String contentType) {
        checkInitialized();
        if (data == null || data.length == 0) {
            throw new BusinessException("文件数据不能为空");
        }

        try {
            String url = staticStorageStrategy.uploadBytes(data, filePath, contentType);
            log.info("字节数组上传成功 [type={}]: {}", staticStorageStrategy.getType(), url);
            return url;
        } catch (Exception e) {
            log.error("字节数组上传失败 [type={}]: {}", staticStorageStrategy.getType(), e.getMessage(), e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除文件
     *
     * @param filePath 文件存储路径（相对路径）
     * @throws BusinessException 删除失败时抛出
     */
    public static void delete(String filePath) {
        checkInitialized();
        if (filePath == null || filePath.trim().isEmpty()) {
            log.warn("删除文件失败：文件路径为空");
            return;
        }

        try {
            staticStorageStrategy.delete(filePath);
            log.info("文件删除成功 [type={}]: {}", staticStorageStrategy.getType(), filePath);
        } catch (Exception e) {
            log.error("文件删除失败 [type={}]: {}", staticStorageStrategy.getType(), e.getMessage(), e);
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
    public static String getUrl(String filePath) {
        checkInitialized();
        if (filePath == null || filePath.trim().isEmpty()) {
            return null;
        }

        // 如果 URL，直接返回
        if (filePath.startsWith("http://") || filePath.startsWith("https://")) {
            return filePath;
        }

        // 根据不同存储类型构建 URL
        return staticStorageStrategy.getUrl(filePath);
    }

    /**
     * 下载文件
     *
     * @param filePath 文件存储路径（相对路径）
     * @return 文件输入流
     * @throws BusinessException 下载失败时抛出
     */
    public static InputStream download(String filePath) {
        checkInitialized();
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new BusinessException("文件路径不能为空");
        }

        try {
            InputStream inputStream = staticStorageStrategy.download(filePath);
            log.info("文件下载成功 [type={}]: {}", staticStorageStrategy.getType(), filePath);
            return inputStream;
        } catch (Exception e) {
            log.error("文件下载失败 [type={}]: {}", staticStorageStrategy.getType(), e.getMessage(), e);
            throw new BusinessException("文件下载失败: " + e.getMessage());
        }
    }

    /**
     * 获取文件扩展名
     *
     * @param fileName 文件名
     * @return 扩展名（不含点号），如：jpg, png
     */
    public static String getExtension(String fileName) {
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
    public static boolean isImage(String fileName) {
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
    public static boolean isDicom(String fileName) {
        String ext = getExtension(fileName);
        return "dcm".equals(ext) || "dicom".equals(ext);
    }

    /**
     * 获取当前使用的存储类型
     *
     * @return 存储类型标识
     */
    public static String getStorageType() {
        checkInitialized();
        return staticStorageStrategy.getType();
    }

    /**
     * 获取预览地址（KKFileView）
     *
     * @param fileUrl 文件访问URL
     * @return KKFileView预览地址
     */
    public static String getPreviewUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.trim().isEmpty()) {
            return null;
        }
        // KKFileView 在线预览地址格式：http://ip:port/onlinePreview?url=Base64编码后的文件地址
        String baseUrl = (staticUrl != null ? staticUrl : "http://localhost") + ":8012";
        String encodedUrl = java.util.Base64.getEncoder().encodeToString(fileUrl.getBytes());
        return baseUrl + "/onlinePreview?url=" + encodedUrl;
    }

    /**
     * 检查是否已初始化
     */
    private static void checkInitialized() {
        if (staticStorageStrategy == null) {
            throw new IllegalStateException("FileStorageUtil 尚未初始化，请确保 Spring 容器已启动");
        }
    }
}
