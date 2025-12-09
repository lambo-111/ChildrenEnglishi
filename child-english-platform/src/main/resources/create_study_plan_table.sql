-- 学习计划表
CREATE TABLE IF NOT EXISTS `study_plan` (
  `plan_id` bigint NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `parent_id` bigint NOT NULL COMMENT '家长用户ID',
  `child_id` bigint NOT NULL COMMENT '学生用户ID',
  `plan_name` varchar(200) NOT NULL COMMENT '计划名称',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `goals` text COMMENT '学习目标',
  `status` char(1) DEFAULT '0' COMMENT '状态：0=进行中, 1=已完成, 2=已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`plan_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_child_id` (`child_id`),
  KEY `idx_status` (`status`),
  KEY `idx_dates` (`start_date`, `end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习计划表';

