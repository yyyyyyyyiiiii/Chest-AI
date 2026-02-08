package com.gy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gy.entity.SysLog;

import java.time.LocalDateTime;

/**
 * 系统日志服务接口
 *
 * @author gy
 */
public interface SysLogService extends IService<SysLog> {

    /**
     * 分页查询日志
     *
     * @param page      分页参数
     * @param username  操作人用户名
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 分页结果
     */
    IPage<SysLog> queryLogPage(Page<SysLog> page, String username, LocalDateTime startTime, LocalDateTime endTime);
}
