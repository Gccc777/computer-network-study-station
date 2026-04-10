# 阶段测试 -> 教师看板 最小验收清单

## 0. 环境前置
- 后端服务可访问（默认 http://localhost:8080/api）
- MySQL 正常连接，且业务库可写
- 具备可用学生和教师账号（脚本可自动尝试注册）

## 1. 一键联调脚本执行
- 执行命令：
  - `powershell -ExecutionPolicy Bypass -File .\scripts\e2e-chapter-quiz-dashboard.ps1`
- 期望结果：
  - 输出包含 status = PASS
  - 输出包含 attemptId
  - afterAttemptCount > beforeAttemptCount 或 afterLatestSubmitAt 发生变化

## 2. 学生链路验收
- 学生端能成功拉取章节题目（非空）
- 学生端提交答案返回：
  - totalQuestions > 0
  - correctCount 在 [0, totalQuestions]
  - score 在 [0, 100]
  - attemptId 非空

## 3. 教师看板验收
- 教师端可访问章节看板接口：
  - GET /api/api/data-analysis/chapter-quiz-overview?courseId=...
- 指定章节（chapterId）存在统计记录
- 提交后可观测到：
  - attemptCount 增加
  - latestSubmitAt 更新为最新时间

## 4. 失败时快速定位
- 登录失败：优先检查 /api/auth/login 路径和账号密码
- 提交失败：检查 /api/api/v1/chapter-quizzes/submit 与 JWT 头
- 看板无更新：检查后端日志中 SUBMIT_QUIZ 行为写入与 chapter-quiz-overview 查询条件
- 路径404/500混淆：再次确认 context-path=/api 与控制器路径拼接后为 /api/api/...
