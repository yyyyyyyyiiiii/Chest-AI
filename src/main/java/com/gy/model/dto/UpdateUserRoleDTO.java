package com.gy.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 更新用户角色 DTO
 */
@Data
@Schema(description = "更新用户角色请求")
public class UpdateUserRoleDTO {

    @NotBlank(message = "角色不能为空")
    @Schema(description = "角色 (ADMIN/DOCTOR/USER)", example = "DOCTOR")
    private String role;
}
