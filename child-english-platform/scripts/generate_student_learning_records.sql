-- 批量生成学生学习记录脚本
-- 使用方法：在数据库中执行此脚本，会为所有学生生成最近30天的学习记录

-- 1. 先查看所有学生ID（可选，用于确认）
-- SELECT user_id, user_name, nick_name FROM sys_user WHERE user_type = '02' ORDER BY user_id;

-- 2. 为每个学生生成最近30天的学习记录
-- 注意：由于有唯一约束 uk_student_date_module，如果记录已存在会报错
-- 可以使用 INSERT IGNORE 或者先删除再插入

-- 方案A：使用 INSERT IGNORE（推荐，不会报错）
INSERT IGNORE INTO `student_learning_record` 
(`student_id`, `study_date`, `module_type`, `study_time_minutes`, `completed_count`, `stars_earned`, `create_time`, `update_time`)
SELECT 
    s.id AS student_id,
    DATE_SUB(CURDATE(), INTERVAL day_offset DAY) AS study_date,
    module_type,
    -- 听力：随机15-45分钟
    CASE WHEN module_type = 'listening' THEN FLOOR(15 + RAND() * 30)
         ELSE FLOOR(5 + RAND() * 20) END AS study_time_minutes,
    -- 完成数：阅读和游戏模块有完成数
    CASE WHEN module_type = 'reading' THEN FLOOR(1 + RAND() * 3)
         WHEN module_type = 'game' THEN FLOOR(1 + RAND() * 5)
         ELSE 0 END AS completed_count,
    -- 星星数：根据学习时长和完成数计算
    CASE WHEN module_type = 'listening' THEN FLOOR(3 + RAND() * 7)
         WHEN module_type = 'reading' THEN FLOOR(5 + RAND() * 5)
         WHEN module_type = 'game' THEN FLOOR(2 + RAND() * 8)
         ELSE 0 END AS stars_earned,
    NOW() - INTERVAL day_offset DAY AS create_time,
    NOW() - INTERVAL day_offset DAY AS update_time
FROM 
    (SELECT user_id AS id FROM sys_user WHERE user_type = '02') AS s
CROSS JOIN 
    (SELECT 0 AS day_offset UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4
     UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9
     UNION SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14
     UNION SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19
     UNION SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24
     UNION SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29) AS days
CROSS JOIN 
    (SELECT 'listening' AS module_type UNION SELECT 'reading' UNION SELECT 'game') AS modules
WHERE 
    -- 随机决定是否生成记录（70%概率生成，让数据更真实）
    RAND() < 0.7
ORDER BY 
    s.id, day_offset, module_type;

-- 查看生成结果统计
SELECT 
    student_id,
    COUNT(*) AS total_records,
    SUM(CASE WHEN module_type = 'listening' THEN 1 ELSE 0 END) AS listening_count,
    SUM(CASE WHEN module_type = 'reading' THEN 1 ELSE 0 END) AS reading_count,
    SUM(CASE WHEN module_type = 'game' THEN 1 ELSE 0 END) AS game_count,
    SUM(study_time_minutes) AS total_minutes,
    SUM(completed_count) AS total_completed,
    SUM(stars_earned) AS total_stars
FROM student_learning_record
WHERE study_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
GROUP BY student_id
ORDER BY student_id;

