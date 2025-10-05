-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
  user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_name VARCHAR(30) NOT NULL,
  nick_name VARCHAR(30) NOT NULL,
  user_type VARCHAR(2) DEFAULT '00',
  email VARCHAR(50) DEFAULT '',
  phonenumber VARCHAR(11) DEFAULT '',
  password VARCHAR(100) DEFAULT '123456',
  status CHAR(1) DEFAULT '0',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
  role_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_name VARCHAR(30) NOT NULL,
  role_key VARCHAR(100) NOT NULL,
  status CHAR(1) NOT NULL DEFAULT '0',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id)
);

-- 菜单权限表
CREATE TABLE IF NOT EXISTS sys_menu (
  menu_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  menu_name VARCHAR(50) NOT NULL,
  parent_id BIGINT DEFAULT 0,
  order_num INT DEFAULT 0,
  path VARCHAR(200) DEFAULT '',
  component VARCHAR(255) DEFAULT NULL,
  menu_type CHAR(1) DEFAULT '',
  visible CHAR(1) DEFAULT '0',
  perms VARCHAR(100) DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS sys_role_menu (
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, menu_id)
);

-- 家长-幼儿关联表
CREATE TABLE IF NOT EXISTS parent_child_relation (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  parent_id BIGINT NOT NULL,
  child_id BIGINT NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 初始化数据
INSERT INTO sys_user (user_id, user_name, nick_name, user_type, email, phonenumber, password) VALUES
(1, 'admin', '管理员', '00', 'admin@childenglish.com', '13800138000', '123456'),
(2, 'parent_zhang', '张爸爸', '01', 'zhang@test.com', '13800138001', '123456'),
(3, 'child_xiaoming', '小明', '02', '', '', '123456'),
(4, 'teacher_li', '李老师', '03', 'li@test.com', '13800138002', '123456');

INSERT INTO sys_role (role_id, role_name, role_key, status) VALUES
(1, '超级管理员', 'admin', '0'),
(2, '家长', 'parent', '0'),
(3, '幼儿', 'child', '0'),
(4, '教师', 'teacher', '0');

INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 2), (3, 3), (4, 4);

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, menu_type, visible, perms) VALUES
(1, '系统管理', 0, 1, 'system', NULL, 'M', '0', 'system:manage'),
(2, '用户管理', 1, 1, 'user', 'system/user/index', 'C', '0', 'system:user:list'),
(3, '角色管理', 1, 2, 'role', 'system/role/index', 'C', '0', 'system:role:list'),
(100, '学习中心', 0, 2, 'learning', NULL, 'M', '0', 'learning:manage'),
(101, '磨耳朵', 100, 1, 'listening', 'learning/listening/index', 'C', '0', 'learning:listening:view'),
(102, '绘本阅读', 100, 2, 'reading', 'learning/reading/index', 'C', '0', 'learning:reading:view'),
(103, '游戏闯关', 100, 3, 'game', 'learning/game/index', 'C', '0', 'learning:game:view'),
(200, '家长中心', 0, 3, 'parent', NULL, 'M', '0', 'parent:manage'),
(201, '孩子学习', 200, 1, 'childLearning', 'parent/childLearning/index', 'C', '0', 'parent:child:view'),
(202, '学习报告', 200, 2, 'report', 'parent/report/index', 'C', '0', 'parent:report:view'),
(300, '教学中心', 0, 4, 'teaching', NULL, 'M', '0', 'teaching:manage'),
(301, '班级管理', 300, 1, 'class', 'teaching/class/index', 'C', '0', 'teaching:class:view');

INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 100), (1, 101), (1, 102), (1, 103), (1, 200), (1, 201), (1, 202), (1, 300), (1, 301),
(2, 200), (2, 201), (2, 202),
(3, 100), (3, 101), (3, 102), (3, 103),
(4, 300), (4, 301);

INSERT INTO parent_child_relation (parent_id, child_id) VALUES
(2, 3);