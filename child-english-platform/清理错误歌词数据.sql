-- 清理错误的歌词数据
-- 如果所有音频都显示相同的模拟歌词，执行此SQL清理

-- 方法1：清空所有音频的歌词（推荐）
-- 这样可以让系统重新识别每首音频的歌词
UPDATE `audio_library` 
SET `lyrics` = NULL, 
    `lyrics_status` = 0 
WHERE `lyrics` IS NOT NULL;

-- 方法2：只清空包含"Twinkle"的歌词（如果确定是模拟数据）
-- UPDATE `audio_library` 
-- SET `lyrics` = NULL, 
--     `lyrics_status` = 0 
-- WHERE `lyrics` LIKE '%Twinkle%';

-- 验证：查看清理后的数据
-- SELECT id, title, lyrics_status, 
--        CASE WHEN lyrics IS NULL THEN 'NULL' ELSE '有歌词' END as lyrics_status_text
-- FROM `audio_library` 
-- ORDER BY id;

