package com.gy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gy.entity.SysLog;
import com.gy.mapper.SysLogMapper;
import com.gy.service.SysLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 系统日志服务实现
 *
 * @author gy
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    @Override
    public IPage<SysLog> queryLogPage(Page<SysLog> page, String username, LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();

        // 按用户名模糊查询
        if (StringUtils.hasText(username)) {
            wrapper.like(SysLog::getUsername, username);
        }

        // 按时间范围查询
        if (startTime != null) {
            wrapper.ge(SysLog::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(SysLog::getCreateTime, endTime);
        }

        // 按时间倒序排列（最新的在前面）
        wrapper.orderByDesc(SysLog::getCreateTime);

        return this.page(page, wrapper);
    }
}
