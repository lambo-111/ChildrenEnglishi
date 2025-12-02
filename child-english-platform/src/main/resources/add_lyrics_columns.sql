-- 为audio_library表添加歌词相关字段
ALTER TABLE `audio_library` 
ADD COLUMN `lyrics` text COMMENT '歌词内容（JSON格式，包含时间轴）' AFTER `status`,
ADD COLUMN `lyrics_status` int DEFAULT 0 COMMENT '歌词状态：0=未识别, 1=识别中, 2=已识别, 3=识别失败' AFTER `lyrics`;

