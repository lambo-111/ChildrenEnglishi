-- ============================================
-- 少儿英语辅助学习平台数据库初始化脚本
-- Database: child_english
-- ============================================

CREATE DATABASE IF NOT EXISTS child_english;
USE child_english;

SET NAMES utf8mb4;
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;

-- ============================================
-- 第一部分：基础表结构
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` varchar(30) NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) NOT NULL COMMENT '用户昵称',
  `user_type` varchar(2) DEFAULT '00' COMMENT '用户类型：00=管理员, 01=家长, 02=学生, 03=教师',
  `email` varchar(500) DEFAULT '' COMMENT '邮箱（加密存储）',
  `phonenumber` varchar(500) DEFAULT '' COMMENT '手机号（加密存储）',
  `online_time` varchar(50) DEFAULT '19:00-22:00' COMMENT '在线时间（格式：HH:mm-HH:mm）',
  `password` varchar(100) DEFAULT '' COMMENT '密码',
  `status` char(1) DEFAULT '0' COMMENT '帐号状态：0=正常, 1=停用',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_user_name` (`user_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
  `role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) NOT NULL COMMENT '角色权限字符串',
  `status` char(1) NOT NULL COMMENT '角色状态：0=正常, 1=停用',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色信息表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户和角色关联表';

-- 菜单权限表
CREATE TABLE IF NOT EXISTS `sys_menu` (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `parent_id` bigint DEFAULT '0' COMMENT '父菜单ID',
  `order_num` int DEFAULT '0' COMMENT '显示顺序',
  `path` varchar(200) DEFAULT '' COMMENT '路由地址',
  `component` varchar(255) DEFAULT NULL COMMENT '组件路径',
  `menu_type` char(1) DEFAULT '' COMMENT '菜单类型：M=目录, C=菜单, F=按钮',
  `visible` char(1) DEFAULT '0' COMMENT '菜单状态：0=显示, 1=隐藏',
  `perms` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS `sys_role_menu` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`,`menu_id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色和菜单关联表';

-- 角色权限表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_code` varchar(100) NOT NULL COMMENT '权限代码',
  `permission_name` varchar(100) NOT NULL COMMENT '权限名称',
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_code`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限表';

-- 家长-幼儿关联表
CREATE TABLE IF NOT EXISTS `parent_child_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `parent_id` bigint NOT NULL COMMENT '家长用户ID',
  `child_id` bigint NOT NULL COMMENT '幼儿用户ID',
  `relation_type` varchar(20) DEFAULT 'parent' COMMENT '关系类型',
  `status` char(1) DEFAULT '0' COMMENT '状态：0=正常, 1=停用',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_child_id` (`child_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长幼儿关系表';

-- ============================================
-- 第二部分：班级相关表结构
-- ============================================

-- 班级表
CREATE TABLE IF NOT EXISTS `sys_class` (
  `class_id` bigint NOT NULL AUTO_INCREMENT,
  `class_name` varchar(100) NOT NULL COMMENT '班级名称',
  `class_category` varchar(20) DEFAULT NULL COMMENT '班级类别：启蒙、基础、进阶、提高',
  `grade_level` varchar(50) NOT NULL COMMENT '年级级别',
  `age_range` varchar(50) NOT NULL COMMENT '适合年龄范围',
  `max_students` int DEFAULT 30 COMMENT '最大学生数',
  `current_students` int DEFAULT 0 COMMENT '当前学生数',
  `teacher_id` bigint DEFAULT NULL COMMENT '班主任ID',
  `class_description` text COMMENT '班级描述',
  `status` char(1) DEFAULT '0' COMMENT '状态：0=正常, 1=停用',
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
  `status` char(1) DEFAULT '0' COMMENT '状态：0=在读, 1=毕业, 2=转出',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_class` (`student_id`, `class_id`),
  KEY `idx_class_id` (`class_id`),
  KEY `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生班级关联表';

-- ============================================
-- 第三部分：文件信息和通知表
-- ============================================

-- 文件信息表
CREATE TABLE IF NOT EXISTS `file_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `file_md5` varchar(32) DEFAULT NULL COMMENT '文件MD5值',
  `file_name` varchar(255) NOT NULL COMMENT '文件名（UUID格式）',
  `original_name` varchar(255) DEFAULT NULL COMMENT '原始文件名',
  `file_path` varchar(500) DEFAULT NULL COMMENT '文件存储路径',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小（字节）',
  `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型：courseware（课件）、picturebook（绘本）、audio（音频）',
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
  `type` varchar(50) DEFAULT 'system' COMMENT '通知类型：review_approved, review_rejected, system, learning_reminder, progress_update',
  `read_status` int DEFAULT 0 COMMENT '阅读状态：0=未读, 1=已读',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `related_id` varchar(200) DEFAULT NULL COMMENT '关联ID（如文件ID）',
  `related_type` varchar(50) DEFAULT NULL COMMENT '关联类型（如file）',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_read_status` (`read_status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知/消息表';

-- 消息表（家长和老师之间的聊天消息）
CREATE TABLE IF NOT EXISTS `message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `sender_id` bigint NOT NULL COMMENT '发送者用户ID',
  `receiver_id` bigint NOT NULL COMMENT '接收者用户ID',
  `content` text NOT NULL COMMENT '消息内容',
  `message_type` varchar(20) DEFAULT 'text' COMMENT '消息类型：text=文本, image=图片, file=文件',
  `attachments` text DEFAULT NULL COMMENT '附件信息（JSON格式）',
  `read_status` int DEFAULT 0 COMMENT '阅读状态：0=未读, 1=已读',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  PRIMARY KEY (`id`),
  KEY `idx_sender_id` (`sender_id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_read_status` (`read_status`),
  KEY `idx_sender_receiver` (`sender_id`, `receiver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- 留言表（帮助中心留言/管理员回复）
CREATE TABLE IF NOT EXISTS `feedback_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  `user_id` bigint NOT NULL COMMENT '提交用户ID（家长）',
  `title` varchar(200) DEFAULT NULL COMMENT '留言标题（可选）',
  `content` text NOT NULL COMMENT '留言内容',
  `status` int DEFAULT 0 COMMENT '状态：0=待处理, 1=已回复',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `reply_content` text DEFAULT NULL COMMENT '管理员回复内容',
  `replier` varchar(100) DEFAULT NULL COMMENT '回复人',
  `reply_time` datetime DEFAULT NULL COMMENT '回复时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帮助中心留言表';

-- 轮播图表
CREATE TABLE IF NOT EXISTS `carousel_slide` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `title` varchar(200) DEFAULT NULL COMMENT '标题',
  `subtitle` varchar(500) DEFAULT NULL COMMENT '副标题/描述',
  `image_url` varchar(500) NOT NULL COMMENT '图片URL（文件路径）',
  `image_file_name` varchar(255) DEFAULT NULL COMMENT '图片文件名',
  `display_order` int DEFAULT 0 COMMENT '显示顺序（数字越小越靠前）',
  `status` int DEFAULT 1 COMMENT '状态：0=禁用, 1=启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_display_order` (`display_order`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 音频库表
CREATE TABLE IF NOT EXISTS `audio_library` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '音频ID',
  `title` varchar(200) DEFAULT NULL COMMENT '音频标题',
  `description` varchar(500) DEFAULT NULL COMMENT '音频描述',
  `audio_url` varchar(500) NOT NULL COMMENT '音频URL（文件路径）',
  `audio_file_name` varchar(255) DEFAULT NULL COMMENT '音频文件名',
  `audio_type` varchar(50) DEFAULT NULL COMMENT '音频类型：children_song（儿歌）、story（故事）、nursery_rhyme（歌谣）',
  `difficulty` varchar(20) DEFAULT 'simple' COMMENT '难度：simple（简单）、medium（中等）、hard（困难）',
  `duration` int DEFAULT NULL COMMENT '音频时长（秒）',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小（字节）',
  `upload_user` varchar(100) DEFAULT NULL COMMENT '上传用户',
  `review_status` int DEFAULT 0 COMMENT '审核状态：0=待审核, 1=已通过, 2=已拒绝',
  `review_reason` varchar(500) DEFAULT NULL COMMENT '审核原因（拒绝时填写）',
  `reviewer` varchar(100) DEFAULT NULL COMMENT '审核人',
  `review_time` datetime DEFAULT NULL COMMENT '审核时间',
  `display_order` int DEFAULT 0 COMMENT '显示顺序（数字越小越靠前）',
  `status` int DEFAULT 1 COMMENT '状态：0=禁用, 1=启用',
  `lyrics` text COMMENT '歌词内容（JSON格式，包含时间轴）',
  `lyrics_status` int DEFAULT 0 COMMENT '歌词状态：0=未识别, 1=识别中, 2=已识别, 3=识别失败',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_review_status` (`review_status`),
  KEY `idx_audio_type` (`audio_type`),
  KEY `idx_difficulty` (`difficulty`),
  KEY `idx_display_order` (`display_order`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='音频库表';

-- 绘本库表
CREATE TABLE IF NOT EXISTS `picture_book` (
  `book_id` bigint NOT NULL AUTO_INCREMENT COMMENT '绘本ID',
  `title` varchar(200) NOT NULL COMMENT '绘本标题',
  `author` varchar(100) DEFAULT NULL COMMENT '作者',
  `cover_url` varchar(500) DEFAULT NULL COMMENT '封面图片URL',
  `difficulty` varchar(20) NOT NULL COMMENT '难度等级：easy（简单）、medium（中等）、hard（困难）',
  `age_min` int DEFAULT 3 COMMENT '适合最小年龄',
  `age_max` int DEFAULT 10 COMMENT '适合最大年龄',
  `grade_level` varchar(50) DEFAULT NULL COMMENT '适合年级：preschool（学前）、primary（小学低年级）、intermediate（小学中年级）、advanced（小学高年级）',
  `class_category` varchar(20) DEFAULT NULL COMMENT '适合班级类别：启蒙、基础、进阶、提高',
  `description` text COMMENT '绘本描述',
  `total_pages` int DEFAULT 0 COMMENT '总页数',
  `content` text COMMENT '绘本内容（JSON格式存储页面信息）',
  `status` char(1) DEFAULT '0' COMMENT '状态：0=正常, 1=停用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`book_id`),
  KEY `idx_difficulty` (`difficulty`),
  KEY `idx_age_range` (`age_min`, `age_max`),
  KEY `idx_grade_level` (`grade_level`),
  KEY `idx_class_category` (`class_category`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='绘本库表';

-- 学生阅读进度表
CREATE TABLE IF NOT EXISTS `student_reading_progress` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `book_id` bigint NOT NULL COMMENT '绘本ID',
  `progress` int DEFAULT 0 COMMENT '阅读进度（0-100）',
  `current_page` int DEFAULT 0 COMMENT '当前阅读页数',
  `read_count` int DEFAULT 0 COMMENT '阅读次数',
  `last_read_time` datetime DEFAULT NULL COMMENT '最后阅读时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_book` (`student_id`, `book_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_last_read_time` (`last_read_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生阅读进度表';

-- 学生学习记录表（用于存储每日学习时长等数据）
CREATE TABLE IF NOT EXISTS `student_learning_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `study_date` date NOT NULL COMMENT '学习日期',
  `module_type` varchar(50) DEFAULT NULL COMMENT '模块类型：listening=听力, reading=阅读, game=游戏',
  `study_time_minutes` int DEFAULT 0 COMMENT '学习时长（分钟）',
  `completed_count` int DEFAULT 0 COMMENT '完成内容数',
  `progress_percent` tinyint DEFAULT 0 COMMENT '当日该模块完成进度0-100',
  `progress_detail` json DEFAULT NULL COMMENT '进度明细(JSON，如每个任务的完成度)',
  `stars_earned` int DEFAULT 0 COMMENT '获得星星数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_date_module` (`student_id`, `study_date`, `module_type`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_study_date` (`study_date`),
  KEY `idx_module_type` (`module_type`),
  KEY `idx_student_date` (`student_id`, `study_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生学习记录表';

-- 学习计划表
CREATE TABLE IF NOT EXISTS `study_plan` (
  `plan_id` bigint NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `parent_id` bigint NOT NULL COMMENT '家长用户ID',
  `child_id` bigint NOT NULL COMMENT '学生用户ID',
  `plan_name` varchar(200) NOT NULL COMMENT '计划名称',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `module` varchar(50) DEFAULT 'other' COMMENT '所属模块',
  `duration` int DEFAULT 15 COMMENT '预计时长（分钟）',
  `goals` text COMMENT '学习目标',
  `status` char(1) DEFAULT '0' COMMENT '状态：0=进行中, 1=已完成, 2=已取消',
  `completion_image` varchar(500) DEFAULT NULL COMMENT '完成证明图片URL',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`plan_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_child_id` (`child_id`),
  KEY `idx_status` (`status`),
  KEY `idx_dates` (`start_date`, `end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习计划表';

-- ============================================
-- 第四部分：初始化基础数据
-- ============================================

-- 清空现有数据（如果需要重置数据库）
DELETE FROM sys_user_role;
DELETE FROM sys_role_menu;
DELETE FROM sys_role_permission;
DELETE FROM parent_child_relation;
DELETE FROM sys_student_class;
DELETE FROM sys_class;
DELETE FROM study_plan;
DELETE FROM student_reading_progress;
DELETE FROM sys_user;
DELETE FROM sys_role;
DELETE FROM sys_menu;
DELETE FROM file_info;
DELETE FROM notification;

-- 插入角色数据
INSERT INTO `sys_role` (role_id, role_name, role_key, status, create_time) VALUES 
(1, '超级管理员', 'admin', '0', NOW()),
(2, '家长', 'parent', '0', NOW()),
(3, '幼儿', 'child', '0', NOW()),
(4, '教师', 'teacher', '0', NOW())
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name), role_key = VALUES(role_key);

-- 插入菜单数据
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, menu_type, visible, perms, create_time) VALUES 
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
INSERT INTO `sys_role_menu` (role_id, menu_id) VALUES 
-- 管理员拥有所有菜单
(1, 1), (1, 2), (1, 3), (1, 100), (1, 101), (1, 102), (1, 200), (1, 201), (1, 300), (1, 301),
-- 家长菜单
(2, 200), (2, 201),
-- 幼儿菜单
(3, 100), (3, 101), (3, 102),
-- 教师菜单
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
-- 第五部分：用户数据初始化
-- ============================================

-- 注意：邮箱和手机号字段应该加密存储
-- 当前插入的是明文值，应用启动后会自动处理（兼容未加密数据）
-- 建议运行数据迁移工具（DataMigrationTool）生成加密后的UPDATE语句
-- 详见 docs/数据迁移说明.md

-- 插入管理员用户（user_type='00'）
INSERT INTO `sys_user` (user_id, user_name, nick_name, user_type, email, phonenumber, password, status, create_time, update_time) VALUES 
(1, 'admin', '管理员', '00', 'admin@childenglish.com', '13800138000', '123456', '0', NOW(), NOW()),
(2, 'admin_wang', '王管理员', '00', 'admin_wang@childenglish.com', '13800138010', '123456', '0', NOW(), NOW()),
(3, 'admin_zhang', '张管理员', '00', 'admin_zhang@childenglish.com', '13800138011', '123456', '0', NOW(), NOW()),
(4, 'admin_xie', '管理员谢', '00', '3014276808@qq.com', '17781530389', '123456', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE nick_name = VALUES(nick_name), user_type = VALUES(user_type);

-- 插入教师用户（user_type='03'）
INSERT INTO `sys_user` (user_id, user_name, nick_name, user_type, email, phonenumber, password, status, create_time, update_time) VALUES 
(5, 'teacher_li', '李老师', '03', 'teacher_li@childenglish.com', '13800138002', '123456', '0', NOW(), NOW()),
(6, 'teacher_wang', '王老师', '03', 'teacher_wang@childenglish.com', '13800138020', '123456', '0', NOW(), NOW()),
(7, 'teacher_zhang', '张老师', '03', 'teacher_zhang@childenglish.com', '13800138021', '123456', '0', NOW(), NOW()),
(8, 'teacher_chen', '陈老师', '03', 'teacher_chen@childenglish.com', '13800138022', '123456', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE nick_name = VALUES(nick_name), user_type = VALUES(user_type);

-- 插入基础测试用户
INSERT INTO `sys_user` (user_id, user_name, nick_name, user_type, email, phonenumber, password, status, create_time, update_time) VALUES 
(9, 'parent_zhang', '张爸爸', '01', 'zhang@test.com', '13800138001', '123456', '0', NOW(), NOW()),
(10, 'child_xiaoming', '小明', '02', '', '', '123456', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE nick_name = VALUES(nick_name), user_type = VALUES(user_type);

-- 插入学生用户数据（user_type='02'）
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

-- 分配用户角色
-- 管理员角色（role_id=1）
INSERT INTO `sys_user_role` (user_id, role_id)
SELECT u.user_id, 1 FROM sys_user u 
WHERE u.user_type = '00'
  AND NOT EXISTS (
    SELECT 1 FROM sys_user_role ur 
    WHERE ur.user_id = u.user_id AND ur.role_id = 1
  );

-- 教师角色（role_id=4）
INSERT INTO `sys_user_role` (user_id, role_id)
SELECT u.user_id, 4 FROM sys_user u 
WHERE u.user_type = '03'
  AND NOT EXISTS (
    SELECT 1 FROM sys_user_role ur 
    WHERE ur.user_id = u.user_id AND ur.role_id = 4
  );

-- 家长角色（role_id=2）
INSERT INTO `sys_user_role` (user_id, role_id)
SELECT u.user_id, 2 FROM sys_user u 
WHERE u.user_type = '01'
  AND NOT EXISTS (
    SELECT 1 FROM sys_user_role ur 
    WHERE ur.user_id = u.user_id AND ur.role_id = 2
  );

-- 学生角色（role_id=3）
INSERT INTO `sys_user_role` (user_id, role_id)
SELECT u.user_id, 3 FROM sys_user u 
WHERE u.user_type = '02'
  AND NOT EXISTS (
    SELECT 1 FROM sys_user_role ur 
    WHERE ur.user_id = u.user_id AND ur.role_id = 3
  );

-- ============================================
-- 第六部分：班级数据初始化
-- ============================================

-- 插入班级数据
INSERT INTO `sys_class` (class_id, class_name, class_category, grade_level, age_range, max_students, class_description, status, create_time) VALUES
(1, '幼儿英语启蒙班A班', '启蒙', 'preschool', '3-4岁', 20, '适合3-4岁幼儿的英语启蒙课程', '0', NOW()),
(2, '幼儿英语启蒙班B班', '启蒙', 'preschool', '3-4岁', 20, '适合3-4岁幼儿的英语启蒙课程', '0', NOW()),
(3, '少儿英语基础班A班', '基础', 'primary', '5-6岁', 25, '适合5-6岁少儿的英语基础课程', '0', NOW()),
(4, '少儿英语基础班B班', '基础', 'primary', '5-6岁', 25, '适合5-6岁少儿的英语基础课程', '0', NOW()),
(5, '少儿英语进阶班A班', '进阶', 'intermediate', '7-8岁', 25, '适合7-8岁少儿的英语进阶课程', '0', NOW()),
(6, '少儿英语进阶班B班', '进阶', 'intermediate', '7-8岁', 25, '适合7-8岁少儿的英语进阶课程', '0', NOW()),
(7, '少儿英语提高班A班', '提高', 'advanced', '9-10岁', 30, '适合9-10岁少儿的英语提高课程', '0', NOW()),
(8, '少儿英语提高班B班', '提高', 'advanced', '9-10岁', 30, '适合9-10岁少儿的英语提高课程', '0', NOW())
ON DUPLICATE KEY UPDATE class_category = VALUES(class_category), grade_level = VALUES(grade_level);

-- 分配班级给教师（每2个班级分配一个老师）
-- teacher_li: 班级1,2（2个班级）
-- teacher_wang: 班级3,4（2个班级）
-- teacher_zhang: 班级5,6（2个班级）
-- teacher_chen: 班级7,8（2个班级）
UPDATE `sys_class` c
INNER JOIN sys_user u ON u.user_name = 'teacher_li'
SET c.teacher_id = u.user_id
WHERE c.class_id IN (1, 2);

UPDATE `sys_class` c
INNER JOIN sys_user u ON u.user_name = 'teacher_wang'
SET c.teacher_id = u.user_id
WHERE c.class_id IN (3, 4);

UPDATE `sys_class` c
INNER JOIN sys_user u ON u.user_name = 'teacher_zhang'
SET c.teacher_id = u.user_id
WHERE c.class_id IN (5, 6);

UPDATE `sys_class` c
INNER JOIN sys_user u ON u.user_name = 'teacher_chen'
SET c.teacher_id = u.user_id
WHERE c.class_id IN (7, 8);

-- ============================================
-- 第七部分：学生班级关联数据初始化
-- ============================================

-- 为学生分配班级
INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT u.user_id, 1, NOW(), '0', NOW() FROM sys_user u 
WHERE u.user_name IN ('child_xiaoming', 'child_002', 'child_003', 'child_004', 'child_005')
ON DUPLICATE KEY UPDATE status = '0';

INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT u.user_id, 2, NOW(), '0', NOW() FROM sys_user u 
WHERE u.user_name IN ('child_006', 'child_007', 'child_008', 'child_009', 'child_010')
ON DUPLICATE KEY UPDATE status = '0';

INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT u.user_id, 3, NOW(), '0', NOW() FROM sys_user u 
WHERE u.user_name IN ('child_011', 'child_012', 'child_013', 'child_014', 'child_015', 'child_016', 'child_017')
ON DUPLICATE KEY UPDATE status = '0';

INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT u.user_id, 4, NOW(), '0', NOW() FROM sys_user u 
WHERE u.user_name IN ('child_018', 'child_019', 'child_020', 'child_021', 'child_022', 'child_023')
ON DUPLICATE KEY UPDATE status = '0';

INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT u.user_id, 5, NOW(), '0', NOW() FROM sys_user u 
WHERE u.user_name IN ('child_024', 'child_025', 'child_026', 'child_027', 'child_028', 'child_029', 'child_030')
ON DUPLICATE KEY UPDATE status = '0';

INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT u.user_id, 6, NOW(), '0', NOW() FROM sys_user u 
WHERE u.user_name IN ('child_031', 'child_032', 'child_033', 'child_034', 'child_035', 'child_036')
ON DUPLICATE KEY UPDATE status = '0';

INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT u.user_id, 7, NOW(), '0', NOW() FROM sys_user u 
WHERE u.user_name IN ('child_037', 'child_038', 'child_039', 'child_040', 'child_041', 'child_042', 'child_043', 'child_044')
ON DUPLICATE KEY UPDATE status = '0';

INSERT INTO `sys_student_class` (student_id, class_id, join_time, status, create_time)
SELECT u.user_id, 8, NOW(), '0', NOW() FROM sys_user u 
WHERE u.user_name IN ('child_045', 'child_046', 'child_047', 'child_048', 'child_049', 'child_050')
ON DUPLICATE KEY UPDATE status = '0';

-- 更新班级当前学生数
UPDATE sys_class c
SET c.current_students = (
    SELECT COUNT(*) 
    FROM sys_student_class sc 
    WHERE sc.class_id = c.class_id AND sc.status = '0'
);

-- ============================================
-- 第八部分：家长-幼儿关联数据初始化
-- ============================================

-- 建立学生和家长的关联关系（自动匹配 parent_{学生用户名} 格式的家长）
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
  AND NOT EXISTS (
    SELECT 1 FROM `parent_child_relation` pcr 
    WHERE pcr.parent_id = p.user_id AND pcr.child_id = c.user_id
  );

-- 手动建立 parent_zhang 和 child_xiaoming 的关联关系（特殊测试用户）
INSERT INTO `parent_child_relation` (parent_id, child_id, relation_type, status, create_time, update_time)
SELECT 9, 10, 'parent', '0', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `parent_child_relation` pcr 
    WHERE pcr.parent_id = 9 AND pcr.child_id = 10
);

-- 手动建立 parent_zhang 和 child_002（小红）的关联关系（张爸爸的第二个孩子）
INSERT INTO `parent_child_relation` (parent_id, child_id, relation_type, status, create_time, update_time)
SELECT 9, (SELECT user_id FROM sys_user WHERE user_name = 'child_002' LIMIT 1), 'parent', '0', NOW(), NOW()
FROM DUAL
WHERE EXISTS (SELECT 1 FROM sys_user WHERE user_name = 'child_002')
  AND NOT EXISTS (
    SELECT 1 FROM `parent_child_relation` pcr 
    WHERE pcr.parent_id = 9 AND pcr.child_id = (SELECT user_id FROM sys_user WHERE user_name = 'child_002' LIMIT 1)
);

-- 更新已有关联的 status 和 relation_type（如果为 null）
UPDATE `parent_child_relation` 
SET `status` = COALESCE(`status`, '0'), 
    `relation_type` = COALESCE(`relation_type`, 'parent'),
    `update_time` = NOW()
WHERE (`status` IS NULL OR `relation_type` IS NULL);

-- ============================================
-- 第九部分：绘本库数据初始化
-- ============================================

-- 插入示例绘本数据（使用不同颜色和主题的封面图片）
INSERT INTO `picture_book` (title, author, cover_url, difficulty, age_min, age_max, grade_level, class_category, description, total_pages, content, status, create_time, update_time) VALUES
-- 简单难度绘本（适合3-4岁，启蒙班）
('The Very Hungry Caterpillar', 'Eric Carle', 'https://picsum.photos/seed/caterpillar/200/300', 'easy', 3, 4, 'preschool', '启蒙', '经典绘本，讲述毛毛虫变成蝴蝶的故事', 20, '[]', '0', NOW(), NOW()),
('Brown Bear, Brown Bear', 'Bill Martin Jr.', 'https://picsum.photos/seed/brownbear/200/300', 'easy', 3, 4, 'preschool', '启蒙', '颜色和动物认知绘本', 15, '[]', '0', NOW(), NOW()),
('Goodnight Moon', 'Margaret Wise Brown', 'https://picsum.photos/seed/moon/200/300', 'easy', 3, 4, 'preschool', '启蒙', '睡前故事绘本', 12, '[]', '0', NOW(), NOW()),
('Green Eggs and Ham', 'Dr. Seuss', 'https://picsum.photos/seed/greeneggs/200/300', 'easy', 3, 5, 'preschool', '启蒙', '有趣的韵律绘本', 18, '[]', '0', NOW(), NOW()),

-- 简单难度绘本（适合5-6岁，基础班）
('The Cat in the Hat', 'Dr. Seuss', 'https://picsum.photos/seed/catinthehat/200/300', 'easy', 5, 6, 'primary', '基础', '经典故事绘本', 25, '[]', '0', NOW(), NOW()),
('Where the Wild Things Are', 'Maurice Sendak', 'https://picsum.photos/seed/wildthings/200/300', 'medium', 5, 6, 'primary', '基础', '想象力丰富的故事', 30, '[]', '0', NOW(), NOW()),

-- 中等难度绘本（适合7-8岁，进阶班）
('Charlotte''s Web', 'E.B. White', 'https://picsum.photos/seed/charlotte/200/300', 'medium', 7, 8, 'intermediate', '进阶', '友谊主题的长篇故事', 40, '[]', '0', NOW(), NOW()),
('The Magic Tree House', 'Mary Pope Osborne', 'https://picsum.photos/seed/treehouse/200/300', 'medium', 7, 8, 'intermediate', '进阶', '冒险故事系列', 35, '[]', '0', NOW(), NOW()),

-- 困难难度绘本（适合9-10岁，提高班）
('Harry Potter and the Philosopher''s Stone', 'J.K. Rowling', 'https://picsum.photos/seed/harrypotter/200/300', 'hard', 9, 10, 'advanced', '提高', '魔法冒险故事', 50, '[]', '0', NOW(), NOW()),
('The Chronicles of Narnia', 'C.S. Lewis', 'https://picsum.photos/seed/narnia/200/300', 'hard', 9, 10, 'advanced', '提高', '奇幻冒险故事', 45, '[]', '0', NOW(), NOW())
ON DUPLICATE KEY UPDATE title = VALUES(title), difficulty = VALUES(difficulty), cover_url = VALUES(cover_url);

-- ============================================
-- 第十部分：更新绘本封面图片
-- ============================================
-- ============================================
-- 第十一部分：教师推荐和指导表
-- ============================================

-- 教师推荐表（每日推荐）
CREATE TABLE IF NOT EXISTS `teacher_recommendation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '推荐ID',
  `teacher_id` bigint NOT NULL COMMENT '教师用户ID',
  `student_id` bigint NOT NULL COMMENT '学生用户ID',
  `class_id` bigint DEFAULT NULL COMMENT '班级ID',
  `type` varchar(20) DEFAULT 'recommendation' COMMENT '类型：recommendation=每日推荐, guidance=个性化指导',
  `content` text NOT NULL COMMENT '推荐内容（HTML格式）',
  `resources` text COMMENT '关联资源（JSON格式：课件、绘本、音频等）',
  `status` char(1) DEFAULT '0' COMMENT '状态：0=已发送, 1=已读, 2=已删除',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_teacher_id` (`teacher_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_class_id` (`class_id`),
  KEY `idx_type` (`type`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师推荐和指导表';

-- ============================================
-- 第十二部分：ETL数据同步相关表结构（合并自 schema_sync.sql）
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

-- 为 sys_user 添加同步标记字段（兼容可重复执行）
SET @db := DATABASE();

SELECT COUNT(*) INTO @has_sync_status
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'sync_status';
SET @sql := IF(@has_sync_status = 0,
  'ALTER TABLE `sys_user` ADD COLUMN `sync_status` varchar(20) DEFAULT \'PENDING\' COMMENT \'同步状态：PENDING=待同步, SYNCED=已同步, FAILED=同步失败\' AFTER `update_time`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @has_sync_time
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'sync_time';
SET @sql := IF(@has_sync_time = 0,
  'ALTER TABLE `sys_user` ADD COLUMN `sync_time` datetime DEFAULT NULL COMMENT \'最后同步时间\' AFTER `sync_status`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @has_sync_type
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'sync_type';
SET @sql := IF(@has_sync_type = 0,
  'ALTER TABLE `sys_user` ADD COLUMN `sync_type` varchar(20) DEFAULT NULL COMMENT \'同步类型：INCREMENTAL=增量, FULL=全量\' AFTER `sync_time`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 初始化同步配置数据（幂等）
INSERT INTO `data_sync_config` (`config_name`, `source_table`, `target_table`, `sync_type`, `sync_field`, `enabled`, `cron_expression`, `batch_size`) VALUES
('用户数据同步', 'sys_user', 'stat_user', 'INCREMENTAL', 'update_time', 1, '0 0 2 * * ?', 1000),
('班级数据同步', 'sys_class', 'stat_class', 'INCREMENTAL', 'update_time', 1, '0 0 2 * * ?', 1000),
('学习计划同步', 'study_plan', 'stat_study_plan', 'INCREMENTAL', 'update_time', 1, '0 0 3 * * ?', 1000),
('消息数据同步', 'message', 'stat_message', 'INCREMENTAL', 'create_time', 1, '0 */30 * * * ?', 500)
ON DUPLICATE KEY UPDATE
  config_name = VALUES(config_name),
  target_table = VALUES(target_table),
  sync_type = VALUES(sync_type),
  sync_field = VALUES(sync_field),
  enabled = VALUES(enabled),
  cron_expression = VALUES(cron_expression),
  batch_size = VALUES(batch_size);

-- ============================================
-- 第十三部分：历史SQL补丁整合（学习计划字段、重复关系清理）
-- ============================================

-- 学习计划表字段兼容补丁（合并自 add_study_plan_completion_image.sql 等）
SELECT COUNT(*) INTO @has_study_plan_module
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'study_plan' AND COLUMN_NAME = 'module';
SET @sql := IF(@has_study_plan_module = 0,
  'ALTER TABLE `study_plan` ADD COLUMN `module` varchar(50) DEFAULT \'other\' COMMENT \'所属模块\' AFTER `end_date`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @has_study_plan_duration
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'study_plan' AND COLUMN_NAME = 'duration';
SET @sql := IF(@has_study_plan_duration = 0,
  'ALTER TABLE `study_plan` ADD COLUMN `duration` int DEFAULT 15 COMMENT \'预计时长（分钟）\' AFTER `module`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @has_study_plan_completion_image
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'study_plan' AND COLUMN_NAME = 'completion_image';
SET @sql := IF(@has_study_plan_completion_image = 0,
  'ALTER TABLE `study_plan` ADD COLUMN `completion_image` varchar(500) DEFAULT NULL COMMENT \'完成证明图片URL\' AFTER `status`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 清理重复的家长-孩子关联记录（合并自 cleanup_duplicate_parent_child_relations.sql）
DELETE t1
FROM parent_child_relation t1
JOIN parent_child_relation t2
  ON t1.parent_id = t2.parent_id
 AND t1.child_id = t2.child_id
 AND t1.id > t2.id
WHERE t1.status = '0'
  AND t2.status = '0';

-- ============================================
-- 初始化完成
-- ============================================
