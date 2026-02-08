package com.gy.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.gy.common.context.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 自动填充处理器
 * <p>
 * 自动填充审计字段：create_time, update_time, create_user, update_user
 * 无需在业务代码中手动 set 这些字段
 * </p>
 *
 * @author gy
 */
@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入时填充
     * 填充字段：createTime, updateTime, createUser, updateUser
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        log.debug("开始插入填充...");
        
        // 填充时间字段
        LocalDateTime now = LocalDateTime.now();
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        
        // 填充用户字段（从 UserContext 获取当前用户ID）
        Long currentUserId = UserContext.getCurrentUserId();
        this.strictInsertFill(metaObject, "createUser", Long.class, currentUserId);
        this.strictInsertFill(metaObject, "updateUser", Long.class, currentUserId);
    }

    /**
     * 更新时填充
     * 填充字段：updateTime, updateUser
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        log.debug("开始更新填充...");
        
        // 填充更新时间
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        
        // 填充更新用户
        Long currentUserId = UserContext.getCurrentUserId();
        this.strictUpdateFill(metaObject, "updateUser", Long.class, currentUserId);
    }
}
