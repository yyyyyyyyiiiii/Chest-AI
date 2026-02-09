package com.gy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gy.common.annotation.OperationLog;
import com.gy.entity.SysFile;
import com.gy.service.SysFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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
     * 上传文件
     */
    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    @OperationLog(module = "文件管理", action = "上传文件")
    public SysFile upload(@RequestParam("file") MultipartFile file) {
        log.info("收到文件上传请求: {}", file.getOriginalFilename());
        return sysFileService.upload(file);
    }

    /**
     * 批量上传文件
     */
    @Operation(summary = "批量上传文件")
    @PostMapping("/upload/batch")
    @OperationLog(module = "文件管理", action = "批量上传文件")
    public List<SysFile> uploadBatch(@RequestParam("files") List<MultipartFile> files) {
        log.info("收到批量文件上传请求，数量: {}", files.size());
        return files.stream()
                .map(sysFileService::upload)
                .toList();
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
                .like(fileName != null && !fileName.isEmpty(), SysFile::getFileName, fileName)
                .eq(fileType != null && !fileType.isEmpty(), SysFile::getFileType, fileType)
                .orderByDesc(SysFile::getCreateTime);

        return sysFileService.page(page, wrapper);
    }

    /**
     * 获取所有文件列表
     */
    @Operation(summary = "获取所有文件列表")
    @GetMapping("/list")
    public List<SysFile> list() {
        return sysFileService.list();
    }

    /**
     * 根据ID查询文件
     */
    @Operation(summary = "根据ID查询文件")
    @GetMapping("/{id}")
    public SysFile getById(@PathVariable Long id) {
        return sysFileService.getById(id);
    }

    /**
     * 获取文件访问URL
     */
    @Operation(summary = "获取文件访问URL")
    @GetMapping("/{id}/url")
    public String getFileUrl(@PathVariable Long id) {
        return sysFileService.getFileUrl(id);
    }

    /**
     * 下载文件
     */
    @Operation(summary = "下载文件")
    @GetMapping("/{id}/download")
    public void download(@PathVariable Long id, HttpServletResponse response) throws Exception {
        SysFile sysFile = sysFileService.getById(id);
        if (sysFile == null) {
            response.sendError(404, "文件不存在");
            return;
        }

        // 设置响应头
        response.setContentType(sysFile.getFileType());
        String encodedFileName = URLEncoder.encode(sysFile.getFileName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"");

        // 重定向到文件URL
        response.sendRedirect(sysFile.getFileUrl());
    }

    /**
     * 删除文件
     */
    @Operation(summary = "删除文件")
    @DeleteMapping("/{id}")
    @OperationLog(module = "文件管理", action = "删除文件")
    public Boolean delete(@PathVariable Long id) {
        sysFileService.deleteFile(id);
        return true;
    }

    /**
     * 批量删除文件
     */
    @Operation(summary = "批量删除文件")
    @DeleteMapping("/batch")
    @OperationLog(module = "文件管理", action = "批量删除文件")
    public Boolean deleteBatch(@RequestBody List<Long> ids) {
        ids.forEach(sysFileService::deleteFile);
        return true;
    }
}
