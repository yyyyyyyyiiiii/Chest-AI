package com.gy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gy.common.annotation.OperationLog;
import com.gy.common.exception.BusinessException;
import com.gy.common.result.ResultCode;
import com.gy.entity.SysDict;
import com.gy.service.SysDictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典管理 Controller
 *
 * @author gy
 */
@Tag(name = "字典管理")
@RestController
@RequestMapping("/dict")
@RequiredArgsConstructor
@Validated
public class SysDictController {

    private final SysDictService sysDictService;

    /**
     * 分页查询字典列表
     */
    @Operation(summary = "分页查询字典列表")
    @GetMapping("/page")
    public Page<SysDict> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "类型编码") @RequestParam(required = false) String typeCode,
            @Parameter(description = "字典标签(模糊)") @RequestParam(required = false) String dictLabel) {
        
        Page<SysDict> page = new Page<>(current, size);
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<SysDict>()
                .eq(typeCode != null, SysDict::getTypeCode, typeCode)
                .like(dictLabel != null, SysDict::getDictLabel, dictLabel)
                .orderByAsc(SysDict::getTypeCode)
                .orderByAsc(SysDict::getDictCode);
        
        return sysDictService.page(page, wrapper);
    }

    /**
     * 根据类型编码查询字典列表
     */
    @Operation(summary = "根据类型编码查询字典列表")
    @GetMapping("/type/{typeCode}")
    public List<SysDict> listByType(@PathVariable String typeCode) {
        return sysDictService.listByTypeCode(typeCode);
    }

    /**
     * 根据ID查询字典
     */
    @Operation(summary = "根据ID查询字典")
    @GetMapping("/{id}")
    public SysDict getById(@PathVariable Integer id) {
        SysDict dict = sysDictService.getById(id);
        if (dict == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "字典不存在");
        }
        return dict;
    }

    /**
     * 新增字典
     */
    @Operation(summary = "新增字典")
    @PostMapping
    @OperationLog(module = "字典管理", action = "新增字典")
    public Boolean save(@RequestBody SysDict dict) {
        return sysDictService.save(dict);
    }

    /**
     * 更新字典
     */
    @Operation(summary = "更新字典")
    @PutMapping
    @OperationLog(module = "字典管理", action = "更新字典")
    public Boolean update(@RequestBody SysDict dict) {
        if (sysDictService.getById(dict.getId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "字典不存在");
        }
        return sysDictService.updateById(dict);
    }

    /**
     * 删除字典
     */
    @Operation(summary = "删除字典")
    @DeleteMapping("/{id}")
    @OperationLog(module = "字典管理", action = "删除字典")
    public Boolean delete(@PathVariable Integer id) {
        return sysDictService.removeById(id);
    }

    /**
     * 批量删除字典
     */
    @Operation(summary = "批量删除字典")
    @DeleteMapping("/batch")
    @OperationLog(module = "字典管理", action = "批量删除字典")
    public Boolean deleteBatch(@RequestBody List<Integer> ids) {
        return sysDictService.removeByIds(ids);
    }
}
