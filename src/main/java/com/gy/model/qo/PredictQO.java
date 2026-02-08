package com.gy.model.qo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 诊断预测请求对象
 */
@Data
@Schema(description = "诊断预测请求")
public class PredictQO implements Serializable {
    
    @Schema(description = "待诊断图片的URL")
    @JsonProperty("imageUrl")
    private String imageUrl;
    
    @Schema(description = "关联的任务ID")
    private Long taskId;
}
