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
  UNIQUE KEY `uk_parent_child` (`parent_id`, `child_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_child_id` (`child_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长-幼儿关联表';

-- 班级表
CREATE TABLE IF NOT EXISTS `class_info` (
  `class_id` bigint NOT NULL AUTO_INCREMENT COMMENT '班级ID',
  `class_name` varchar(100) NOT NULL COMMENT '班级名称',
  `class_category` varchar(20) DEFAULT NULL COMMENT '适合班级类别：启蒙、基础、进阶、提高',
  `grade_level` varchar(50) NOT NULL COMMENT '适合年级：preschool（学前）、primary（小学低年级）、intermediate（小学中年级）、advanced（小学高年级）',
  `age_range` varchar(50) NOT NULL COMMENT '适合年龄范围',
  `max_students` int DEFAULT 30 COMMENT '最大学生数',
  `current_students` int DEFAULT 0 COMMENT '当前学生数',
  `teacher_id` bigint DEFAULT NULL COMMENT '班主任教师ID',
  `description` text COMMENT '班级描述',
  `status` char(1) DEFAULT '0' COMMENT '状态：0=正常, 1=停用',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`class_id`),
  KEY `idx_teacher_id` (`teacher_id`),
  KEY `idx_grade_level` (`grade_level`),
  KEY `idx_class_category` (`class_category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级信息表';

-- 学生班级关联表
CREATE TABLE IF NOT EXISTS `student_class_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` bigint NOT NULL COMMENT '学生用户ID',
  `class_id` bigint NOT NULL COMMENT '班级ID',
  `join_date` date DEFAULT NULL COMMENT '加入日期',
  `status` char(1) DEFAULT '0' COMMENT '状态：0=正常, 1=停用',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_class` (`student_id`, `class_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_class_id` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生班级关联表';

-- 学习计划表
CREATE TABLE IF NOT EXISTS `study_plan` (
  `plan_id` bigint NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `parent_id` bigint NOT NULL COMMENT '家长用户ID',
  `child_id` bigint NOT NULL COMMENT '学生用户ID',
  `plan_name` varchar(200) NOT NULL COMMENT '计划名称',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `module` varchar(50) DEFAULT 'other' COMMENT '学习模块：listening（听力）、reading（阅读）、game（游戏）、other（其他）',
  `duration` int DEFAULT 15 COMMENT '建议每日学习时长（分钟）',
  `goals` text COMMENT '学习目标',
  `status` char(1) DEFAULT '0' COMMENT '状态：0=正常, 1=停用',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`plan_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_child_id` (`child_id`),
  KEY `idx_start_date` (`start_date`),
  KEY `idx_end_date` (`end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习计划表';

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

-- 教师推荐表
CREATE TABLE IF NOT EXISTS `teacher_recommendation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '推荐ID',
  `teacher_id` bigint NOT NULL COMMENT '教师用户ID',
  `student_id` bigint NOT NULL COMMENT '学生用户ID',
  `title` varchar(200) NOT NULL COMMENT '推荐标题',
  `content` text NOT NULL COMMENT '推荐内容',
  `resource_type` varchar(50) DEFAULT 'book' COMMENT '资源类型：book（绘本）、audio（音频）、game（游戏）',
  `resource_id` bigint DEFAULT NULL COMMENT '资源ID（对应绘本ID、音频ID等）',
  `status` int DEFAULT 1 COMMENT '状态：0=禁用, 1=启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_teacher_id` (`teacher_id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_resource_type` (`resource_type`),
  KEY `idx_resource_id` (`resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师推荐表';

-- 消息表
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

-- ============================================
-- 第二部分：初始化数据
-- ============================================

-- 初始化角色数据
INSERT INTO `sys_role` (`role_id`, `role_name`, `role_key`, `status`, `create_time`) VALUES
(1, '超级管理员', 'admin', '0', NOW()),
(2, '教师', 'teacher', '0', NOW()),
(3, '家长', 'parent', '0', NOW()),
(4, '学生', 'student', '0', NOW());

-- 初始化用户数据
INSERT INTO `sys_user` (`user_id`, `user_name`, `nick_name`, `user_type`, `password`, `status`, `create_time`) VALUES
(1, 'admin', '系统管理员', '00', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(2, 'teacher_li', '李老师', '03', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(3, 'teacher_wang', '王老师', '03', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(4, 'teacher_zhang', '张老师', '03', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(5, 'parent_zhang', '张先生', '01', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(6, 'parent_wang', '王女士', '01', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(7, 'parent_liu', '刘先生', '01', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(8, 'parent_chen', '陈女士', '01', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(9, 'parent_zhao', '赵先生', '01', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(10, 'child_xiaoming', '小明', '02', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(11, 'child_xiaohong', '小红', '02', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW()),
(12, 'child_xiaogang', '小刚', '02', '$2a$10$7JB720yubVSOfvVWbfXCOOxjTOQcQjmrJF1ZM4nAVccp/.rkMlDWa', '0', NOW());

-- 用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2), (3, 2), (4, 2),
(5, 3), (6, 3), (7, 3), (8, 3), (9, 3),
(10, 4), (11, 4), (12, 4);

-- 家长-幼儿关联
INSERT INTO `parent_child_relation` (`parent_id`, `child_id`) VALUES
(5, 10), (6, 11), (7, 12);

-- 班级数据
INSERT INTO `class_info` (`class_id`, `class_name`, `class_category`, `grade_level`, `age_range`, `teacher_id`, `description`) VALUES
(1, '启蒙班A', '启蒙', 'preschool', '3-4岁', 2, '适合3-4岁幼儿的英语启蒙'),
(2, '启蒙班B', '启蒙', 'preschool', '4-5岁', 3, '适合4-5岁幼儿的英语启蒙'),
(3, '基础班A', '基础', 'primary', '5-6岁', 4, '适合5-6岁儿童的英语基础学习'),
(4, '进阶班A', '进阶', 'intermediate', '6-7岁', 2, '适合6-7岁儿童的英语进阶学习'),
(5, '提高班A', '提高', 'advanced', '7-8岁', 3, '适合7-8岁儿童的英语提高学习');

-- 学生班级关联
INSERT INTO `student_class_relation` (`student_id`, `class_id`, `join_date`) VALUES
(10, 2, DATE_SUB(NOW(), INTERVAL 2 MONTH)),
(11, 3, DATE_SUB(NOW(), INTERVAL 3 MONTH)),
(12, 1, DATE_SUB(NOW(), INTERVAL 1 MONTH));