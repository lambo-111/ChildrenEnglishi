-- 为学习计划表添加完成证明图片字段
ALTER TABLE `study_plan`
ADD COLUMN `completion_image` varchar(500) DEFAULT NULL COMMENT '完成证明图片URL' AFTER `status`;



