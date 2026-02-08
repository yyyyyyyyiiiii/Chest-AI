package com.gy.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gy.common.annotation.OperationLog;
import com.gy.entity.SysLog;
import com.gy.service.SysLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 系统日志控制器
 *
 * @author gy
 */
@RestController
@RequestMapping("/log")
@RequiredArgsConstructor
@Tag(name = "系统日志管理", description = "系统操作日志相关接口")
public class SysLogController {

    private final SysLogService sysLogService;

    /**
     * 分页查询日志列表
     *
     * @param current   当前页
     * @param size      每页大小
     * @param username  操作人用户名（可选）
     * @param startTime 开始时间（可选）
     * @param endTime   结束时间（可选）
     * @return 分页结果（自动包装为 Result）
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询日志列表", description = "支持按操作人和时间范围筛选")
    @OperationLog(module = "日志管理", action = "查询日志列表")
    public IPage<SysLog> list(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "操作人用户名") @RequestParam(required = false) String username,
            @Parameter(description = "开始时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {

        Page<SysLog> page = new Page<>(current, size);
        return sysLogService.queryLogPage(page, username, startTime, endTime);
    }
}
