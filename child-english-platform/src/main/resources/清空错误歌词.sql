-- 清空所有音频的错误歌词数据（如果所有音频都显示相同歌词）
-- 执行此SQL后，需要重新识别每首音频的歌词

-- 方法1：清空所有歌词（推荐）
UPDATE `audio_library` 
SET `lyrics` = NULL, `lyrics_status` = 0 
WHERE `lyrics_status` = 2;  -- 只清空已识别的歌词

-- 方法2：如果想清空所有歌词（包括识别失败的）
-- UPDATE `audio_library` 
-- SET `lyrics` = NULL, `lyrics_status` = 0;

-- 验证：查看清空后的结果
-- SELECT id, title, lyrics_status, 
--        CASE WHEN lyrics IS NULL THEN 'NULL' 
--             WHEN lyrics = '' THEN 'EMPTY' 
--             ELSE SUBSTRING(lyrics, 1, 50) END as lyrics_preview
-- FROM audio_library 
-- ORDER BY id;

