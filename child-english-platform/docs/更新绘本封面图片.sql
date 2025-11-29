-- ============================================
-- 更新绘本封面图片SQL脚本
-- ============================================

USE child_english;

-- 更新现有绘本的封面URL（使用不同的随机图片）
UPDATE `picture_book` SET `cover_url` = 'https://picsum.photos/seed/caterpillar/200/300' WHERE `title` = 'The Very Hungry Caterpillar';
UPDATE `picture_book` SET `cover_url` = 'https://picsum.photos/seed/brownbear/200/300' WHERE `title` = 'Brown Bear, Brown Bear';
UPDATE `picture_book` SET `cover_url` = 'https://picsum.photos/seed/moon/200/300' WHERE `title` = 'Goodnight Moon';
UPDATE `picture_book` SET `cover_url` = 'https://picsum.photos/seed/greeneggs/200/300' WHERE `title` = 'Green Eggs and Ham';
UPDATE `picture_book` SET `cover_url` = 'https://picsum.photos/seed/catinthehat/200/300' WHERE `title` = 'The Cat in the Hat';
UPDATE `picture_book` SET `cover_url` = 'https://picsum.photos/seed/wildthings/200/300' WHERE `title` = 'Where the Wild Things Are';
UPDATE `picture_book` SET `cover_url` = 'https://picsum.photos/seed/charlotte/200/300' WHERE `title` = 'Charlotte''s Web';
UPDATE `picture_book` SET `cover_url` = 'https://picsum.photos/seed/treehouse/200/300' WHERE `title` = 'The Magic Tree House';
UPDATE `picture_book` SET `cover_url` = 'https://picsum.photos/seed/harrypotter/200/300' WHERE `title` = 'Harry Potter and the Philosopher''s Stone';
UPDATE `picture_book` SET `cover_url` = 'https://picsum.photos/seed/narnia/200/300' WHERE `title` = 'The Chronicles of Narnia';

-- 验证更新结果
SELECT book_id, title, cover_url FROM picture_book WHERE cover_url IS NOT NULL AND cover_url != '';

