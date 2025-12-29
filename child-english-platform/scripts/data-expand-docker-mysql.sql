-- Data expansion script (Docker built-in MySQL)
-- Purpose: generate random learning records for students in a given date range.

USE child_english;

SET @days := 30;              -- 最近 N 天（当 @month 为空时生效）
SET @month := NULL;           -- 指定月份: 'YYYY-MM'，例如 '2025-12'；为空则使用最近 @days 天
SET @rate := 0.9;             -- 生成率（0-1），默认 0.9
SET @recommend_rate := 0.3;   -- 教师推荐/指导生成率（0-1），默认 0.3

SET @start_date := IF(@month IS NULL OR @month = '', DATE_SUB(CURDATE(), INTERVAL (@days - 1) DAY), STR_TO_DATE(CONCAT(@month, '-01'), '%Y-%m-%d'));
SET @end_date := IF(@month IS NULL OR @month = '', CURDATE(), LAST_DAY(@start_date));
SET @max_offset := DATEDIFF(@end_date, @start_date);

DROP TEMPORARY TABLE IF EXISTS tmp_students;
CREATE TEMPORARY TABLE tmp_students AS
SELECT
  u.user_id AS student_id,
  sc.class_id AS class_id,
  COALESCE(c.teacher_id, (SELECT user_id FROM sys_user WHERE user_type = '03' ORDER BY user_id LIMIT 1)) AS teacher_id
FROM sys_user u
LEFT JOIN sys_student_class sc ON sc.student_id = u.user_id AND sc.status = '0'
LEFT JOIN sys_class c ON c.class_id = sc.class_id
WHERE u.user_type = '02';

DROP TEMPORARY TABLE IF EXISTS tmp_student_book;
CREATE TEMPORARY TABLE tmp_student_book AS
SELECT
  s.student_id,
  (SELECT pb.book_id FROM picture_book pb ORDER BY RAND() LIMIT 1) AS book_id
FROM tmp_students s;

DROP TEMPORARY TABLE IF EXISTS tmp_seq;
CREATE TEMPORARY TABLE tmp_seq (
  n INT NOT NULL PRIMARY KEY
);
INSERT INTO tmp_seq (n)
SELECT
  a.n + b.n * 10 + c.n * 100 AS n
FROM
  (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
   UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a
  CROSS JOIN
  (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
   UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b
  CROSS JOIN
  (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
   UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) c
WHERE a.n + b.n * 10 + c.n * 100 <= @max_offset;

DROP TEMPORARY TABLE IF EXISTS tmp_dates;
CREATE TEMPORARY TABLE tmp_dates AS
SELECT DATE_ADD(@start_date, INTERVAL n DAY) AS study_date
FROM tmp_seq;

DROP TEMPORARY TABLE IF EXISTS tmp_modules;
CREATE TEMPORARY TABLE tmp_modules AS
SELECT 'listening' AS module_type
UNION ALL SELECT 'reading'
UNION ALL SELECT 'game';
INSERT IGNORE INTO student_learning_record
(student_id, study_date, module_type, study_time_minutes, completed_count, progress_percent, progress_detail, stars_earned, create_time, update_time)
SELECT
  s.student_id,
  d.study_date,
  m.module_type,
  CASE
    WHEN m.module_type = 'listening' THEN FLOOR(15 + RAND() * 31)
    WHEN m.module_type = 'reading' THEN FLOOR(10 + RAND() * 21)
    WHEN m.module_type = 'game' THEN FLOOR(5 + RAND() * 21)
    ELSE 10
  END AS study_time_minutes,
  CASE
    WHEN m.module_type = 'reading' THEN FLOOR(1 + RAND() * 3)
    WHEN m.module_type = 'game' THEN FLOOR(1 + RAND() * 6)
    ELSE 0
  END AS completed_count,
  CASE
    WHEN m.module_type = 'listening' THEN FLOOR(40 + RAND() * 61)
    ELSE FLOOR(50 + RAND() * 51)
  END AS progress_percent,
  NULL AS progress_detail,
  CASE
    WHEN m.module_type = 'listening' THEN FLOOR(2 + RAND() * 7)
    WHEN m.module_type = 'reading' THEN FLOOR(3 + RAND() * 6)
    WHEN m.module_type = 'game' THEN FLOOR(1 + RAND() * 8)
    ELSE 0
  END AS stars_earned,
  TIMESTAMP(d.study_date, '20:00:00') AS create_time,
  TIMESTAMP(d.study_date, '20:05:00') AS update_time
FROM tmp_students s
CROSS JOIN tmp_dates d
CROSS JOIN tmp_modules m
WHERE RAND() < @rate;

INSERT INTO student_reading_progress
(student_id, book_id, progress, current_page, read_count, last_read_time, create_time, update_time)
SELECT
  sb.student_id,
  sb.book_id,
  FLOOR(10 + RAND() * 91) AS progress,
  1 AS current_page,
  FLOOR(1 + RAND() * 10) AS read_count,
  TIMESTAMP(@end_date, '21:00:00') AS last_read_time,
  NOW() AS create_time,
  NOW() AS update_time
FROM tmp_student_book sb
WHERE sb.book_id IS NOT NULL
ON DUPLICATE KEY UPDATE
  progress = GREATEST(progress, VALUES(progress)),
  read_count = read_count + VALUES(read_count),
  last_read_time = VALUES(last_read_time),
  update_time = NOW();

INSERT INTO teacher_recommendation
(teacher_id, student_id, class_id, type, content, resources, status, read_time, create_time, update_time)
SELECT
  s.teacher_id,
  s.student_id,
  s.class_id,
  CASE WHEN RAND() < 0.6 THEN 'recommendation' ELSE 'guidance' END AS type,
  CONCAT('自动生成学习建议（', DATE_FORMAT(d.study_date, '%Y-%m-%d'), '）：建议坚持每日学习，完成听力+阅读任务。') AS content,
  '[]' AS resources,
  '0' AS status,
  NULL AS read_time,
  TIMESTAMP(d.study_date, '09:00:00') AS create_time,
  TIMESTAMP(d.study_date, '09:00:00') AS update_time
FROM tmp_students s
CROSS JOIN tmp_dates d
WHERE RAND() < @recommend_rate
  AND NOT EXISTS (
    SELECT 1 FROM teacher_recommendation tr
    WHERE tr.student_id = s.student_id
      AND tr.content = CONCAT('自动生成学习建议（', DATE_FORMAT(d.study_date, '%Y-%m-%d'), '）：建议坚持每日学习，完成听力+阅读任务。')
  );

SELECT
  COUNT(*) AS records_added,
  MIN(study_date) AS min_date,
  MAX(study_date) AS max_date
FROM student_learning_record
WHERE study_date BETWEEN @start_date AND @end_date;
