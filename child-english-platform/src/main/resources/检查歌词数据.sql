-- 检查所有音频的歌词数据，看看是否有相同的歌词

SELECT 
    id,
    title,
    lyrics_status,
    CASE 
        WHEN lyrics IS NULL THEN 'NULL' 
        WHEN lyrics = '' THEN 'EMPTY' 
        ELSE SUBSTRING(lyrics, 1, 150) 
    END as lyrics_preview,
    LENGTH(lyrics) as lyrics_length
FROM audio_library 
ORDER BY id;

-- 如果发现所有音频的lyrics_preview都相同，说明需要重新识别
-- 可以执行以下SQL清空所有歌词：
-- UPDATE audio_library SET lyrics = NULL, lyrics_status = 0 WHERE lyrics_status = 2;

