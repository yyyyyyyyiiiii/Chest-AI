package com.gy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.gy.common.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 诊断任务实体
 *
 * @author gy
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName(value = "medical_task", autoResultMap = true)
@Schema(description = "诊断任务")
public class MedicalTask extends BaseEntity {

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务编号
     */
    @Schema(description = "任务编号")
    private String taskNo;

    /**
     * 关联文件ID
     */
    @Schema(description = "关联文件ID")
    private Long fileId;

    /**
     * 任务状态 (WAITING-等待中, PROCESSING-处理中, COMPLETED-已完成, CONFIRMED-已确认)
     */
    @Schema(description = "任务状态")
    private String status;

    /**
     * AI原始结果 (JSON格式)
     */
    @Schema(description = "AI原始结果")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object aiJson;

    /**
     * 医生修正结果 (JSON格式)
     */
    @Schema(description = "医生修正结果")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object doctorJson;
}
