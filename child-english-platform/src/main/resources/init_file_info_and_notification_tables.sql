-- ============================================
-- 文件信息和通知表完整建表语句
-- ============================================
-- 说明：此脚本包含 file_info 和 notification 表的完整建表语句
-- 如果表已存在，会报错，需要先删除或使用 DROP TABLE IF EXISTS
-- ============================================

USE child_english;

-- ============================================
-- 1. 创建文件信息表 (file_info)
-- ============================================
DROP TABLE IF EXISTS `file_info`;

CREATE TABLE `file_info` (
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

-- ============================================
-- 2. 创建通知表 (notification)
-- ============================================
DROP TABLE IF EXISTS `notification`;

CREATE TABLE `notification` (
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

