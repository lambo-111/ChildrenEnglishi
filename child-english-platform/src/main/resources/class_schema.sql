-- 班级表
CREATE TABLE IF NOT EXISTS `sys_class` (
  `class_id` bigint NOT NULL AUTO_INCREMENT,
  `class_name` varchar(100) NOT NULL COMMENT '班级名称',
  `grade_level` varchar(50) NOT NULL COMMENT '年级级别',
  `age_range` varchar(50) NOT NULL COMMENT '适合年龄范围',
  `max_students` int DEFAULT 30 COMMENT '最大学生数',
  `current_students` int DEFAULT 0 COMMENT '当前学生数',
  `teacher_id` bigint DEFAULT NULL COMMENT '班主任ID',
  `class_description` text COMMENT '班级描述',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`class_id`),
  KEY `idx_teacher_id` (`teacher_id`),
  KEY `idx_grade_level` (`grade_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- 学生班级关联表
CREATE TABLE IF NOT EXISTS `sys_student_class` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `class_id` bigint NOT NULL COMMENT '班级ID',
  `join_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  `status` char(1) DEFAULT '0' COMMENT '状态（0在读 1毕业 2转出）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_class` (`student_id`, `class_id`),
  KEY `idx_class_id` (`class_id`),
  KEY `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生班级关联表';

-- 更新现有的亲子关系表结构
ALTER TABLE `parent_child_relation` 
ADD COLUMN IF NOT EXISTS `relation_type` varchar(20) DEFAULT 'parent' COMMENT '关系类型',
ADD COLUMN IF NOT EXISTS `status` char(1) DEFAULT '0' COMMENT '状态',
ADD COLUMN IF NOT EXISTS `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- 插入默认班级数据
INSERT INTO `sys_class` (class_name, grade_level, age_range, max_students, class_description) VALUES
('幼儿英语启蒙班A班', 'preschool', '3-4岁', 20, '适合3-4岁幼儿的英语启蒙课程'),
('幼儿英语启蒙班B班', 'preschool', '3-4岁', 20, '适合3-4岁幼儿的英语启蒙课程'),
('少儿英语基础班A班', 'primary', '5-6岁', 25, '适合5-6岁少儿的英语基础课程'),
('少儿英语基础班B班', 'primary', '5-6岁', 25, '适合5-6岁少儿的英语基础课程'),
('少儿英语进阶班A班', 'intermediate', '7-8岁', 25, '适合7-8岁少儿的英语进阶课程'),
('少儿英语进阶班B班', 'intermediate', '7-8岁', 25, '适合7-8岁少儿的英语进阶课程'),
('少儿英语提高班A班', 'advanced', '9-10岁', 30, '适合9-10岁少儿的英语提高课程'),
('少儿英语提高班B班', 'advanced', '9-10岁', 30, '适合9-10岁少儿的英语提高课程');

-- 为现有测试用户分配班级
INSERT INTO `sys_student_class` (student_id, class_id) VALUES
(3, 1); -- 小明分配到幼儿英语启蒙班A班

-- 更新教师信息，分配班主任
UPDATE `sys_class` SET teacher_id = 4 WHERE class_id IN (1, 3, 5, 7);

