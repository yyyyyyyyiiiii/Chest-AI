package com.gy.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 诊断结果显示对象 (对应 AI 返回的 data 节点)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "诊断结果显示对象")
public class PredictVO {

    @JsonProperty("image_width")
    private Integer imageWidth;
    
    @JsonProperty("image_height")
    private Integer imageHeight;
    
    private Integer count;
    private List<ResultItem> results;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResultItem {
        @JsonProperty("class_id")
        private Integer classId;
        
        @JsonProperty("class_name")
        private String className;
        
        private Double score;
        private List<Integer> box; // [x_min, y_min, x_max, y_max]
    }
}
