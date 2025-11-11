CREATE DATABASE IF NOT EXISTS child_english;
USE child_english;

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` varchar(30) NOT NULL COMMENT '用户账号',
  `nick_name` varchar(30) NOT NULL COMMENT '用户昵称',
  `user_type` varchar(2) DEFAULT '00' COMMENT '用户类型',
  `email` varchar(225) DEFAULT '' COMMENT '邮箱（加密存储）',
  `phonenumber` varchar(225) DEFAULT '' COMMENT '手机号（加密存储）',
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

-- 家长-幼儿关联表
CREATE TABLE IF NOT EXISTS `parent_child_relation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `parent_id` bigint NOT NULL COMMENT '家长用户ID',
  `child_id` bigint NOT NULL COMMENT '幼儿用户ID',
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长幼儿关系表';

-- 角色权限表（新增）
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_code` varchar(100) NOT NULL COMMENT '权限代码',
  `permission_name` varchar(100) NOT NULL COMMENT '权限名称',
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限表';

-- 初始化数据
INSERT INTO `sys_user` VALUES 
(1, 'admin', '管理员', '00', 'admin@childenglish.com', '13800138000', '123456', '0', NOW(), NOW()),
(2, 'parent_zhang', '张爸爸', '01', 'zhang@test.com', '13800138001', '123456', '0', NOW(), NOW()),
(3, 'child_xiaoming', '小明', '02', '', '', '123456', '0', NOW(), NOW()),
(4, 'teacher_li', '李老师', '03', 'li@test.com', '13800138002', '123456', '0', NOW(), NOW());

INSERT INTO `sys_role` VALUES 
(1, '超级管理员', 'admin', '0', NOW()),
(2, '家长', 'parent', '0', NOW()),
(3, '幼儿', 'child', '0', NOW()),
(4, '教师', 'teacher', '0', NOW());

INSERT INTO `sys_user_role` VALUES 
(1, 1), (2, 2), (3, 3), (4, 4);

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
(301, '班级管理', 300, 1, 'class', 'teaching/class/index', 'C', '0', 'teaching:class:view', NOW());

INSERT INTO `sys_role_menu` VALUES 
(1, 1), (1, 2), (1, 3), (1, 100), (1, 101), (1, 102), (1, 200), (1, 201), (1, 300), (1, 301),
(2, 200), (2, 201),
(3, 100), (3, 101), (3, 102),
(4, 300), (4, 301);

INSERT INTO `parent_child_relation` VALUES 
(1, 2, 3, NOW());

-- 插入权限数据
INSERT INTO `sys_role_permission` (role_id, permission_code, permission_name, create_time) VALUES
-- 管理员权限
(1, 'system:user:view', '查看用户', NOW()),
(1, 'system:user:edit', '编辑用户', NOW()),
(1, 'system:user:delete', '删除用户', NOW()),
(1, 'system:role:view', '查看角色', NOW()),
(1, 'system:role:edit', '编辑角色', NOW()),
(1, 'system:role:delete', '删除角色', NOW()),
(1, 'system:permission:view', '查看权限', NOW()),
(1, 'system:permission:edit', '编辑权限', NOW()),

-- 家长权限
(2, 'parent:child:view', '查看孩子', NOW()),
(2, 'parent:progress:view', '查看进度', NOW()),
(2, 'parent:plan:edit', '编辑计划', NOW()),

-- 幼儿权限
(3, 'learning:listening:view', '听力学习', NOW()),
(3, 'learning:reading:view', '绘本阅读', NOW()),
(3, 'learning:game:view', '游戏学习', NOW()),

-- 教师权限
(4, 'teaching:class:view', '查看班级', NOW()),
(4, 'teaching:content:edit', '编辑内容', NOW()),
(4, 'teaching:report:view', '查看报告', NOW());


-- 清空现有数据（可选，如果需要重置）
DELETE FROM sys_user_role;
DELETE FROM sys_user;
DELETE FROM sys_role;

-- 重新插入角色数据（修正角色key）
INSERT INTO `sys_role` VALUES 
(1, '超级管理员', 'admin', '0', NOW()),
(2, '家长', 'parent', '0', NOW()),
(3, '幼儿', 'child', '0', NOW()),
(4, '教师', 'teacher', '0', NOW());

-- 重新插入用户数据（修正用户类型）
INSERT INTO `sys_user` VALUES 
(1, 'admin', '管理员', '00', 'admin@childenglish.com', '13800138000', '123456', '0', NOW(), NOW()),
(2, 'parent_zhang', '张爸爸', '01', 'zhang@test.com', '13800138001', '123456', '0', NOW(), NOW()),
(3, 'child_xiaoming', '小明', '02', '', '', '123456', '0', NOW(), NOW()),
(4, 'teacher_li', '李老师', '03', 'li@test.com', '13800138002', '123456', '0', NOW(), NOW());

-- 重新分配用户角色（确保正确映射）
INSERT INTO `sys_user_role` VALUES 
(1, 1),  -- admin用户 -> admin角色
(2, 2),  -- parent_zhang用户 -> parent角色  
(3, 3),  -- child_xiaoming用户 -> child角色
(4, 4);  -- teacher_li用户 -> teacher角色



-- 确保角色权限表存在
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_code` varchar(100) NOT NULL COMMENT '权限代码',
  `permission_name` varchar(100) NOT NULL COMMENT '权限名称',
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限表';

-- 清空现有权限数据（可选）
DELETE FROM sys_role_permission;

-- 插入默认权限数据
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
(4, 'teaching:report:view', '查看报告', NOW());