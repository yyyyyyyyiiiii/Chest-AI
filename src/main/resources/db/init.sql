-- =====================================================
-- 智能医疗辅助诊断系统 - 数据库初始化脚本
-- 数据库: chest_ai
-- 字符集: utf8mb4
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `chest_ai` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `chest_ai`;

-- =====================================================
-- 1. 用户表
-- =====================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '账号',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `role` varchar(20) DEFAULT 'DOCTOR' COMMENT '角色(ADMIN-管理员,DOCTOR-医生)',
  `status` tinyint DEFAULT 1 COMMENT '状态(1-正常,0-禁用)',
  -- 审计字段
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人ID',
  `update_user` bigint DEFAULT NULL COMMENT '更新人ID',
  `is_deleted` tinyint DEFAULT 0 COMMENT '逻辑删除(0-未删除,1-已删除)',
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 初始化管理员账号 (密码: admin123，实际生产需要加密)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role`, `status`, `create_time`, `update_time`, `create_user`, `update_user`) 
VALUES ('admin', 'admin123', '系统管理员', 'ADMIN', 1, NOW(), NOW(), 1, 1);

-- =====================================================
-- 2. 文件表
-- =====================================================
DROP TABLE IF EXISTS `sys_file`;
CREATE TABLE `sys_file` (
  `id` bigint NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `file_name` varchar(255) DEFAULT NULL COMMENT '文件名',
  `file_url` varchar(500) NOT NULL COMMENT '文件URL',
  `file_type` varchar(20) DEFAULT NULL COMMENT '文件类型',
  -- 审计字段
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人ID',
  `update_user` bigint DEFAULT NULL COMMENT '更新人ID',
  `is_deleted` tinyint DEFAULT 0 COMMENT '逻辑删除(0-未删除,1-已删除)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件表';

-- =====================================================
-- 3. 字典表
-- =====================================================
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict` (
  `id` int NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `type_code` varchar(50) DEFAULT NULL COMMENT '分类编码',
  `dict_code` int DEFAULT NULL COMMENT '字典编码(如YOLO类别ID)',
  `dict_label` varchar(50) DEFAULT NULL COMMENT '字典标签(如病种名称)',
  `threshold` decimal(3,2) DEFAULT 0.25 COMMENT '阈值',
  -- 审计字段
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人ID',
  `update_user` bigint DEFAULT NULL COMMENT '更新人ID',
  `is_deleted` tinyint DEFAULT 0 COMMENT '逻辑删除(0-未删除,1-已删除)',
  KEY `idx_type_code` (`type_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典表';

-- 初始化病种字典数据 (示例)
INSERT INTO `sys_dict` (`type_code`, `dict_code`, `dict_label`, `threshold`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
('DISEASE', 0, '心脏增大', 0.25, NOW(), NOW(), 1, 1),
('DISEASE', 1, '肺结节', 0.30, NOW(), NOW(), 1, 1),
('DISEASE', 2, '肺炎', 0.25, NOW(), NOW(), 1, 1),
('DISEASE', 3, '肺气肿', 0.25, NOW(), NOW(), 1, 1),
('DISEASE', 4, '胸腔积液', 0.25, NOW(), NOW(), 1, 1),
('DISEASE', 5, '肺不张', 0.25, NOW(), NOW(), 1, 1);

-- =====================================================
-- 4. 诊断任务表
-- =====================================================
DROP TABLE IF EXISTS `medical_task`;
CREATE TABLE `medical_task` (
  `id` bigint NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `task_no` varchar(50) NOT NULL COMMENT '任务编号',
  `file_id` bigint NOT NULL COMMENT '关联文件ID',
  `status` varchar(20) DEFAULT 'WAITING' COMMENT '状态(WAITING-等待中,PROCESSING-处理中,COMPLETED-已完成,CONFIRMED-已确认)',
  `ai_json` json DEFAULT NULL COMMENT 'AI原始结果',
  `doctor_json` json DEFAULT NULL COMMENT '医生修正结果',
  -- 审计字段
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人ID',
  `update_user` bigint DEFAULT NULL COMMENT '更新人ID',
  `is_deleted` tinyint DEFAULT 0 COMMENT '逻辑删除(0-未删除,1-已删除)',
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_file_id` (`file_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='诊断任务表';

-- =====================================================
-- 5. 系统日志表
-- =====================================================
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log` (
  `id` bigint NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `user_id` bigint DEFAULT NULL COMMENT '操作人ID',
  `username` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
  `module` varchar(50) DEFAULT NULL COMMENT '模块',
  `action` varchar(50) DEFAULT NULL COMMENT '动作',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';
