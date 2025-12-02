-- 清空所有音频的歌词，准备重新识别
-- 执行此SQL后，需要为每首音频重新识别歌词

-- 清空所有已识别的歌词（lyrics_status = 2）
UPDATE audio_library 
SET lyrics = NULL, lyrics_status = 0 
WHERE lyrics_status = 2;

-- 验证清空结果
SELECT 
    id,
    title,
    lyrics_status,
    CASE 
        WHEN lyrics IS NULL THEN 'NULL' 
        WHEN lyrics = '' THEN 'EMPTY' 
        ELSE 'HAS_LYRICS' 
    END as lyrics_status_check
FROM audio_library 
ORDER BY id;

-- 清空后，需要在前端为每首音频点击"识别歌词"按钮重新识别

