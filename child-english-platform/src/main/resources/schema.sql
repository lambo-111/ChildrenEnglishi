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