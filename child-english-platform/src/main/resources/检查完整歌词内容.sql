-- 检查所有音频的完整歌词内容，看看是否有相同的歌词

SELECT 
    id,
    title,
    lyrics_status,
    lyrics as full_lyrics,
    LENGTH(lyrics) as lyrics_length
FROM audio_library 
WHERE lyrics IS NOT NULL AND lyrics != ''
ORDER BY id;

-- 如果发现所有音频的lyrics内容都相同，需要清空并重新识别
-- 清空SQL：
-- UPDATE audio_library SET lyrics = NULL, lyrics_status = 0 WHERE lyrics_status = 2;

