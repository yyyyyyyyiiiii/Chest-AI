package com.gy.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gy.common.exception.BusinessException;
import com.gy.common.result.ResultCode;
import com.gy.entity.MedicalTask;
import com.gy.mapper.MedicalTaskMapper;
import com.gy.model.qo.PredictQO;
import com.gy.model.vo.AiResult;
import com.gy.model.vo.PredictVO;
import com.gy.service.MedicalTaskService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 诊断任务 Service 实现
 *
 * @author gy
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MedicalTaskServiceImpl extends ServiceImpl<MedicalTaskMapper, MedicalTask> implements MedicalTaskService {

    /**
     * 任务状态常量
     */
    public static final String STATUS_WAITING = "WAITING";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CONFIRMED = "CONFIRMED";

    private final RestTemplate restTemplate;

    @Value("${storage.remote.url}")
    private String url;

    private String aiUrl;

    /**
     * 初始化方法，在依赖注入完成后构建完整的AI服务URL
     */
    @PostConstruct
    public void init() {
        this.aiUrl = url + ":8000/predict_url";
    }
    
    /**
     * 校验AI服务是否可用
     * @throws BusinessException 如果AI服务不可用
     */
    private void validateAiService() {
        try {
            URL url = new URL(aiUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(3000); // 3秒超时
            connection.setReadTimeout(3000);
            
            int responseCode = connection.getResponseCode();
            connection.disconnect();
            
            log.info("AI服务健康检查 - URL: {}, 状态码: {}", aiUrl, responseCode);
            
            // 如果能连接上，认为服务可用
            if (responseCode >= 200 && responseCode < 500) {
                return; // 服务可用
            }
            
        } catch (Exception e) {
            log.error("AI服务连接失败 - URL: {}, 错误: {}", aiUrl, e.getMessage());
        }
        
        // 如果连接失败或返回5xx错误，抛出异常
        throw new BusinessException(ResultCode.AI_SERVICE_ERROR, "AI服务不可用，请检查服务是否启动");
    }

    @Override
    public PredictVO diagnose(PredictQO predictQO) {
        // 首先校验AI服务是否可用
        validateAiService();
        
        // 调用 AI 服务，处理 AiResult<PredictVO> 包装
        ParameterizedTypeReference<AiResult<PredictVO>> responseType = 
            new ParameterizedTypeReference<AiResult<PredictVO>>() {};
            
        ResponseEntity<AiResult<PredictVO>> responseEntity = restTemplate.exchange(
            this.aiUrl,
            HttpMethod.POST,
            new HttpEntity<>(predictQO),
            responseType
        );

        AiResult<PredictVO> aiResult = responseEntity.getBody();
        PredictVO response = (aiResult != null) ? aiResult.getData() : null;

        if (predictQO.getTaskId() != null) {
            // 更新数据库中的 AI 结果
            MedicalTask task = getById(predictQO.getTaskId());
            if (task != null) {
                task.setAiJson(response);
                task.setStatus(STATUS_COMPLETED);
                // 设置更新时间和更新人
                task.setUpdateTime(LocalDateTime.now());
                updateById(task);
                log.info("任务 {} 诊断完成，状态更新为 COMPLETED", task.getTaskNo());
            }
        }
        
        return response;
    }

    @Override
    public MedicalTask getByTaskNo(String taskNo) {
        return this.getOne(new LambdaQueryWrapper<MedicalTask>()
                .eq(MedicalTask::getTaskNo, taskNo));
    }

    @Override
    public String generateTaskNo() {
        // 格式: TASK + 日期(yyyyMMdd) + 8位随机字符
        String dateStr = DateUtil.format(LocalDateTime.now(), "yyyyMMdd");
        String randomStr = IdUtil.fastSimpleUUID().substring(0, 8).toUpperCase();
        return "TASK" + dateStr + randomStr;
    }

    @Override
    public boolean updateStatus(Long id, String status) {
        return this.update(new LambdaUpdateWrapper<MedicalTask>()
                .eq(MedicalTask::getId, id)
                .set(MedicalTask::getStatus, status));
    }

    @Override
    public boolean confirmDiagnosis(Long id, Object doctorJson) {
        MedicalTask task = this.getById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.TASK_NOT_EXIST);
        }
        
        // 只有已完成的任务才能确认
        if (!STATUS_COMPLETED.equals(task.getStatus())) {
            throw new BusinessException(ResultCode.TASK_STATUS_ERROR, "只有已完成的任务才能确认");
        }
        
        task.setDoctorJson(doctorJson);
        task.setUpdateTime(LocalDateTime.now());
        task.setStatus(STATUS_CONFIRMED);

        return this.updateById(task);
    }
}
