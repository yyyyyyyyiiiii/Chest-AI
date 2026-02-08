package com.gy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gy.entity.SysDict;

import java.util.List;

/**
 * 字典 Service 接口
 *
 * @author gy
 */
public interface SysDictService extends IService<SysDict> {

    /**
     * 根据类型编码查询字典列表
     *
     * @param typeCode 类型编码
     * @return 字典列表
     */
    List<SysDict> listByTypeCode(String typeCode);

    /**
     * 根据类型编码和字典编码查询
     *
     * @param typeCode 类型编码
     * @param dictCode 字典编码
     * @return 字典信息
     */
    SysDict getByTypeAndCode(String typeCode, Integer dictCode);
}
