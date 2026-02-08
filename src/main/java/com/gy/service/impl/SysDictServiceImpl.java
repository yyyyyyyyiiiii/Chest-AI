package com.gy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gy.entity.SysDict;
import com.gy.mapper.SysDictMapper;
import com.gy.service.SysDictService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 字典 Service 实现
 *
 * @author gy
 */
@Service
public class SysDictServiceImpl extends ServiceImpl<SysDictMapper, SysDict> implements SysDictService {

    @Override
    public List<SysDict> listByTypeCode(String typeCode) {
        return this.list(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getTypeCode, typeCode)
                .orderByAsc(SysDict::getDictCode));
    }

    @Override
    public SysDict getByTypeAndCode(String typeCode, Integer dictCode) {
        return this.getOne(new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getTypeCode, typeCode)
                .eq(SysDict::getDictCode, dictCode));
    }
}
