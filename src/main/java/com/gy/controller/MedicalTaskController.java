package com.gy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gy.common.annotation.OperationLog;
import com.gy.common.context.UserContext;
import com.gy.common.exception.BusinessException;
import com.gy.common.result.ResultCode;
import com.gy.common.util.FileStorageUtil;
import com.gy.common.util.PdfReportUtil;
import com.gy.entity.MedicalTask;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gy.entity.SysFile;
import com.gy.model.qo.PredictQO;
import com.gy.model.vo.PredictVO;
import com.gy.service.CozeService;
import com.gy.service.MedicalTaskService;
import com.gy.service.SysFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 诊断任务 Controller
 *
 * @author gy
 */
@Tag(name = "诊断中心")
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
@Validated
@Slf4j
public class MedicalTaskController {

    @Resource
    private MedicalTaskService medicalTaskService;

    @Resource
    private SysFileService sysFileService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private CozeService cozeService;

    @Resource
    private ObjectMapper objectMapper;

    // Redis 缓存键前缀
    private static final String PDF_PREVIEW_CACHE_KEY = "pdf:preview:";
    // 缓存有效期：30分钟
    private static final long CACHE_VALIDITY_MINUTES = 30;

    /**
     * 分页查询任务列表
     */
    @Operation(summary = "分页查询任务列表")
    @GetMapping("/page")
    public Page<MedicalTask> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "任务编号(模糊)") @RequestParam(required = false) String taskNo,
            @Parameter(description = "状态") @RequestParam(required = false) String status) {
        
        Page<MedicalTask> page = new Page<>(current, size);
        LambdaQueryWrapper<MedicalTask> wrapper = new LambdaQueryWrapper<MedicalTask>()
                .like(taskNo != null, MedicalTask::getTaskNo, taskNo)
                .eq(status != null, MedicalTask::getStatus, status)
                .orderByDesc(MedicalTask::getCreateTime);
        
        return medicalTaskService.page(page, wrapper);
    }

    /**
     * 根据ID查询任务详情
     */
    @Operation(summary = "根据ID查询任务详情")
    @GetMapping("/{id}")
    public MedicalTask getById(@PathVariable Long id) {
        MedicalTask task = medicalTaskService.getById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.TASK_NOT_EXIST);
        }
        return task;
    }

    /**
     * 根据任务编号查询
     */
    @Operation(summary = "根据任务编号查询")
    @GetMapping("/no/{taskNo}")
    public MedicalTask getByTaskNo(@PathVariable String taskNo) {
        MedicalTask task = medicalTaskService.getByTaskNo(taskNo);
        if (task == null) {
            throw new BusinessException(ResultCode.TASK_NOT_EXIST);
        }
        return task;
    }

    /**
     * 创建诊断任务
     */
    @Operation(summary = "创建诊断任务")
    @PostMapping
    @OperationLog(module = "诊断中心", action = "创建诊断任务")
    public MedicalTask create(@RequestBody Map<String, Object> requestData) {
        log.info("收到创建任务请求: {}", requestData);
        
        // 从请求数据中提取fileId
        Long fileId = null;
        Object fileIdObj = requestData.get("fileId");
        if (fileIdObj instanceof Number) {
            fileId = ((Number) fileIdObj).longValue();
        } else if (fileIdObj instanceof String) {
            try {
                fileId = Long.parseLong((String) fileIdObj);
            } catch (NumberFormatException e) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "fileId格式错误");
            }
        }
        
        if (fileId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "缺少fileId参数");
        }
        
        // 创建任务对象
        MedicalTask task = new MedicalTask();
        task.setFileId(fileId);
        
        // 自动生成任务编号
        task.setTaskNo(medicalTaskService.generateTaskNo());
        // 设置初始状态
        task.setStatus("WAITING");
        
        // 从 ThreadLocal 获取当前用户信息
        Long currentUserId = UserContext.getCurrentUserId();
        log.info("当前用户ID: {}", currentUserId);
        
        task.setCreateUser(currentUserId);
        task.setUpdateUser(currentUserId);
        
        medicalTaskService.save(task);
        log.info("任务创建成功，ID: {}, TaskNo: {}", task.getId(), task.getTaskNo());
        return task;
    }

    /**
     * 更新任务
     */
    @Operation(summary = "更新任务")
    @PutMapping
    @OperationLog(module = "诊断中心", action = "更新任务")
    public Boolean update(@RequestBody MedicalTask task) {
        if (medicalTaskService.getById(task.getId()) == null) {
            throw new BusinessException(ResultCode.TASK_NOT_EXIST);
        }
        return medicalTaskService.updateById(task);
    }

    /**
     * 更新任务状态
     */
    @Operation(summary = "更新任务状态")
    @PutMapping("/{id}/status")
    @OperationLog(module = "诊断中心", action = "更新任务状态")
    public Boolean updateStatus(
            @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam String status) {
        if (medicalTaskService.getById(id) == null) {
            throw new BusinessException(ResultCode.TASK_NOT_EXIST);
        }
        return medicalTaskService.updateStatus(id, status);
    }

    /**
     * 医生确认诊断结果
     */
    @Operation(summary = "医生确认诊断结果")
    @PostMapping("/{id}/confirm")
    @OperationLog(module = "诊断中心", action = "确认诊断报告")
    public Boolean confirm(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> doctorJson) {
        return medicalTaskService.confirmDiagnosis(id, doctorJson);
    }

    /**
     * 发起 AI 诊断
     */
    @Operation(summary = "发起AI诊断")
    @PostMapping("/diagnose")
    @OperationLog(module = "诊断中心", action = "执行AI分析")
    public PredictVO diagnose(@RequestBody PredictQO predictQO) {
        return medicalTaskService.diagnose(predictQO);
    }

    /**
     * 删除任务
     */
    @Operation(summary = "删除任务")
    @DeleteMapping("/{id}")
    @OperationLog(module = "诊断中心", action = "删除任务")
    public Boolean delete(@PathVariable Long id) {
        return medicalTaskService.removeById(id);
    }

    /**
     * 批量删除任务
     */
    @Operation(summary = "批量删除任务")
    @DeleteMapping("/batch")
    @OperationLog(module = "诊断中心", action = "批量删除任务")
    public Boolean deleteBatch(@RequestBody List<Long> ids) {
        return medicalTaskService.removeByIds(ids);
    }

    /**
     * 导出诊断报告 PDF
     */
    @Operation(summary = "导出诊断报告PDF")
    @GetMapping("/{id}/export-pdf")
    @OperationLog(module = "诊断中心", action = "导出诊断报告")
    public void exportPdf(@PathVariable Long id, HttpServletResponse response) throws Exception {
        log.info("导出诊断报告PDF, 任务ID: {}", id);

        // 查询任务详情
        MedicalTask task = medicalTaskService.getById(id);
        if (task == null) {
            response.sendError(404, "任务不存在");
            return;
        }

        // 查询文件信息
        SysFile fileInfo = null;
        if (task.getFileId() != null) {
            fileInfo = sysFileService.getById(task.getFileId());
        }

        // 生成PDF
        byte[] pdfBytes = PdfReportUtil.generateDiagnosisReport(task, fileInfo);

        // 设置响应头
        String fileName = URLEncoder.encode(
            "诊断报告_" + task.getTaskNo() + ".pdf", 
            StandardCharsets.UTF_8
        ).replaceAll("\\+", "%20");

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        response.setContentLength(pdfBytes.length);

        // 写入响应流
        response.getOutputStream().write(pdfBytes);
        response.getOutputStream().flush();

        log.info("诊断报告PDF导出成功, 任务编号: {}", task.getTaskNo());
    }

    /**
     * 获取诊断报告 PDF 预览 URL（用于 KKFileView）
     * <p>
     * 生成 PDF 并上传到服务器，返回文件 URL。
     * 使用缓存机制防止重复上传，缓存有效期 30 分钟。
     * </p>
     */
    @Operation(summary = "获取诊断报告PDF预览URL")
    @RequestMapping(value = "/{id}/preview-pdf", method = RequestMethod.GET)
    @OperationLog(module = "诊断中心", action = "获取PDF预览链接")
    public Map<String, String> previewPdf(@PathVariable Long id) {
        log.info("获取诊断报告PDF预览URL, 任务ID: {}", id);

        // 检查 Redis 缓存
        String cacheKey = PDF_PREVIEW_CACHE_KEY + id;
        String cachedUrl = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cachedUrl != null && !cachedUrl.isEmpty()) {
            log.info("使用 Redis 缓存的 PDF 预览 URL, 任务ID: {}", id);
            return Map.of("url", cachedUrl);
        }

        // 查询任务详情
        MedicalTask task = medicalTaskService.getById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.TASK_NOT_EXIST);
        }

        // 查询文件信息
        SysFile fileInfo = null;
        if (task.getFileId() != null) {
            fileInfo = sysFileService.getById(task.getFileId());
        }

        // 生成PDF
        byte[] pdfBytes = PdfReportUtil.generateDiagnosisReport(task, fileInfo);

        // 上传到服务器
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String filePath = "reports/" + dateStr + "/report_" + task.getTaskNo() + ".pdf";
        String fileUrl = FileStorageUtil.uploadBytes(pdfBytes, filePath, "application/pdf");

        // 生成 KKFileView 预览地址
        String previewUrl = FileStorageUtil.getPreviewUrl(fileUrl);

        // 存入 Redis 缓存，设置 30 分钟过期
        stringRedisTemplate.opsForValue().set(cacheKey, previewUrl, CACHE_VALIDITY_MINUTES, TimeUnit.MINUTES);

        log.info("诊断报告PDF上传成功, 任务编号: {}, URL: {}, 预览地址: {}", task.getTaskNo(), fileUrl, previewUrl);

        return Map.of("url", previewUrl);
    }

    /**
     * AI 一键分析（调用 Coze 工作流）
     */
    @Operation(summary = "AI一键分析")
    @PostMapping("/{id}/ai-analyze")
    @OperationLog(module = "诊断中心", action = "AI一键分析")
    public Map<String, String> aiAnalyze(@PathVariable Long id) {
        log.info("AI一键分析，任务ID: {}", id);

        // 查询任务详情
        MedicalTask task = medicalTaskService.getById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.TASK_NOT_EXIST);
        }

        // 检查是否有AI诊断结果
        if (task.getAiJson() == null) {
            throw new BusinessException(400, "请先完成AI诊断");
        }

        // 查询文件信息
        String imageUrl = null;
        if (task.getFileId() != null) {
            SysFile fileInfo = sysFileService.getById(task.getFileId());
            if (fileInfo != null) {
                imageUrl = fileInfo.getFileUrl();
            }
        }

        // 调用 Coze 工作流
        // 将 aiJson 对象转换为标准 JSON 字符串
        String aiJsonStr;
        try {
            if (task.getAiJson() != null) {
                aiJsonStr = objectMapper.writeValueAsString(task.getAiJson());
            } else {
                aiJsonStr = null;
            }
        } catch (Exception e) {
            throw new BusinessException(500, "AI诊断数据格式错误");
        }
        String result = cozeService.runWorkflow(aiJsonStr, imageUrl);

        log.info("AI一键分析完成，任务ID: {}, 结果: {}", id, result);

        return Map.of("result", result);
    }
}
