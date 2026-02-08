package com.gy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gy.common.annotation.OperationLog;
import com.gy.common.exception.BusinessException;
import com.gy.common.result.ResultCode;
import com.gy.entity.SysFile;
import com.gy.service.SysFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件管理 Controller
 *
 * @author gy
 */
@Tag(name = "文件管理")
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Validated
@Slf4j
public class SysFileController {

    private final SysFileService sysFileService;

    /**
     * 上传文件（集成存储策略）
     */
    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    @OperationLog(module = "文件管理", action = "上传文件")
    public SysFile upload(@RequestParam("file") MultipartFile file) {
        log.info("收到文件上传请求: {}", file.getOriginalFilename());
        // 调用 Service 层，自动根据配置选择存储策略（腾讯云/阿里云/MinIO/本地）
        SysFile result = sysFileService.upload(file);
        log.info("文件上传完成，返回ID: {}", result.getId());
        
        // 确保返回的对象包含所有必要字段
        log.debug("返回的SysFile对象: id={}, fileName={}, fileUrl={}", 
                 result.getId(), result.getFileName(), result.getFileUrl());
        
        return result;
    }

    /**
     * 分页查询文件列表
     */
    @Operation(summary = "分页查询文件列表")
    @GetMapping("/page")
    public Page<SysFile> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "文件名(模糊)") @RequestParam(required = false) String fileName,
            @Parameter(description = "文件类型") @RequestParam(required = false) String fileType) {
        
        Page<SysFile> page = new Page<>(current, size);
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<SysFile>()
                .like(fileName != null, SysFile::getFileName, fileName)
                .eq(fileType != null, SysFile::getFileType, fileType)
                .orderByDesc(SysFile::getCreateTime);
        
        return sysFileService.page(page, wrapper);
    }

    /**
     * 根据ID查询文件
     */
    @Operation(summary = "根据ID查询文件")
    @GetMapping("/{id}")
    public SysFile getById(@PathVariable Long id) {
        SysFile file = sysFileService.getById(id);
        if (file == null) {
            throw new BusinessException(ResultCode.FILE_NOT_EXIST);
        }
        return file;
    }

    /**
     * 新增文件记录
     */
    @Operation(summary = "新增文件记录")
    @PostMapping
    @OperationLog(module = "文件管理", action = "新增文件")
    public Boolean save(@RequestBody SysFile file) {
        return sysFileService.save(file);
    }

    /**
     * 更新文件记录
     */
    @Operation(summary = "更新文件记录")
    @PutMapping
    @OperationLog(module = "文件管理", action = "更新文件")
    public Boolean update(@RequestBody SysFile file) {
        if (sysFileService.getById(file.getId()) == null) {
            throw new BusinessException(ResultCode.FILE_NOT_EXIST);
        }
        return sysFileService.updateById(file);
    }

    /**
     * 删除文件（同步删除存储中的文件）
     */
    @Operation(summary = "删除文件")
    @DeleteMapping("/{id}")
    @OperationLog(module = "文件管理", action = "删除文件")
    public Boolean delete(@PathVariable Long id) {
        sysFileService.deleteFile(id);
        return true;
    }

    /**
     * 批量删除文件记录
     */
    @Operation(summary = "批量删除文件记录")
    @DeleteMapping("/batch")
    @OperationLog(module = "文件管理", action = "批量删除文件")
    public Boolean deleteBatch(@RequestBody List<Long> ids) {
        return sysFileService.removeByIds(ids);
    }
}
