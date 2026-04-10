# API 文档说明

## 概述

计算机网络与信息安全课程智能体平台提供完整的RESTful API，支持前端应用和第三方集成。

## 访问API文档

### Swagger UI (推荐)

启动应用后，访问以下地址查看交互式API文档：

```
http://localhost:8080/api/swagger-ui.html
```

Swagger UI提供：
- 📖 完整的API接口列表
- 🧪 在线测试功能
- 📝 请求/响应示例
- 🔐 JWT认证支持

### OpenAPI规范文档

获取OpenAPI 3.0规范的JSON格式文档：

```
http://localhost:8080/api/v3/api-docs
```

## API版本控制

所有API端点都包含版本前缀 `/api/v1/`，例如：

```
POST /api/v1/auth/login
GET /api/v1/courses
```

## 认证方式

### 获取Token

1. 调用登录接口获取JWT token：

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "student001",
    "password": "SecurePass123!"
  }'
```

2. 响应示例：

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "user": {
      "id": "uuid-123",
      "username": "student001",
      "role": "STUDENT"
    }
  }
}
```

### 使用Token

在后续请求中添加Authorization头：

```bash
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

## 统一响应格式

所有API响应遵循统一格式：

### 成功响应

```json
{
  "code": 200,
  "message": "success",
  "data": {
    // 实际数据
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 分页响应

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [
      // 数据列表
    ]
  },
  "pagination": {
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5,
    "first": true,
    "last": false
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 错误响应

```json
{
  "code": 400,
  "message": "请求参数错误",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

## 限流说明

API实现了基于令牌桶算法的限流机制：

### 限流配额

- **普通接口**: 100次/分钟
- **AI评测接口**: 10次/分钟（AI调用较慢）

### 响应头

每个响应包含限流信息：

```
X-Rate-Limit-Remaining: 95
```

### 限流触发

当超过限流配额时，返回429状态码：

```json
{
  "code": 429,
  "message": "请求过于频繁，请在60秒后重试",
  "timestamp": "2024-01-01T12:00:00"
}
```

响应头包含重试时间：

```
X-Rate-Limit-Retry-After-Seconds: 60
```

## 缓存策略

系统使用Redis实现多层缓存：

| 缓存类型 | 过期时间 | 说明 |
|---------|---------|------|
| 用户信息 | 1小时 | 用户基本信息 |
| 课程内容 | 2小时 | 课程和章节数据 |
| 知识图谱 | 4小时 | 知识图谱结构 |
| 学习进度 | 15分钟 | 用户学习进度 |
| 统计数据 | 5分钟 | 实时统计数据 |
| AI评测结果 | 24小时 | AI评测历史 |

## API分组

### 1. 认证管理 (`/api/v1/auth`)

- `POST /register` - 用户注册
- `POST /login` - 用户登录
- `GET /check-username` - 检查用户名可用性

### 2. 用户管理 (`/api/v1/users`)

- `GET /me` - 获取当前用户信息
- `GET /{userId}/profile` - 获取用户资料
- `PUT /{userId}/profile` - 更新用户资料
- `GET /` - 获取所有用户（管理员）
- `PUT /{userId}/role` - 分配用户角色（管理员）

### 3. 课程管理 (`/api/v1/courses`, `/api/v1/chapters`)

- `GET /courses` - 获取课程列表
- `GET /courses/{courseId}` - 获取课程详情
- `POST /courses` - 创建课程（教师）
- `GET /chapters/{chapterId}` - 获取章节详情

### 4. 知识图谱 (`/api/v1/knowledge-graph`)

- `GET /{courseId}` - 获取课程知识图谱
- `GET /nodes/{nodeId}` - 获取知识点详情
- `POST /learning-path` - 生成个性化学习路径

### 5. 实验管理 (`/api/v1/experiments`)

- `GET /` - 获取实验列表
- `GET /{experimentId}` - 获取实验详情
- `POST /{experimentId}/submissions` - 提交实验报告
- `GET /submissions/{submissionId}` - 获取提交详情

### 6. AI评测 (`/api/v1/ai-assessment`)

- `POST /assess` - 提交AI评测请求
- `GET /results/{assessmentId}` - 获取评测结果
- `PUT /results/{assessmentId}/review` - 教师复查评分

### 7. 个性化推荐 (`/api/v1/personalization`)

- `GET /recommendations` - 获取学习建议
- `GET /progress` - 获取学习进度
- `GET /achievements` - 获取成就徽章

### 8. 数据分析 (`/api/v1/data-analysis`)

- `GET /class-statistics` - 班级统计数据
- `GET /student-performance` - 学生表现分析
- `POST /export-report` - 导出学习报告

## 错误码说明

| 错误码 | 说明 | 处理建议 |
|-------|------|---------|
| 200 | 成功 | - |
| 400 | 请求参数错误 | 检查请求参数格式和必填项 |
| 401 | 未认证 | 需要登录或token已过期 |
| 403 | 无权限 | 当前用户角色无权访问该资源 |
| 404 | 资源不存在 | 检查资源ID是否正确 |
| 429 | 请求过于频繁 | 等待一段时间后重试 |
| 500 | 服务器错误 | 联系技术支持 |

## 测试账号

开发环境提供以下测试账号：

### 学生账号
- 用户名: `student001`
- 密码: `Student123!`
- 角色: STUDENT

### 教师账号
- 用户名: `teacher001`
- 密码: `Teacher123!`
- 角色: TEACHER

### 管理员账号
- 用户名: `admin`
- 密码: `Admin123!`
- 角色: ADMIN

## 开发工具推荐

### Postman

导入OpenAPI规范文档到Postman：

1. 打开Postman
2. 点击 Import
3. 输入URL: `http://localhost:8080/api/v3/api-docs`
4. 点击 Import

### cURL示例

```bash
# 用户注册
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "email": "newuser@example.com",
    "password": "SecurePass123!",
    "role": "STUDENT"
  }'

# 用户登录
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "student001",
    "password": "Student123!"
  }'

# 获取课程列表（需要认证）
curl -X GET http://localhost:8080/api/v1/courses \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## 常见问题

### Q: Token过期怎么办？

A: Token有效期为24小时。过期后需要重新登录获取新token。

### Q: 如何处理文件上传？

A: 使用 `multipart/form-data` 格式上传文件，最大支持10MB。

### Q: API支持跨域吗？

A: 是的，已配置CORS支持跨域请求。

### Q: 如何获取分页数据？

A: 使用 `page` 和 `size` 参数，例如：`/api/v1/courses?page=0&size=20`

## 技术支持

- 📧 邮箱: support@learning-platform.com
- 🌐 官网: https://learning-platform.com
- 📚 文档: https://docs.learning-platform.com

## 更新日志

### v1.0.0 (2024-01-01)

- ✨ 初始版本发布
- 🔐 JWT认证支持
- 📊 完整的RESTful API
- 🚀 限流和缓存机制
- 📖 Swagger文档集成
