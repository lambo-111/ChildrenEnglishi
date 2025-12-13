-- 清理重复的家长-孩子关联记录
-- 只保留每个家长-孩子组合的第一条记录，删除其他重复记录

-- 查看重复记录
SELECT parent_id, child_id, COUNT(*) as count
FROM parent_child_relation
WHERE status = '0'
GROUP BY parent_id, child_id
HAVING COUNT(*) > 1;

-- 删除重复记录，只保留每个组合中ID最小的记录
DELETE t1 FROM parent_child_relation t1
INNER JOIN parent_child_relation t2
WHERE t1.parent_id = t2.parent_id
  AND t1.child_id = t2.child_id
  AND t1.id > t2.id
  AND t1.status = '0'
  AND t2.status = '0';

-- 验证清理结果（应该没有重复了）
SELECT parent_id, child_id, COUNT(*) as count
FROM parent_child_relation
WHERE status = '0'
GROUP BY parent_id, child_id
HAVING COUNT(*) > 1;



