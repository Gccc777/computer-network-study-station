-- 插入实验数据（如果不存在）
-- 注意：需要先确保有课程和教师数据

-- 检查并插入实验2：数据包分析实验
INSERT INTO experiments (
    id, 
    title, 
    description, 
    instruction_content,
    instruction_attachment,
    course_id,
    teacher_id,
    difficulty_level,
    status,
    estimated_minutes,
    max_score,
    deadline,
    ai_grading_enabled,
    grading_rubric,
    template_content,
    order_index,
    created_at,
    updated_at
)
SELECT 
    'exp-packet-analysis-001',
    '实验2：数据包分析实验',
    '通过Wireshark工具分析网络数据包，理解TCP/IP协议栈的工作原理，掌握常见网络协议的报文格式和交互过程。',
    '<h1>实验2：数据包分析实验</h1><h2>一、实验目的</h2><ol><li>掌握Wireshark网络协议分析工具的使用方法</li><li>理解TCP/IP协议栈的层次结构和工作原理</li><li>分析常见网络协议（HTTP、DNS、TCP、IP、ARP等）的报文格式</li><li>观察和理解网络协议的交互过程</li><li>培养网络故障诊断和分析能力</li></ol><p><strong>详细指导书请下载附件PDF查看。</strong></p>',
    'experiments/instructions/lab2-packet-analysis.pdf',
    (SELECT id FROM courses LIMIT 1),
    (SELECT id FROM users WHERE role = 'TEACHER' OR role = 'ADMIN' LIMIT 1),
    'INTERMEDIATE',
    'PUBLISHED',
    120,
    100,
    '2026-05-30 23:59:59',
    TRUE,
    '{"purpose":{"weight":10,"description":"实验目的理解"},"procedure":{"weight":20,"description":"实验步骤完整性"},"screenshots":{"weight":20,"description":"截图质量"},"analysis":{"weight":30,"description":"报文分析准确性"},"conclusion":{"weight":15,"description":"总结与思考"},"format":{"weight":5,"description":"报告格式规范"}}',
    '# 实验2：数据包分析实验报告\n\n## 基本信息\n- 姓名：\n- 学号：\n- 班级：\n- 实验日期：\n- 提交日期：\n\n## 一、实验目的\n（简要说明本次实验的目的和要学习的内容）\n\n## 二、实验环境\n- 操作系统：\n- Wireshark版本：\n- 网络环境：\n\n## 三、实验内容与步骤\n\n### 任务1：HTTP协议分析\n...',
    1,
    NOW(),
    NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM experiments WHERE id = 'exp-packet-analysis-001'
);
