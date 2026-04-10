-- 更新已存在的实验截止时间为 2026-05-30 23:59:59
-- 用于解决学生端显示"实验已截止提交"的问题

-- 方案1：更新所有实验的截止时间
UPDATE experiments 
SET deadline = '2026-05-30 23:59:59',
    updated_at = NOW()
WHERE title LIKE '%数据包分析%' OR id = 'exp-packet-analysis-001';

-- 显示更新结果
SELECT id, title, deadline FROM experiments WHERE deadline IS NOT NULL;
