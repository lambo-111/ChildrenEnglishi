-- ============================================
-- 数据同步相关表结构
-- 用于业务数据库和统计数据库之间的ETL同步
-- ============================================

-- 数据同步任务表（记录每次同步任务的状态）
CREATE TABLE IF NOT EXISTS `data_sync_task` (
  `task_id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `task_name` varchar(100) NOT NULL COMMENT '任务名称',
  `source_table` varchar(100) NOT NULL COMMENT '源表名（业务库）',
  `target_table` varchar(100) NOT NULL COMMENT '目标表名（统计库）',
  `sync_type` varchar(20) NOT NULL COMMENT '同步类型：INCREMENTAL=增量, FULL=全量',
  `sync_status` varchar(20) DEFAULT 'PENDING' COMMENT '同步状态：PENDING=待执行, RUNNING=执行中, SUCCESS=成功, FAILED=失败',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `sync_count` bigint DEFAULT 0 COMMENT '同步数据条数',
  `error_message` text DEFAULT NULL COMMENT '错误信息',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`task_id`),
  KEY `idx_source_table` (`source_table`),
  KEY `idx_sync_status` (`sync_status`),
  KEY `idx_sync_type` (`sync_type`),
  KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据同步任务表';

-- 数据同步记录表（记录每条数据的同步状态）
CREATE TABLE IF NOT EXISTS `data_sync_record` (
  `record_id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `source_table` varchar(100) NOT NULL COMMENT '源表名',
  `source_id` varchar(100) NOT NULL COMMENT '源数据ID（主键）',
  `sync_type` varchar(20) NOT NULL COMMENT '同步类型：INCREMENTAL=增量, FULL=全量',
  `sync_status` varchar(20) DEFAULT 'PENDING' COMMENT '同步状态：PENDING=待同步, SYNCED=已同步, FAILED=同步失败',
  `sync_time` datetime DEFAULT NULL COMMENT '同步时间',
  `task_id` bigint DEFAULT NULL COMMENT '关联的任务ID',
  `error_message` text DEFAULT NULL COMMENT '错误信息',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`record_id`),
  UNIQUE KEY `uk_source_table_id` (`source_table`, `source_id`),
  KEY `idx_sync_status` (`sync_status`),
  KEY `idx_sync_type` (`sync_type`),
  KEY `idx_sync_time` (`sync_time`),
  KEY `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据同步记录表';

-- 数据同步配置表（配置同步规则）
CREATE TABLE IF NOT EXISTS `data_sync_config` (
  `config_id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_name` varchar(100) NOT NULL COMMENT '配置名称',
  `source_table` varchar(100) NOT NULL COMMENT '源表名（业务库）',
  `target_table` varchar(100) NOT NULL COMMENT '目标表名（统计库）',
  `sync_type` varchar(20) NOT NULL DEFAULT 'INCREMENTAL' COMMENT '默认同步类型：INCREMENTAL=增量, FULL=全量',
  `sync_field` varchar(100) DEFAULT 'update_time' COMMENT '同步字段（用于增量同步的时间字段）',
  `sync_condition` text DEFAULT NULL COMMENT '同步条件（SQL WHERE条件）',
  `enabled` tinyint(1) DEFAULT 1 COMMENT '是否启用：0=禁用, 1=启用',
  `cron_expression` varchar(100) DEFAULT NULL COMMENT '定时任务表达式（Cron）',
  `batch_size` int DEFAULT 1000 COMMENT '批量同步大小',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`config_id`),
  UNIQUE KEY `uk_source_table` (`source_table`),
  KEY `idx_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据同步配置表';

-- 为业务表添加同步标记字段（示例：sys_user表）
-- 注意：需要为每个需要同步的业务表添加这些字段
ALTER TABLE `sys_user` 
ADD COLUMN `sync_status` varchar(20) DEFAULT 'PENDING' COMMENT '同步状态：PENDING=待同步, SYNCED=已同步, FAILED=同步失败' AFTER `update_time`,
ADD COLUMN `sync_time` datetime DEFAULT NULL COMMENT '最后同步时间' AFTER `sync_status`,
ADD COLUMN `sync_type` varchar(20) DEFAULT NULL COMMENT '同步类型：INCREMENTAL=增量, FULL=全量' AFTER `sync_time`,
ADD INDEX `idx_sync_status` (`sync_status`),
ADD INDEX `idx_sync_time` (`sync_time`);

-- 为其他业务表添加同步标记字段（示例）
-- ALTER TABLE `sys_class` 
-- ADD COLUMN `sync_status` varchar(20) DEFAULT 'PENDING' COMMENT '同步状态' AFTER `update_time`,
-- ADD COLUMN `sync_time` datetime DEFAULT NULL COMMENT '最后同步时间' AFTER `sync_status`,
-- ADD COLUMN `sync_type` varchar(20) DEFAULT NULL COMMENT '同步类型' AFTER `sync_time`,
-- ADD INDEX `idx_sync_status` (`sync_status`),
-- ADD INDEX `idx_sync_time` (`sync_time`);

-- 初始化同步配置数据
INSERT INTO `data_sync_config` (`config_name`, `source_table`, `target_table`, `sync_type`, `sync_field`, `enabled`, `cron_expression`, `batch_size`) VALUES
('用户数据同步', 'sys_user', 'stat_user', 'INCREMENTAL', 'update_time', 1, '0 0 2 * * ?', 1000),
('班级数据同步', 'sys_class', 'stat_class', 'INCREMENTAL', 'update_time', 1, '0 0 2 * * ?', 1000),
('学习计划同步', 'study_plan', 'stat_study_plan', 'INCREMENTAL', 'update_time', 1, '0 0 3 * * ?', 1000),
('消息数据同步', 'message', 'stat_message', 'INCREMENTAL', 'create_time', 1, '0 */30 * * * ?', 500);

