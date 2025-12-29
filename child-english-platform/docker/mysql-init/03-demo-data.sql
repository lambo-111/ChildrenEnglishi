USE child_english;

SET NAMES utf8mb4;
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;

INSERT INTO `audio_library` (`id`, `title`, `description`, `audio_url`, `audio_file_name`, `audio_type`, `difficulty`, `duration`, `file_size`, `upload_user`, `review_status`, `display_order`, `status`, `lyrics`, `lyrics_status`, `create_time`, `update_time`) VALUES
(1, '两只老虎', '经典儿歌，适合启蒙阶段', '/file/preview/353a5313-c522-4d65-9af9-bbd62dcdb6ae.mp3', '353a5313-c522-4d65-9af9-bbd62dcdb6ae.mp3', 'nursery_rhyme', 'simple', 180, 6915352, 'teacher_li', 1, 1, 1, '[]', 0, NOW(), NOW()),
(2, '小星星', '动物主题儿歌', '/file/preview/4ecbf5fa-7468-4a4a-b04c-fb5782ac0217.mp3', '4ecbf5fa-7468-4a4a-b04c-fb5782ac0217.mp3', 'children_song', 'simple', 150, 2515492, 'teacher_wang', 1, 2, 1, '[]', 0, NOW(), NOW()),
(3, 'shape of you', '睡前故事音频', '/file/preview/7902535d-7f51-4d0f-bbc7-f8e30dd7aee3.mp3', '7902535d-7f51-4d0f-bbc7-f8e30dd7aee3.mp3', 'story', 'medium', 240, 3740974, 'teacher_zhang', 1, 3, 1, '[]', 0, NOW(), NOW())
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `description` = VALUES(`description`),
  `audio_url` = VALUES(`audio_url`),
  `audio_type` = VALUES(`audio_type`),
  `difficulty` = VALUES(`difficulty`),
  `review_status` = VALUES(`review_status`),
  `display_order` = VALUES(`display_order`),
  `status` = VALUES(`status`),
  `update_time` = VALUES(`update_time`);