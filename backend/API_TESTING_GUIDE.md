# API 测试指南

## 快速开始

### 1. 启动应用

```bash
cd backend
mvn spring-boot:run
```

应用将在 `http://localhost:8080` 启动。

### 2. 访问Swagger UI

打开浏览器访问：

```
http://localhost:8080/api/swagger-ui.html
```

## 使用Swagger UI测试

### 步骤1: 用户注册

1. 在Swagger UI中找到 **认证管理** 分组
2. 展开 `POST /api/v1/auth/register`
3. 点击 "Try it out"
4. 填写请求体：

```json
{
  "username": "testuser",
  "email": "testuser@example.com",
  "password": "Test123!",
  "role": "STUDENT",
  "firstName": "测试",
  "lastName": "用户"
}
```

5. 点击 "Execute"
6. 查看响应结果

### 步骤2: 用户登录

1. 展开 `POST /api/v1/auth/login`
2. 点击 "Try it out"
3. 填写请求体：

```json
{
  "username": "testuser",
  "password": "Test123!"
}
```

4. 点击 "Execute"
5. 复制响应中的 `token` 值

### 步骤3: 配置认证

1. 点击页面右上角的 "Authorize" 按钮
2. 在弹出框中输入：`Bearer YOUR_TOKEN_HERE`
3. 点击 "Authorize"
4. 点击 "Close"

现在你可以测试需要认证的接口了！

### 步骤4: 测试其他接口

尝试以下接口：

#### 获取当前用户信息
- `GET /api/v1/users/me`

#### 获取课程列表
- `GET /api/v1/courses`

#### 获取知识图谱
- `GET /api/v1/knowledge-graph/{courseId}`

## 使用cURL测试

### 完整测试流程

```bash
# 1. 用户注册
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "testuser@example.com",
    "password": "Test123!",
    "role": "STUDENT"
  }'

# 2. 用户登录（保存token）
TOKEN=$(curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test123!"
  }' | jq -r '.data.token')

echo "Token: $TOKEN"

# 3. 获取当前用户信息
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer $TOKEN"

# 4. 获取课程列表
curl -X GET http://localhost:8080/api/v1/courses \
  -H "Authorization: Bearer $TOKEN"

# 5. 获取课程详情
curl -X GET http://localhost:8080/api/v1/courses/{courseId} \
  -H "Authorization: Bearer $TOKEN"
```

## 使用Postman测试

### 导入API文档

1. 打开Postman
2. 点击 "Import"
3. 选择 "Link"
4. 输入: `http://localhost:8080/api/v3/api-docs`
5. 点击 "Continue" 和 "Import"

### 配置环境变量

1. 创建新环境 "Learning Platform Dev"
2. 添加变量：
   - `baseUrl`: `http://localhost:8080/api/v1`
   - `token`: (登录后填写)

### 创建认证请求

1. 创建 POST 请求到 `{{baseUrl}}/auth/login`
2. 在 Body 中选择 "raw" 和 "JSON"
3. 填写：

```json
{
  "username": "testuser",
  "password": "Test123!"
}
```

4. 在 Tests 标签中添加脚本自动保存token：

```javascript
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("token", jsonData.data.token);
}
```

5. 发送请求，token会自动保存到环境变量

### 使用Token

在其他请求的 Authorization 标签中：
1. 选择 "Bearer Token"
2. 输入: `{{token}}`

## 测试场景

### 场景1: 学生学习流程

```bash
# 1. 学生登录
TOKEN=$(curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "student001", "password": "Student123!"}' \
  | jq -r '.data.token')

# 2. 查看课程列表
curl -X GET http://localhost:8080/api/v1/courses \
  -H "Authorization: Bearer $TOKEN"

# 3. 查看知识图谱
curl -X GET http://localhost:8080/api/v1/knowledge-graph/course-1 \
  -H "Authorization: Bearer $TOKEN"

# 4. 学习章节内容
curl -X GET http://localhost:8080/api/v1/chapters/chapter-1 \
  -H "Authorization: Bearer $TOKEN"

# 5. 提交测验
curl -X POST http://localhost:8080/api/v1/quizzes/quiz-1/submit \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "answers": [
      {"questionId": "q1", "answer": "A"},
      {"questionId": "q2", "answer": "B"}
    ]
  }'

# 6. 查看学习进度
curl -X GET http://localhost:8080/api/v1/personalization/progress \
  -H "Authorization: Bearer $TOKEN"
```

