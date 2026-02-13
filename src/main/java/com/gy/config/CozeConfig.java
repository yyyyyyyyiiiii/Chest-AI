package com.gy.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "coze")
public class CozeConfig {

    private String apiKey;

    private String workflowId;

    private String apiUrl;
}
