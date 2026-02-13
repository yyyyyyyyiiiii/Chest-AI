package com.gy.service;

import com.gy.config.CozeConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CozeService {

    private final CozeConfig cozeConfig;
    private final ObjectMapper objectMapper;

    public String runWorkflow(String aiJson, String imageUrl) {
        log.info("开始调用 Coze 工作流...");
        log.info("AI诊断结果原始内容: {}", aiJson);
        log.info("图片URL: {}", imageUrl);
        log.info("API Key: {}", cozeConfig.getApiKey());
        log.info("Workflow ID: {}", cozeConfig.getWorkflowId());
        log.info("API URL: {}", cozeConfig.getApiUrl());

        try {
            // 构建请求体 JSON，确保 aiJson 作为普通字符串值被正确转义
            ObjectNode root = objectMapper.createObjectNode();
            root.put("workflow_id", cozeConfig.getWorkflowId());
            
            ObjectNode parameters = objectMapper.createObjectNode();
            // 关键：使用 put 方法，ObjectMapper 会自动处理转义
            parameters.put("input", aiJson != null ? aiJson : "");
            parameters.put("imageUrl", imageUrl != null ? imageUrl : "");
            
            root.set("parameters", parameters);

            String requestBody = objectMapper.writeValueAsString(root);
            log.info("请求体 JSON: {}", requestBody);
            
            // 提取 parameters.input 部分检查
            String parametersStr = objectMapper.writeValueAsString(parameters);
            log.info("parameters 部分: {}", parametersStr);

            // 创建 HTTP 连接
            URL url = new URL(cozeConfig.getApiUrl());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + cozeConfig.getApiKey());
            connection.setDoOutput(true);
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(60000);

            // 发送请求体
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            // 获取响应码
            int responseCode = connection.getResponseCode();
            log.info("响应码: {}", responseCode);

            // 读取响应
            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(
                            responseCode >= 400 ? connection.getErrorStream() : connection.getInputStream(),
                            StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
            }

            String responseStr = response.toString();
            log.info("响应内容: {}", responseStr);

            if (responseCode != 200) {
                throw new RuntimeException("Coze API 返回错误: " + responseCode + ", 内容: " + responseStr);
            }

            // 解析响应
            Map<String, Object> responseMap = objectMapper.readValue(responseStr, Map.class);
            Integer code = (Integer) responseMap.get("code");
            if (code == null || code != 0) {
                String msg = (String) responseMap.get("msg");
                throw new RuntimeException("Coze 工作流调用失败: " + msg);
            }

            // 解析返回结果
            Object data = responseMap.get("data");
            if (data != null) {
                String dataStr = data.toString();
                log.info("data 字段: {}", dataStr);

                // data 是一个 JSON 字符串，需要再次解析
                Map<String, Object> dataMap = objectMapper.readValue(dataStr, Map.class);
                Object output = dataMap.get("output");

                if (output != null) {
                    String result = output.toString();
                    log.info("AI 分析结果: {}", result);
                    return result;
                }
            }

            return "无返回结果";

        } catch (Exception e) {
            log.error("调用 Coze 工作流异常", e);
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("AI 分析失败: " + e.getMessage(), e);
        }
    }
}
