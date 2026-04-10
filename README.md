# 计算机网络与信息安全课程智能体

一个面向本科生的在线学习平台，提供个性化、智能化的课程学习体验。

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2
- Spring Security + JWT
- Spring Data JPA (MySQL)
- Spring Data Neo4j (知识图谱)
- Spring Data Redis (缓存)

### 前端
- Vue 3
- Vite
- Pinia (状态管理)
- Element Plus (UI组件库)
- Axios (HTTP客户端)
- ECharts (数据可视化)
- Cytoscape.js (知识图谱可视化)

## 项目结构

```
├── backend/                 # Spring Boot后端
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/learning/platform/
│   │   │   │   ├── config/         # 配置类
│   │   │   │   ├── controller/     # 控制器
│   │   │   │   ├── entity/         # 实体类
│   │   │   │   ├── enums/          # 枚举类
│   │   │   │   ├── repository/     # 数据访问层
│   │   │   │   ├── service/        # 业务逻辑层
│   │   │   │   ├── security/       # 安全相关
│   │   │   │   ├── common/         # 公共类
│   │   │   │   └── exception/      # 异常处理
│   │   │   └── resources/
│   │   │       └── application.yml # 配置文件
│   │   └── test/                   # 测试代码
│   └── pom.xml
│
├── frontend/                # Vue 3前端
│   ├── src/
│   │   ├── views/          # 页面组件
│   │   ├── components/     # 公共组件
│   │   ├── stores/         # Pinia状态管理
│   │   ├── router/         # 路由配置
│   │   ├── utils/          # 工具函数
│   │   └── styles/         # 样式文件
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
│
└── README.md
```

## 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Neo4j 5.x
- Redis 7.x

## 快速开始

### 后端启动

```bash
cd backend
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 http://localhost:5173 启动

## API文档

启动后端服务后，访问 http://localhost:8080/api/swagger-ui.html 查看API文档

## 数据库配置

### MySQL
在 `application.yml` 中配置MySQL连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/learning_platform
    username: root
    password: your_password
```

### Neo4j
```yaml
spring:
  neo4j:
    uri: bolt://localhost:7687
    authentication:
      username: neo4j
      password: your_password
```

### Redis
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
```

## 许可证

MIT License
