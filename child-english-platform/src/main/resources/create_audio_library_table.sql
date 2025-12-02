-- 创建音频库表
-- 如果表已存在，此脚本不会报错（使用 IF NOT EXISTS）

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
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_review_status` (`review_status`),
  KEY `idx_audio_type` (`audio_type`),
  KEY `idx_difficulty` (`difficulty`),
  KEY `idx_display_order` (`display_order`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='音频库表';

