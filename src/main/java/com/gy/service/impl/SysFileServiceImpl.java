package com.gy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gy.common.exception.BusinessException;
import com.gy.common.result.ResultCode;
import com.gy.common.util.FileStorageUtil;
import com.gy.entity.SysFile;
import com.gy.mapper.SysFileMapper;
import com.gy.service.SysFileService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件 Service 实现
 *
 * @author gy
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile> implements SysFileService {

    @Resource
    private FileStorageUtil fileStorageUtil;

    @Override
    public SysFile upload(MultipartFile file) {
        // 1. 使用工具类上传文件到存储服务
        String fileUrl = fileStorageUtil.upload(file, "medical");

        // 2. 构建并保存文件记录
        SysFile sysFile = SysFile.builder()
                .fileName(file.getOriginalFilename())
                .fileUrl(fileUrl)
                .fileType(file.getContentType())
                .build();

        this.save(sysFile);
        log.info("文件上传成功: id={}, name={}, url={}", sysFile.getId(), sysFile.getFileName(), fileUrl);

        return sysFile;
    }

    @Override
    public void deleteFile(Long id) {
        SysFile sysFile = this.getById(id);
        if (sysFile == null) {
            throw new BusinessException(ResultCode.FILE_NOT_EXIST);
        }

        // 从 URL 中提取相对路径并删除
        String filePath = extractPathFromUrl(sysFile.getFileUrl());
        fileStorageUtil.delete(filePath);

        // 删除数据库记录
        this.removeById(id);
        log.info("文件删除成功: id={}", id);
    }

    @Override
    public String getFileUrl(Long id) {
        SysFile sysFile = this.getById(id);
        if (sysFile == null) {
            throw new BusinessException(ResultCode.FILE_NOT_EXIST);
        }
        return sysFile.getFileUrl();
    }

    @Override
    public String getFileUrl(String filePath) {
        return fileStorageUtil.getUrl(filePath);
    }

    /**
     * 从完整 URL 中提取相对路径
     */
    private String extractPathFromUrl(String fileUrl) {
        // 从 URL 中提取 medical/ 开头的路径
        int index = fileUrl.indexOf("medical/");
        if (index == -1) {
            // 如果找不到 medical/，尝试从最后一个 / 之后取路径
            return fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
        }
        return fileUrl.substring(index);
    }
}
