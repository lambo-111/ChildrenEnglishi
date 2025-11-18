CREATE DATABASE IF NOT EXISTS child_english;
USE child_english;

-- ============================================
-- 1. 基础表结构
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` varchar(30) NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) NOT NULL COMMENT '用户昵称',
  `user_type` varchar(2) DEFAULT '00' COMMENT '用户类型',
  `email` varchar(500) DEFAULT '' COMMENT '邮箱（加密存储）',
  `phonenumber` varchar(500) DEFAULT '' COMMENT '手机号（加密存储）',
  `password` varchar(100) DEFAULT '' COMMENT '密码',
  `status` char(1) DEFAULT '0' COMMENT '帐号状态',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
  `role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) NOT NULL COMMENT '角色权限字符串',
  `status` char(1) NOT NULL COMMENT '角色状态',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色信息表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`,`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户和角色关联表';

-- 菜单权限表
CREATE TABLE IF NOT EXISTS `sys_menu` (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `parent_id` bigint DEFAULT '0' COMMENT '父菜单ID',
  `order_num` int DEFAULT '0' COMMENT '显示顺序',
  `path` varchar(200) DEFAULT '' COMMENT '路由地址',
  `component` varchar(255) DEFAULT NULL COMMENT '组件路径',
  `menu_type` char(1) DEFAULT '' COMMENT '菜单类型',
  `visible` char(1) DEFAULT '0' COMMENT '菜单状态',
  `perms` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS `sys_role_menu` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`,`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色和菜单关联表';

-- 角色权限表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_code` varchar(100) NOT NULL COMMENT '权限代码',
  `permission_name` varchar(100) NOT NULL COMMENT '权限名称',
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限表';

-- 家长-幼儿关联表
CREATE TABLE IF NOT EXISTS `parent_child_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `parent_id` bigint NOT NULL COMMENT '家长用户ID',
  `child_id` bigint NOT NULL COMMENT '幼儿用户ID',
  `relation_type` varchar(20) DEFAULT 'parent' COMMENT '关系类型',
  `status` char(1) DEFAULT '0' COMMENT '状态',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长幼儿关系表';

-- ============================================
-- 2. 班级相关表结构
-- ============================================

-- 班级表
CREATE TABLE IF NOT EXISTS `sys_class` (
  `class_id` bigint NOT NULL AUTO_INCREMENT,
  `class_name` varchar(100) NOT NULL COMMENT '班级名称',
  `class_category` varchar(20) DEFAULT NULL COMMENT '班级类别（提高、进阶、基础、启蒙）',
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
  KEY `idx_grade_level` (`grade_level`),
  KEY `idx_class_category` (`class_category`)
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

-- ============================================
-- 3. 文件信息和通知表
-- ============================================

-- 文件信息表
CREATE TABLE IF NOT EXISTS `file_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `file_md5` varchar(32) DEFAULT NULL COMMENT '文件MD5值',
  `file_name` varchar(255) NOT NULL COMMENT '文件名（UUID格式）',
  `original_name` varchar(255) DEFAULT NULL COMMENT '原始文件名',
  `file_path` varchar(500) DEFAULT NULL COMMENT '文件存储路径',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小（字节）',
  `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型：courseware（课件）、picturebook（绘本）、other',
  `mime_type` varchar(100) DEFAULT NULL COMMENT 'MIME类型',
  `chunked` int DEFAULT 0 COMMENT '是否分片上传：0=非分片, 1=分片上传',
  `total_chunks` int DEFAULT NULL COMMENT '总分片数',
  `chunk_size` bigint DEFAULT NULL COMMENT '分片大小（字节）',
  `upload_time` datetime DEFAULT NULL COMMENT '上传时间',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  `status` int DEFAULT 0 COMMENT '上传状态：0=上传中, 1=上传完成, 2=合并完成, 3=上传失败',
  `upload_user` varchar(100) DEFAULT NULL COMMENT '上传用户',
  `description` varchar(500) DEFAULT NULL COMMENT '文件描述',
  `review_status` int DEFAULT 0 COMMENT '审核状态：0=待审核, 1=已通过, 2=已拒绝',
  `review_reason` varchar(500) DEFAULT NULL COMMENT '审核原因（拒绝时填写）',
  `reviewer` varchar(100) DEFAULT NULL COMMENT '审核人',
  `review_time` datetime DEFAULT NULL COMMENT '审核时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_file_name` (`file_name`),
  KEY `idx_file_md5` (`file_md5`),
  KEY `idx_review_status` (`review_status`),
  KEY `idx_file_type` (`file_type`),
  KEY `idx_upload_user` (`upload_user`),
  KEY `idx_upload_time` (`upload_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件信息表';

-- 通知表
CREATE TABLE IF NOT EXISTS `notification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` bigint NOT NULL COMMENT '接收用户ID',
  `title` varchar(200) NOT NULL COMMENT '通知标题',
  `content` text COMMENT '通知内容',
  `type` varchar(50) DEFAULT 'system' COMMENT '通知类型: review_approved, review_rejected, system, learning_reminder, progress_update',
  `read_status` int DEFAULT 0 COMMENT '阅读状态: 0=未读, 1=已读',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `related_id` varchar(200) DEFAULT NULL COMMENT '关联ID（如文件ID）',
  `related_type` varchar(50) DEFAULT NULL COMMENT '关联类型（如file）',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_read_status` (`read_status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知/消息表';

-- ============================================
-- 4. 初始化基础数据
-- ============================================

-- 清空现有数据（如果需要重置）
DELETE FROM sys_user_role;
DELETE FROM sys_user;
DELETE FROM sys_role;
DELETE FROM sys_role_permission;

-- 插入角色数据
INSERT INTO `sys_role` VALUES 
(1, '超级管理员', 'admin', '0', NOW()),
(2, '家长', 'parent', '0', NOW()),
(3, '幼儿', 'child', '0', NOW()),
(4, '教师', 'teacher', '0', NOW())
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name), role_key = VALUES(role_key);

-- 插入基础用户数据
INSERT INTO `sys_user` VALUES 
(1, 'admin', '管理员', '00', 'admin@childenglish.com', '13800138000', '123456', '0', NOW(), NOW()),
(2, 'parent_zhang', '张爸爸', '01', 'zhang@test.com', '13800138001', '123456', '0', NOW(), NOW()),
(3, 'child_xiaoming', '小明', '02', '', '', '123456', '0', NOW(), NOW()),
(4, 'teacher_li', '李老师', '03', 'li@test.com', '13800138002', '123456', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE nick_name = VALUES(nick_name), user_type = VALUES(user_type);

-- 分配用户角色
INSERT INTO `sys_user_role` VALUES 
(1, 1),  -- admin用户 -> admin角色
(2, 2),  -- parent_zhang用户 -> parent角色  
(3, 3),  -- child_xiaoming用户 -> child角色
(4, 4)   -- teacher_li用户 -> teacher角色
ON DUPLICATE KEY UPDATE user_id = VALUES(user_id);

-- 插入菜单数据
INSERT INTO `sys_menu` VALUES 
(1, '系统管理', 0, 1, 'system', NULL, 'M', '0', 'system:manage', NOW()),
(2, '用户管理', 1, 1, 'user', 'system/user/index', 'C', '0', 'system:user:list', NOW()),
(3, '角色管理', 1, 2, 'role', 'system/role/index', 'C', '0', 'system:role:list', NOW()),
(100, '学习中心', 0, 2, 'learning', NULL, 'M', '0', 'learning:manage', NOW()),
(101, '磨耳朵', 100, 1, 'listening', 'learning/listening/index', 'C', '0', 'learning:listening:view', NOW()),
(102, '绘本阅读', 100, 2, 'reading', 'learning/reading/index', 'C', '0', 'learning:reading:view', NOW()),
(200, '家长中心', 0, 3, 'parent', NULL, 'M', '0', 'parent:manage', NOW()),
(201, '孩子学习', 200, 1, 'childLearning', 'parent/childLearning/index', 'C', '0', 'parent:child:view', NOW()),
(300, '教学中心', 0, 4, 'teaching', NULL, 'M', '0', 'teaching:manage', NOW()),
(301, '班级管理', 300, 1, 'class', 'teaching/class/index', 'C', '0', 'teaching:class:view', NOW())
ON DUPLICATE KEY UPDATE menu_name = VALUES(menu_name), parent_id = VALUES(parent_id);

-- 插入角色菜单关联
INSERT INTO `sys_role_menu` VALUES 
(1, 1), (1, 2), (1, 3), (1, 100), (1, 101), (1, 102), (1, 200), (1, 201), (1, 300), (1, 301),
(2, 200), (2, 201),
(3, 100), (3, 101), (3, 102),
(4, 300), (4, 301)
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

-- 插入权限数据
INSERT INTO `sys_role_permission` (role_id, permission_code, permission_name, create_time) VALUES
-- 管理员权限（拥有所有权限）
(1, 'system:user:view', '查看用户', NOW()),
(1, 'system:user:edit', '编辑用户', NOW()),
(1, 'system:user:delete', '删除用户', NOW()),
(1, 'system:role:view', '查看角色', NOW()),
(1, 'system:role:edit', '编辑角色', NOW()),
(1, 'system:role:delete', '删除角色', NOW()),
(1, 'system:permission:view', '查看权限', NOW()),
(1, 'system:permission:edit', '编辑权限', NOW()),
(1, 'learning:listening:view', '听力学习', NOW()),
(1, 'learning:reading:view', '绘本阅读', NOW()),
(1, 'learning:game:view', '游戏学习', NOW()),
(1, 'parent:child:view', '查看孩子', NOW()),
(1, 'parent:progress:view', '查看进度', NOW()),
(1, 'parent:plan:edit', '编辑计划', NOW()),
(1, 'teaching:class:view', '查看班级', NOW()),
(1, 'teaching:content:edit', '编辑内容', NOW()),
(1, 'teaching:report:view', '查看报告', NOW()),
-- 家长默认权限
(2, 'parent:child:view', '查看孩子', NOW()),
(2, 'parent:progress:view', '查看进度', NOW()),
(2, 'parent:plan:edit', '编辑计划', NOW()),
-- 幼儿默认权限
(3, 'learning:listening:view', '听力学习', NOW()),
(3, 'learning:reading:view', '绘本阅读', NOW()),
(3, 'learning:game:view', '游戏学习', NOW()),
-- 教师默认权限
(4, 'teaching:class:view', '查看班级', NOW()),
(4, 'teaching:content:edit', '编辑内容', NOW()),
(4, 'teaching:report:view', '查看报告', NOW())
ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name);

-- ============================================
-- 5. 班级数据初始化
-- ============================================

-- 插入默认班级数据
INSERT INTO `sys_class` (class_name, class_category, grade_level, age_range, max_students, class_description) VALUES
('幼儿英语启蒙班A班', '启蒙', 'preschool', '3-4岁', 20, '适合3-4岁幼儿的英语启蒙课程'),
('幼儿英语启蒙班B班', '启蒙', 'preschool', '3-4岁', 20, '适合3-4岁幼儿的英语启蒙课程'),
('少儿英语基础班A班', '基础', 'primary', '5-6岁', 25, '适合5-6岁少儿的英语基础课程'),
('少儿英语基础班B班', '基础', 'primary', '5-6岁', 25, '适合5-6岁少儿的英语基础课程'),
('少儿英语进阶班A班', '进阶', 'intermediate', '7-8岁', 25, '适合7-8岁少儿的英语进阶课程'),
('少儿英语进阶班B班', '进阶', 'intermediate', '7-8岁', 25, '适合7-8岁少儿的英语进阶课程'),
('少儿英语提高班A班', '提高', 'advanced', '9-10岁', 30, '适合9-10岁少儿的英语提高课程'),
('少儿英语提高班B班', '提高', 'advanced', '9-10岁', 30, '适合9-10岁少儿的英语提高课程')
ON DUPLICATE KEY UPDATE class_category = VALUES(class_category), grade_level = VALUES(grade_level);

-- 更新教师信息，分配班主任
UPDATE `sys_class` SET teacher_id = 4 WHERE class_id IN (1, 3, 5, 7);

-- ============================================
-- 6. 学生数据初始化
-- ============================================

-- 插入更多学生用户数据（user_type='02'表示学生）
INSERT INTO `sys_user` (user_name, nick_name, user_type, password, status, create_time, update_time) VALUES
-- 幼儿英语启蒙班A班学生 (3-4岁)
('child_002', '小红', '02', '123456', '0', NOW(), NOW()),
('child_003', '小刚', '02', '123456', '0', NOW(), NOW()),
('child_004', '小美', '02', '123456', '0', NOW(), NOW()),
('child_005', '小可', '02', '123456', '0', NOW(), NOW()),
-- 幼儿英语启蒙班B班学生 (3-4岁)
('child_006', '小丽', '02', '123456', '0', NOW(), NOW()),
('child_007', '小华', '02', '123456', '0', NOW(), NOW()),
('child_008', '小芳', '02', '123456', '0', NOW(), NOW()),
('child_009', '小军', '02', '123456', '0', NOW(), NOW()),
('child_010', '小燕', '02', '123456', '0', NOW(), NOW()),
-- 少儿英语基础班A班学生 (5-6岁)
('child_011', '小宇', '02', '123456', '0', NOW(), NOW()),
('child_012', '小雯', '02', '123456', '0', NOW(), NOW()),
('child_013', '小杰', '02', '123456', '0', NOW(), NOW()),
('child_014', '小悦', '02', '123456', '0', NOW(), NOW()),
('child_015', '小峰', '02', '123456', '0', NOW(), NOW()),
('child_016', '小琳', '02', '123456', '0', NOW(), NOW()),
('child_017', '小涛', '02', '123456', '0', NOW(), NOW()),
-- 少儿英语基础班B班学生 (5-6岁)
('child_018', '小慧', '02', '123456', '0', NOW(), NOW()),
('child_019', '小斌', '02', '123456', '0', NOW(), NOW()),
('child_020', '小雅', '02', '123456', '0', NOW(), NOW()),
('child_021', '小超', '02', '123456', '0', NOW(), NOW()),
('child_022', '小欣', '02', '123456', '0', NOW(), NOW()),
('child_023', '小鹏', '02', '123456', '0', NOW(), NOW()),
-- 少儿英语进阶班A班学生 (7-8岁)
('child_024', '小瑶', '02', '123456', '0', NOW(), NOW()),
('child_025', '小浩', '02', '123456', '0', NOW(), NOW()),
('child_026', '小茜', '02', '123456', '0', NOW(), NOW()),
('child_027', '小博', '02', '123456', '0', NOW(), NOW()),
('child_028', '小晴', '02', '123456', '0', NOW(), NOW()),
('child_029', '小轩', '02', '123456', '0', NOW(), NOW()),
('child_030', '小萌', '02', '123456', '0', NOW(), NOW()),
-- 少儿英语进阶班B班学生 (7-8岁)
('child_031', '小睿', '02', '123456', '0', NOW(), NOW()),
('child_032', '小萱', '02', '123456', '0', NOW(), NOW()),
('child_033', '小凯', '02', '123456', '0', NOW(), NOW()),
('child_034', '小怡', '02', '123456', '0', NOW(), NOW()),
('child_035', '小航', '02', '123456', '0', NOW(), NOW()),
('child_036', '小彤', '02', '123456', '0', NOW(), NOW()),
-- 少儿英语提高班A班学生 (9-10岁)
('child_037', '小晨', '02', '123456', '0', NOW(), NOW()),
('child_038', '小涵', '02', '123456', '0', NOW(), NOW()),
('child_039', '小阳', '02', '123456', '0', NOW(), NOW()),
('child_040', '小蕊', '02', '123456', '0', NOW(), NOW()),
('child_041', '小星', '02', '123456', '0', NOW(), NOW()),
('child_042', '小诺', '02', '123456', '0', NOW(), NOW()),
('child_043', '小宸', '02', '123456', '0', NOW(), NOW()),
('child_044', '小语', '02', '123456', '0', NOW(), NOW()),
-- 少儿英语提高班B班学生 (9-10岁)
('child_045', '小泽', '02', '123456', '0', NOW(), NOW()),
('child_046', '小月', '02', '123456', '0', NOW(), NOW()),
('child_047', '小煜', '02', '123456', '0', NOW(), NOW()),
('child_048', '小诗', '02', '123456', '0', NOW(), NOW()),
('child_049', '小辰', '02', '123456', '0', NOW(), NOW()),
('child_050', '小安', '02', '123456', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE nick_name = VALUES(nick_name);

-- 为学生分配角色（child角色ID为3）
INSERT INTO `sys_user_role` (user_id, role_id)
SELECT u.user_id, 3 FROM sys_user u WHERE u.user_type = '02' AND u.user_id > 3
ON DUPLICATE KEY UPDATE sys_user_role.user_id = sys_user_role.user_id;

-- 为学生分配班级
-- 幼儿英语启蒙班A班 (class_id=1)
INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT user_id, 1, NOW(), '0', NOW() FROM sys_user 
WHERE user_name IN ('child_xiaoming', 'child_002', 'child_003', 'child_004', 'child_005')
ON DUPLICATE KEY UPDATE status = '0';

-- 幼儿英语启蒙班B班 (class_id=2)
INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT user_id, 2, NOW(), '0', NOW() FROM sys_user 
WHERE user_name IN ('child_006', 'child_007', 'child_008', 'child_009', 'child_010')
ON DUPLICATE KEY UPDATE status = '0';

-- 少儿英语基础班A班 (class_id=3)
INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT user_id, 3, NOW(), '0', NOW() FROM sys_user 
WHERE user_name IN ('child_011', 'child_012', 'child_013', 'child_014', 'child_015', 'child_016', 'child_017')
ON DUPLICATE KEY UPDATE status = '0';

-- 少儿英语基础班B班 (class_id=4)
INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT user_id, 4, NOW(), '0', NOW() FROM sys_user 
WHERE user_name IN ('child_018', 'child_019', 'child_020', 'child_021', 'child_022', 'child_023')
ON DUPLICATE KEY UPDATE status = '0';

-- 少儿英语进阶班A班 (class_id=5)
INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT user_id, 5, NOW(), '0', NOW() FROM sys_user 
WHERE user_name IN ('child_024', 'child_025', 'child_026', 'child_027', 'child_028', 'child_029', 'child_030')
ON DUPLICATE KEY UPDATE status = '0';

-- 少儿英语进阶班B班 (class_id=6)
INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT user_id, 6, NOW(), '0', NOW() FROM sys_user 
WHERE user_name IN ('child_031', 'child_032', 'child_033', 'child_034', 'child_035', 'child_036')
ON DUPLICATE KEY UPDATE status = '0';

-- 少儿英语提高班A班 (class_id=7)
INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT user_id, 7, NOW(), '0', NOW() FROM sys_user 
WHERE user_name IN ('child_037', 'child_038', 'child_039', 'child_040', 'child_041', 'child_042', 'child_043', 'child_044')
ON DUPLICATE KEY UPDATE status = '0';

-- 少儿英语提高班B班 (class_id=8)
INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT user_id, 8, NOW(), '0', NOW() FROM sys_user 
WHERE user_name IN ('child_045', 'child_046', 'child_047', 'child_048', 'child_049', 'child_050')
ON DUPLICATE KEY UPDATE status = '0';

-- 更新班级当前学生数
UPDATE sys_class c
SET c.current_students = (
    SELECT COUNT(*) 
    FROM sys_student_class sc 
    WHERE sc.class_id = c.class_id AND sc.status = '0'
);

-- ============================================
-- 7. 家长-幼儿关联数据初始化
-- ============================================

-- 家长-幼儿关联数据（parent_zhang 关联 child_xiaoming）
INSERT INTO `parent_child_relation` (parent_id, child_id, relation_type, status, create_time, update_time) VALUES 
(2, 3, 'parent', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE status = '0', relation_type = 'parent';

-- 为每个学生创建对应的家长用户（如果不存在）
-- 家长用户名格式：parent_{学生用户名}，例如 parent_child_002
INSERT INTO `sys_user` (user_name, nick_name, user_type, password, status, create_time, update_time)
SELECT 
    CONCAT('parent_', u.user_name) as user_name,
    CONCAT(u.nick_name, '家长') as nick_name,
    '01' as user_type,
    '123456' as password,
    '0' as status,
    NOW() as create_time,
    NOW() as update_time
FROM `sys_user` u
WHERE u.user_type = '02' 
  AND u.user_id > 3
  AND NOT EXISTS (
    SELECT 1 FROM `sys_user` p 
    WHERE p.user_name = CONCAT('parent_', u.user_name)
  );

-- 为家长用户分配角色（parent角色ID为2）
INSERT INTO `sys_user_role` (user_id, role_id)
SELECT u.user_id, 2 FROM sys_user u 
WHERE u.user_type = '01' 
  AND u.user_name LIKE 'parent_%'
  AND NOT EXISTS (
    SELECT 1 FROM sys_user_role ur 
    WHERE ur.user_id = u.user_id AND ur.role_id = 2
  );

-- 建立学生和家长的关联关系
INSERT INTO `parent_child_relation` (parent_id, child_id, relation_type, status, create_time, update_time)
SELECT 
    p.user_id as parent_id,
    c.user_id as child_id,
    'parent' as relation_type,
    '0' as status,
    NOW() as create_time,
    NOW() as update_time
FROM `sys_user` c
INNER JOIN `sys_user` p ON p.user_name = CONCAT('parent_', c.user_name)
WHERE c.user_type = '02'
  AND c.user_id > 3
  AND NOT EXISTS (
    SELECT 1 FROM `parent_child_relation` pcr 
    WHERE pcr.parent_id = p.user_id AND pcr.child_id = c.user_id
  );

-- 更新已有关联的 status 和 relation_type（如果为 null）
UPDATE `parent_child_relation` 
SET `status` = COALESCE(`status`, '0'), 
    `relation_type` = COALESCE(`relation_type`, 'parent'),
    `update_time` = NOW()
WHERE (`status` IS NULL OR `relation_type` IS NULL);
