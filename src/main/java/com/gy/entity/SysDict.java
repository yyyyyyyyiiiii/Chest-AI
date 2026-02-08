package com.gy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.gy.common.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

/**
 * 字典实体
 *
 * @author gy
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
@Schema(description = "系统字典")
public class SysDict extends BaseEntity {

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 分类编码
     */
    @Schema(description = "分类编码")
    private String typeCode;

    /**
     * 字典编码 (如YOLO类别ID)
     */
    @Schema(description = "字典编码")
    private Integer dictCode;

    /**
     * 字典标签 (如病种名称)
     */
    @Schema(description = "字典标签")
    private String dictLabel;

    /**
     * 阈值
     */
    @Schema(description = "阈值")
    private BigDecimal threshold;
}