### 场景2: 教师管理流程

```bash
# 1. 教师登录
TOKEN=$(curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "teacher001", "password": "Teacher123!"}' \
  | jq -r '.data.token')

# 2. 创建课程
curl -X POST http://localhost:8080/api/v1/courses \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "计算机网络基础",
    "description": "计算机网络基础课程",
    "moduleType": "COMPUTER_NETWORKS"
  }'

# 3. 创建实验任务
curl -X POST http://localhost:8080/api/v1/experiments \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "网络协议分析实验",
    "description": "使用Wireshark分析网络协议",
    "courseId": "course-1"
  }'

# 4. 查看班级统计
curl -X GET http://localhost:8080/api/v1/data-analysis/class-statistics \
  -H "Authorization: Bearer $TOKEN"

# 5. 查看学生提交
curl -X GET http://localhost:8080/api/v1/experiments/submissions \
  -H "Authorization: Bearer $TOKEN"

# 6. 复查AI评分
curl -X PUT http://localhost:8080/api/v1/ai-assessment/results/result-1/review \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "adjustedScore": 90,
    "teacherComment": "实验报告质量很高"
  }'
```

### 场景3: 限流测试

```bash
# 快速发送多个请求测试限流
for i in {1..105}; do
  echo "Request $i"
  curl -X GET http://localhost:8080/api/v1/courses \
    -H "Authorization: Bearer $TOKEN" \
    -w "\nStatus: %{http_code}\n"
  sleep 0.1
done
```

预期结果：
- 前100个请求返回200
- 第101个请求开始返回429（Too Many Requests）

## 性能测试

### 使用Apache Bench

```bash
# 测试登录接口性能
ab -n 1000 -c 10 -p login.json -T application/json \
  http://localhost:8080/api/v1/auth/login
```

其中 `login.json` 内容：

```json
{"username": "testuser", "password": "Test123!"}
```

### 使用wrk

```bash
# 测试课程列表接口
wrk -t4 -c100 -d30s \
  -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/api/v1/courses
```

## 常见测试问题

### Q: 401 Unauthorized

**原因**: Token无效或已过期

**解决**: 重新登录获取新token

### Q: 403 Forbidden

**原因**: 当前用户角色无权访问该接口

**解决**: 使用具有相应权限的账号登录

### Q: 429 Too Many Requests

**原因**: 触发限流

**解决**: 等待一段时间后重试，或查看响应头中的重试时间

### Q: 500 Internal Server Error

**原因**: 服务器内部错误

**解决**: 查看服务器日志，检查数据库连接等

## 自动化测试

### 使用Newman (Postman CLI)

```bash
# 安装Newman
npm install -g newman

# 导出Postman集合
# 在Postman中: Collections -> ... -> Export

# 运行测试
newman run learning-platform-api.postman_collection.json \
  -e learning-platform-dev.postman_environment.json
```

### 集成到CI/CD

```yaml
# .github/workflows/api-test.yml
name: API Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      
      - name: Start Application
        run: |
          cd backend
          mvn spring-boot:run &
          sleep 30
      
      - name: Run API Tests
        run: |
          newman run tests/api-tests.postman_collection.json
```

## 测试数据清理

测试完成后，可以清理测试数据：

```bash
# 删除测试用户（管理员权限）
curl -X DELETE http://localhost:8080/api/v1/users/testuser \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

## 下一步

- 查看 [API_DOCUMENTATION.md](./API_DOCUMENTATION.md) 了解完整API文档
- 访问 Swagger UI 进行交互式测试
- 使用Postman创建测试集合
- 编写自动化测试脚本
