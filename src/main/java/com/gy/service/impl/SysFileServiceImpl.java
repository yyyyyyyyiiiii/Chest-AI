package com.gy.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gy.common.exception.BusinessException;
import com.gy.entity.SysFile;
import com.gy.mapper.SysFileMapper;
import com.gy.service.SysFileService;
import com.gy.storage.StorageStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 文件 Service 实现
 *
 * @author gy
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile> implements SysFileService {

    private final StorageStrategy storageStrategy;

    @Override
    public SysFile upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        log.info("开始处理文件上传: {}", file.getOriginalFilename());
        
        // 1. 生成存储路径: medical/20260130/a3f8b2c1_原文件名.jpg
        String originalFilename = file.getOriginalFilename();
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String uuid = IdUtil.fastSimpleUUID().substring(0, 8);
        String filePath = String.format("medical/%s/%s_%s", dateDir, uuid, originalFilename);

        // 2. 调用存储策略上传
        String fileUrl = storageStrategy.upload(file, filePath);
        log.info("文件上传到存储完成，URL: {}", fileUrl);

        // 3. 构建 SysFile 并保存到数据库
        SysFile sysFile = SysFile.builder()
                .fileName(originalFilename)
                .fileUrl(fileUrl)
                .fileType(file.getContentType())
                .build();
        
        log.debug("准备保存的SysFile对象: {}", sysFile);
        boolean saved = this.save(sysFile);
        log.info("数据库保存结果: {}, 生成的ID: {}", saved, sysFile.getId());
        
        if (!saved || sysFile.getId() == null) {
            log.error("文件保存失败或ID未生成");
            throw new BusinessException("文件保存失败");
        }
        
        log.info("文件上传成功: id={}, url={}", sysFile.getId(), fileUrl);
        
        return sysFile;
    }

    @Override
    public void deleteFile(Long id) {
        SysFile sysFile = this.getById(id);
        if (sysFile == null) {
            throw new BusinessException("文件不存在");
        }

        // 从 URL 中提取文件路径 (简化处理，实际可单独存储 filePath)
        String fileUrl = sysFile.getFileUrl();
        // 获取最后一个 / 之后的部分作为简化路径
        String filePath = fileUrl.substring(fileUrl.indexOf("medical/"));

        // 删除存储中的文件
        storageStrategy.delete(filePath);

        // 删除数据库记录
        this.removeById(id);
        log.info("文件删除成功: id={}", id);
    }
}
