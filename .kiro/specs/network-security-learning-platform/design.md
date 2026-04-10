# 设计文档

## 概述

计算机网络与信息安全课程智能体是一个基于现代Web技术栈的在线学习平台，采用微服务架构设计，支持大规模并发用户访问。平台集成了知识图谱可视化、AI智能评测、个性化学习推荐等先进技术，为学生提供沉浸式的学习体验，为教师提供高效的教学管理工具。

核心设计理念：
- **学习者中心**: 以学生的学习体验为核心，提供个性化的学习路径
- **智能化驱动**: 利用AI技术实现智能评测和个性化推荐
- **可视化学习**: 通过知识图谱和数据可视化增强学习效果
- **模块化架构**: 采用微服务架构确保系统的可扩展性和维护性

## 架构

### 整体架构

```mermaid
graph TB
    subgraph "前端层"
        A[学生端Web应用] 
        B[教师端Web应用]
        C[管理员端Web应用]
    end
    
    subgraph "API网关层"
        D[API Gateway]
        E[身份认证服务]
        F[负载均衡器]
    end
    
    subgraph "业务服务层"
        G[用户管理服务]
        H[课程内容服务]
        I[知识图谱服务]
        J[实验管理服务]
        K[AI评测服务]
        L[个性化推荐服务]
        M[数据分析服务]
    end
    
    subgraph "数据层"
        N[用户数据库]
        O[课程内容数据库]
        P[知识图谱数据库]
        Q[学习行为数据库]
        R[文件存储系统]
    end
    
    subgraph "外部服务"
        S[大语言模型API]
        T[邮件服务]
        U[消息队列]
    end
    
    A --> D
    B --> D
    C --> D
    D --> E
    D --> F
    F --> G
    F --> H
    F --> I
    F --> J
    F --> K
    F --> L
    F --> M
    
    G --> N
    H --> O
    I --> P
    J --> O
    K --> S
    L --> Q
    M --> Q
    
    K --> U
    G --> T
```

### 技术栈选择

**主要开发语言**: Java (后端) + JavaScript (前端)

**前端技术栈:**
- **框架**: Vue 3 + JavaScript (可选择性使用TypeScript)
- **状态管理**: Pinia
- **UI组件库**: Element Plus
- **图表可视化**: ECharts
- **知识图谱可视化**: vis.js 或 Cytoscape.js
- **构建工具**: Vite
- **HTTP客户端**: Axios

**后端技术栈:**
- **框架**: Spring Boot 3.x
- **数据库访问**: Spring Data JPA + MyBatis
- **安全框架**: Spring Security + JWT
- **API文档**: SpringDoc OpenAPI (Swagger)
- **数据验证**: Hibernate Validator
- **AI集成**: 
  - **HTTP客户端**: OkHttp3 / RestTemplate
  - **JSON处理**: Jackson
  - **异步处理**: Spring Async / CompletableFuture

**数据存储:**
- **关系型数据库**: MySQL 8.0 (用户数据、课程内容)
- **图数据库**: Neo4j (知识图谱) - 使用Neo4j Java Driver
- **缓存**: Redis (使用Spring Data Redis)
- **文件存储**: 本地文件系统 或 阿里云OSS

**AI服务集成:**
- **大模型API**: 
  - 百度文心一言 (国内，稳定，有免费额度)
  - 阿里通义千问 (国内，性价比高)
  - 智谱AI GLM (国内，适合教育场景)
  - OpenAI GPT (国外，需要代理)
- **HTTP客户端**: OkHttp3 进行API调用
- **异步处理**: 使用Spring的@Async注解处理AI评测
- **JSON处理**: Jackson进行请求响应序列化

#### AI集成实现示例

```java
@Service
public class BaiduAIService implements AIService {
    
    @Value("${baidu.ai.api-key}")
    private String apiKey;
    
    @Value("${baidu.ai.secret-key}")
    private String secretKey;
    
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    // 获取访问令牌
    private String getAccessToken() {
        String tokenUrl = "https://aip.baidubce.com/oauth/2.0/token";
        
        RequestBody formBody = new FormBody.Builder()
            .add("grant_type", "client_credentials")
            .add("client_id", apiKey)
            .add("client_secret", secretKey)
            .build();
            
        Request request = new Request.Builder()
            .url(tokenUrl)
            .post(formBody)
            .build();
            
        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body().string();
            JsonNode jsonNode = objectMapper.readTree(responseBody);
            return jsonNode.get("access_token").asText();
        } catch (Exception e) {
            throw new AIServiceException("获取访问令牌失败", e);
        }
    }
    
    // 评测实验报告
    @Override
    public AssessmentResult assessReport(String reportContent, AssessmentRubric rubric) {
        String accessToken = getAccessToken();
        String apiUrl = "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions?access_token=" + accessToken;
        
        // 构建评测提示词
        String prompt = buildAssessmentPrompt(reportContent, rubric);
        
        // 构建请求体
        Map<String, Object> requestBody = Map.of(
            "messages", List.of(
                Map.of("role", "user", "content", prompt)
            ),
            "temperature", 0.3,
            "max_output_tokens", 1000
        );
        
        RequestBody body = RequestBody.create(
            objectMapper.writeValueAsString(requestBody),
            MediaType.get("application/json")
        );
        
        Request request = new Request.Builder()
            .url(apiUrl)
            .post(body)
            .build();
            
        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body().string();
            return parseAssessmentResponse(responseBody);
        } catch (Exception e) {
            throw new AIServiceException("AI评测失败", e);
        }
    }
    
    private String buildAssessmentPrompt(String reportContent, AssessmentRubric rubric) {
        return String.format("""
            请作为计算机网络与信息安全课程的专业教师，评估以下实验报告。
            
            评分标准：
            - 实验目的理解 (%d分)
            - 实验步骤完整性 (%d分)  
            - 结果分析准确性 (%d分)
            - 总结与思考 (%d分)
            
            实验报告内容：
            %s
            
            请按以下JSON格式返回评估结果：
            {
                "score": 总分(0-100),
                "feedback": "整体评价",
                "suggestions": ["改进建议1", "改进建议2"],
                "rubricScores": {
                    "purpose": 实验目的得分,
                    "procedure": 实验步骤得分,
                    "analysis": 结果分析得分,
                    "conclusion": 总结思考得分
                }
            }
            """, 
            rubric.getPurposeWeight(),
            rubric.getProcedureWeight(),
            rubric.getAnalysisWeight(),
            rubric.getConclusionWeight(),
            reportContent
        );
    }
}
```

**基础设施:**
- **应用服务器**: 内置Tomcat (Spring Boot)
- **构建工具**: Maven
- **开发工具**: IntelliJ IDEA
- **版本控制**: Git

**数据存储:**
- **关系型数据库**: PostgreSQL (用户数据、课程内容)
- **图数据库**: Neo4j (知识图谱)
- **时序数据库**: InfluxDB (学习行为数据)
- **文件存储**: MinIO (实验报告、多媒体文件)
- **缓存**: Redis

**基础设施:**
- **容器化**: Docker + Docker Compose
- **API网关**: Kong
- **消息队列**: RabbitMQ
- **监控**: Prometheus + Grafana
- **日志**: ELK Stack

## 组件和接口

#### 后端服务架构 (Spring Boot)

```java
// 用户管理服务
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    // 用户注册
    public User registerUser(UserRegistrationDto userData) {
        // 验证用户数据
        validateUserData(userData);
        
        // 创建用户实体
        User user = new User();
        user.setUsername(userData.getUsername());
        user.setEmail(userData.getEmail());
        user.setPasswordHash(passwordEncoder.encode(userData.getPassword()));
        user.setRole(userData.getRole());
        
        return userRepository.save(user);
    }
    
    // 用户认证
    public AuthToken authenticateUser(LoginCredentials credentials) {
        User user = userRepository.findByUsername(credentials.getUsername())
            .orElseThrow(() -> new AuthenticationException("用户不存在"));
            
        if (!passwordEncoder.matches(credentials.getPassword(), user.getPasswordHash())) {
            throw new AuthenticationException("密码错误");
        }
        
        return jwtTokenProvider.generateToken(user);
    }
}

// AI评测服务
@Service
public class AIAssessmentService {
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${ai.api.url}")
    private String aiApiUrl;
    
    @Value("${ai.api.key}")
    private String aiApiKey;
    
    // 实验报告评测
    @Async
    public CompletableFuture<AssessmentResult> assessExperimentReport(
            String reportContent, AssessmentRubric rubric) {
        
        // 构建AI API请求
        AIAssessmentRequest request = AIAssessmentRequest.builder()
            .content(reportContent)
            .rubric(rubric)
            .build();
            
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiApiKey);
        
        HttpEntity<AIAssessmentRequest> entity = new HttpEntity<>(request, headers);
        
        try {
            // 调用AI API
            ResponseEntity<AIAssessmentResponse> response = restTemplate.postForEntity(
                aiApiUrl + "/assess", entity, AIAssessmentResponse.class);
                
            // 转换为评测结果
            AssessmentResult result = convertToAssessmentResult(response.getBody());
            
            return CompletableFuture.completedFuture(result);
            
        } catch (Exception e) {
            log.error("AI评测失败", e);
            // 返回降级评测结果
            return CompletableFuture.completedFuture(createFallbackAssessment());
        }
    }
}

// 知识图谱服务
@Service
public class KnowledgeGraphService {
    
    @Autowired
    private Neo4jTemplate neo4jTemplate;
    
    // 获取知识图谱
    public KnowledgeGraph getKnowledgeGraph(String courseId) {
        String cypher = """
            MATCH (n:KnowledgeNode {courseId: $courseId})
            OPTIONAL MATCH (n)-[r]->(m:KnowledgeNode {courseId: $courseId})
            RETURN n, r, m
            """;
            
        Map<String, Object> params = Map.of("courseId", courseId);
        
        return neo4jTemplate.findAll(cypher, params, KnowledgeGraph.class);
    }
    
    // 生成个性化学习路径
    public PersonalizedLearningPath generatePersonalizedPath(
            String userId, List<String> targetNodes) {
        
        // 获取用户学习进度
        UserLearningProgress progress = getUserProgress(userId);
        
        // 使用图算法计算最优路径
        String cypher = """
            MATCH path = shortestPath((start:KnowledgeNode)-[:PREREQUISITE*]->(end:KnowledgeNode))
            WHERE start.id IN $completedNodes AND end.id IN $targetNodes
            RETURN path
            """;
            
        // 执行查询并返回路径
        return executePathQuery(cypher, progress.getCompletedNodes(), targetNodes);
    }
}
```

#### 前端组件架构 (Vue 3)

```javascript
// 用户管理组合式函数
export function useUserManagement() {
  const user = ref(null)
  const isAuthenticated = ref(false)
  const userPermissions = ref([])
  
  // 登录方法
  const login = async (credentials) => {
    try {
      const response = await axios.post('/api/auth/login', credentials)
      const { token, user: userData } = response.data
      
      // 存储token
      localStorage.setItem('authToken', token)
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
      
      // 更新用户状态
      user.value = userData
      isAuthenticated.value = true
      userPermissions.value = userData.permissions
      
    } catch (error) {
      throw new Error('登录失败: ' + error.response.data.message)
    }
  }
  
  // 权限检查
  const hasPermission = (resource, action) => {
    return userPermissions.value.some(permission => 
      permission.resource === resource && permission.action === action
    )
  }
  
  return {
    user: readonly(user),
    isAuthenticated: readonly(isAuthenticated),
    userPermissions: readonly(userPermissions),
    login,
    hasPermission
  }
}

// 知识图谱组合式函数
export function useKnowledgeGraph() {
  const knowledgeGraph = ref(null)
  const selectedNode = ref(null)
  const learningPath = ref(null)
  
  // 加载知识图谱
  const loadKnowledgeGraph = async (courseId) => {
    try {
      const response = await axios.get(`/api/knowledge-graph/${courseId}`)
      knowledgeGraph.value = response.data
    } catch (error) {
      console.error('加载知识图谱失败:', error)
    }
  }
  
  // 选择节点
  const selectNode = async (nodeId) => {
    try {
      const response = await axios.get(`/api/knowledge-graph/nodes/${nodeId}`)
      selectedNode.value = response.data
    } catch (error) {
      console.error('获取节点详情失败:', error)
    }
  }
  
  return {
    knowledgeGraph: readonly(knowledgeGraph),
    selectedNode: readonly(selectedNode),
    learningPath: readonly(learningPath),
    loadKnowledgeGraph,
    selectNode
  }
}
```

#### 1. 用户管理服务 (User Management Service)

```typescript
interface UserService {
  // 用户注册和认证
  registerUser(userData: UserRegistrationData): Promise<User>
  authenticateUser(credentials: LoginCredentials): Promise<AuthToken>
  
  // 用户信息管理
  getUserProfile(userId: string): Promise<UserProfile>
  updateUserProfile(userId: string, updates: UserProfileUpdate): Promise<UserProfile>
  
  // 权限管理
  assignRole(userId: string, role: UserRole): Promise<void>
  checkPermission(userId: string, resource: string, action: string): Promise<boolean>
  
  // 用户行为日志
  logUserActivity(userId: string, activity: UserActivity): Promise<void>
  getUserActivityHistory(userId: string, timeRange: TimeRange): Promise<UserActivity[]>
}
```

#### 2. 知识图谱服务 (Knowledge Graph Service)

```typescript
interface KnowledgeGraphService {
  // 知识图谱构建
  createKnowledgeNode(nodeData: KnowledgeNodeData): Promise<KnowledgeNode>
  createRelationship(fromNodeId: string, toNodeId: string, relationshipType: string): Promise<Relationship>
  
  // 图谱查询
  getKnowledgeGraph(courseId: string): Promise<KnowledgeGraph>
  getNodeDetails(nodeId: string): Promise<KnowledgeNodeDetails>
  findLearningPath(startNodeId: string, endNodeId: string): Promise<LearningPath>
  
  // 个性化路径生成
  generatePersonalizedPath(userId: string, targetNodes: string[]): Promise<PersonalizedLearningPath>
  updateNodeProgress(userId: string, nodeId: string, progress: number): Promise<void>
}
```

#### 3. AI评测服务 (AI Assessment Service)

```typescript
interface AIAssessmentService {
  // 实验报告评测
  assessExperimentReport(reportContent: string, rubric: AssessmentRubric): Promise<AssessmentResult>
  
  // 答题评测
  assessAnswer(question: Question, answer: string): Promise<AnswerAssessment>
  
  // 批量评测
  batchAssessment(submissions: Submission[]): Promise<AssessmentResult[]>
  
  // 评测标准管理
  createRubric(rubricData: RubricData): Promise<AssessmentRubric>
  updateRubric(rubricId: string, updates: RubricUpdate): Promise<AssessmentRubric>
}
```

#### 4. 个性化推荐服务 (Personalization Service)

```typescript
interface PersonalizationService {
  // 学习数据分析
  analyzeUserLearningData(userId: string): Promise<LearningAnalysis>
  
  // 薄弱点识别
  identifyWeakPoints(userId: string): Promise<WeakPoint[]>
  
  // 学习建议生成
  generateLearningRecommendations(userId: string): Promise<LearningRecommendation[]>
  
  // 学习进度可视化
  generateProgressVisualization(userId: string): Promise<ProgressVisualization>
  
  // 激励系统
  checkAchievements(userId: string): Promise<Achievement[]>
  awardBadge(userId: string, badgeId: string): Promise<void>
}
```

### API接口设计

#### RESTful API 端点

```yaml
# 用户管理
POST /api/v1/auth/register
POST /api/v1/auth/login
GET /api/v1/users/{userId}/profile
PUT /api/v1/users/{userId}/profile

# 课程内容
GET /api/v1/courses
GET /api/v1/courses/{courseId}/chapters
GET /api/v1/chapters/{chapterId}/content
POST /api/v1/chapters/{chapterId}/discussions

# 知识图谱
GET /api/v1/knowledge-graph/{courseId}
GET /api/v1/knowledge-graph/nodes/{nodeId}
POST /api/v1/knowledge-graph/learning-path

# 实验管理
GET /api/v1/experiments/{courseId}
POST /api/v1/experiments/{experimentId}/submissions
GET /api/v1/experiments/submissions/{submissionId}/assessment

# 个性化推荐
GET /api/v1/users/{userId}/recommendations
GET /api/v1/users/{userId}/progress
GET /api/v1/users/{userId}/achievements
```

## 数据模型

### 核心数据实体 (Java)

#### 用户模型

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(unique = true, nullable = false, length = 50)
    private String username;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;
    
    @Embedded
    private UserProfile profile;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // getters and setters...
}

@Embeddable
public class UserProfile {
    @Column(name = "first_name")
    private String firstName;
    
    @Column(name = "last_name")
    private String lastName;
    
    private String avatar;
    
    @Column(name = "student_id")
    private String studentId;
    
    private String major;
    
    private Integer grade;
    
    // getters and setters...
}

public enum UserRole {
    STUDENT, TEACHER, ADMIN
}
```

#### 知识图谱模型

```java
@Node("KnowledgeNode")
public class KnowledgeNode {
    @Id
    @GeneratedValue
    private Long id;
    
    private String nodeId;
    private String title;
    private String description;
    
    @Enumerated(EnumType.STRING)
    private NodeType nodeType;
    
    private String courseId;
    
    @Enumerated(EnumType.STRING)
    private DifficultyLevel difficulty;
    
    private Integer estimatedTime;
    
    @Relationship(type = "PREREQUISITE", direction = Relationship.Direction.OUTGOING)
    private Set<KnowledgeNode> prerequisites = new HashSet<>();
    
    @Relationship(type = "RELATED", direction = Relationship.Direction.UNDIRECTED)
    private Set<KnowledgeNode> relatedNodes = new HashSet<>();
    
    // getters and setters...
}

public enum NodeType {
    CONCEPT, SKILL, TOPIC, CHAPTER
}

public enum DifficultyLevel {
    BEGINNER, INTERMEDIATE, ADVANCED
}
```

#### 学习数据模型

```java
@Entity
@Table(name = "learning_progress")
public class LearningProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "node_id", nullable = false)
    private String nodeId;
    
    @Column(nullable = false)
    private Integer progress; // 0-100
    
    @Column(name = "time_spent")
    private Integer timeSpent; // 分钟
    
    @Column(name = "last_accessed")
    private LocalDateTime lastAccessed;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "completion_status")
    private CompletionStatus completionStatus;
    
    // getters and setters...
}

@Entity
@Table(name = "learning_behaviors")
public class LearningBehavior {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "session_id")
    private String sessionId;
    
    @Enumerated(EnumType.STRING)
    private ActionType action;
    
    @Column(name = "resource_id")
    private String resourceId;
    
    private LocalDateTime timestamp;
    
    private Integer duration;
    
    @Column(columnDefinition = "JSON")
    private String metadata;
    
    // getters and setters...
}

public enum ActionType {
    VIEW_CONTENT, COMPLETE_QUIZ, SUBMIT_EXPERIMENT, ASK_QUESTION, BOOKMARK
}

public enum CompletionStatus {
    NOT_STARTED, IN_PROGRESS, COMPLETED
}
```

### 数据库设计

#### PostgreSQL 表结构

```sql
-- 用户表
CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  username VARCHAR(50) UNIQUE NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  profile JSONB,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 课程表
CREATE TABLE courses (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  title VARCHAR(255) NOT NULL,
  description TEXT,
  instructor_id UUID REFERENCES users(id),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 章节表
CREATE TABLE chapters (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  course_id UUID REFERENCES courses(id),
  title VARCHAR(255) NOT NULL,
  content JSONB,
  order_index INTEGER,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### Neo4j 图数据库结构

```cypher
// 知识节点
CREATE (n:KnowledgeNode {
  id: $nodeId,
  title: $title,
  description: $description,
  nodeType: $nodeType,
  courseId: $courseId,
  difficulty: $difficulty,
  estimatedTime: $estimatedTime
})

// 关系定义
CREATE (a:KnowledgeNode)-[:PREREQUISITE {weight: $weight}]->(b:KnowledgeNode)
CREATE (a:KnowledgeNode)-[:RELATED {weight: $weight}]->(b:KnowledgeNode)
CREATE (a:KnowledgeNode)-[:PART_OF]->(b:KnowledgeNode)
```

## 正确性属性

*属性是一个特征或行为，应该在系统的所有有效执行中保持为真——本质上是关于系统应该做什么的正式陈述。属性作为人类可读规范和机器可验证正确性保证之间的桥梁。*

### 将EARS转换为属性

基于预工作分析，我将验收标准转换为可测试的属性：

**属性 1: 用户注册完整性**
*对于任何*有效的用户注册数据，提交注册后系统应该创建用户账户并验证所有必需信息的完整性
**验证: 需求 1.1**

**属性 2: 用户认证和权限分配**
*对于任何*有效的用户凭据，登录成功后系统应该根据用户角色分配相应的访问权限
**验证: 需求 1.2, 1.4**

**属性 3: 用户信息更新和日志记录**
*对于任何*用户信息更新操作，系统应该成功更新用户资料并在日志中记录变更详情
**验证: 需求 1.3, 1.5**

**属性 4: 知识图谱交互完整性**
*对于任何*知识图谱访问和节点点击操作，系统应该显示正确的分层结构和节点详细信息
**验证: 需求 2.1, 2.2**

**属性 5: 个性化学习路径生成**
*对于任何*学生的学习数据，系统分析后应该生成符合学生学习状态的个性化学习路径推荐
**验证: 需求 2.3**

**属性 6: 知识图谱同步更新**
*对于任何*课程大纲更新操作，知识图谱结构应该同步反映这些变更
**验证: 需求 2.5**

**属性 7: 章节内容展示完整性**
*对于任何*章节选择操作，系统应该展示包含PPT、图片和公式在内的完整富媒体内容
**验证: 需求 3.1**

**属性 8: 测验完整流程**
*对于任何*章节学习完成后，系统应该提供测验并能自动批改答案显示正确结果
**验证: 需求 3.2, 3.3**

**属性 9: 错题收藏功能**
*对于任何*学生答错的题目，系统应该支持将其收藏到个人错题本中
**验证: 需求 3.4**

**属性 10: 讨论区创建**
*对于任何*学生在章节内的提问，系统应该创建相应的讨论区供师生互动
**验证: 需求 3.5**

**属性 11: 实验任务创建完整性**
*对于任何*教师创建的实验任务，系统应该提供完整的实验指导书和详细说明
**验证: 需求 4.1**

**属性 12: 实验报告提交支持**
*对于任何*学生完成的实验，系统应该支持富文本格式的实验报告提交
**验证: 需求 4.2**

**属性 13: AI评分完整流程**
*对于任何*提交的实验报告，系统应该调用AI进行自动评分并生成详细的改进建议
**验证: 需求 4.3, 4.4, 5.1, 5.2, 5.3**

**属性 14: 教师复查和调整权限**
*对于任何*AI评分结果，教师应该能够查看评分过程并进行人工调整
**验证: 需求 4.5, 5.4**

**属性 15: 评分标准自定义**
*对于任何*教师用户，系统应该支持自定义评分标准和权重配置
**验证: 需求 5.5**

**属性 16: 学习数据采集和分析**
*对于任何*学生的学习活动，系统应该采集行为数据并分析识别薄弱知识点
**验证: 需求 6.1, 6.2**

**属性 17: 个性化学习建议生成**
*对于任何*学习数据分析结果，系统应该推荐针对薄弱点的知识点补强列表
**验证: 需求 6.3**

**属性 18: 学习进度可视化**
*对于任何*学生的学习进度查询，系统应该提供知识点雷达图和进度仪表板
**验证: 需求 6.4**

**属性 19: 激励系统触发**
*对于任何*学生达成的学习目标，系统应该解锁相应的奖励和徽章
**验证: 需求 6.5**

**属性 20: 班级数据统计展示**
*对于任何*教师的班级数据查询，系统应该显示整体学习进度统计和知识点掌握度分布
**验证: 需求 7.1, 7.2**

**属性 21: 问题学生识别**
*对于任何*班级学习数据分析，系统应该标记学习进度落后的学生
**验证: 需求 7.3**

**属性 22: 学习报告导出和筛选**
*对于任何*教师的数据需求，系统应该提供可导出的学习报告并支持多维度数据筛选
**验证: 需求 7.4, 7.5**

**属性 23: RESTful API规范性**
*对于任何*前端API调用，系统应该提供符合RESTful规范的接口响应
**验证: 需求 8.5**

## 错误处理

### 错误处理策略

#### 1. 分层错误处理

```typescript
// 应用层错误
class ApplicationError extends Error {
  constructor(
    message: string,
    public code: string,
    public statusCode: number = 500
  ) {
    super(message)
    this.name = 'ApplicationError'
  }
}

// 业务逻辑错误
class BusinessLogicError extends ApplicationError {
  constructor(message: string, code: string) {
    super(message, code, 400)
    this.name = 'BusinessLogicError'
  }
}

// 验证错误
class ValidationError extends ApplicationError {
  constructor(message: string, public field: string) {
    super(message, 'VALIDATION_ERROR', 400)
    this.name = 'ValidationError'
  }
}

// 认证错误
class AuthenticationError extends ApplicationError {
  constructor(message: string = 'Authentication failed') {
    super(message, 'AUTH_ERROR', 401)
    this.name = 'AuthenticationError'
  }
}

// 授权错误
class AuthorizationError extends ApplicationError {
  constructor(message: string = 'Access denied') {
    super(message, 'AUTHORIZATION_ERROR', 403)
    this.name = 'AuthorizationError'
  }
}
```

#### 2. AI服务错误处理

```typescript
interface AIServiceErrorHandler {
  // AI服务不可用时的降级策略
  handleAIServiceUnavailable(submission: Submission): Promise<FallbackAssessment>
  
  // AI评分结果异常时的处理
  validateAIAssessment(assessment: AssessmentResult): Promise<ValidationResult>
  
  // 重试机制
  retryAIAssessment(submission: Submission, maxRetries: number): Promise<AssessmentResult>
}
```

#### 3. 数据一致性错误处理

```typescript
interface DataConsistencyHandler {
  // 知识图谱同步失败处理
  handleGraphSyncFailure(courseId: string, changes: CourseChange[]): Promise<void>
  
  // 学习进度数据不一致处理
  reconcileProgressData(userId: string): Promise<ProgressReconciliation>
  
  // 缓存失效处理
  handleCacheInvalidation(cacheKey: string): Promise<void>
}
```

### 错误监控和日志

```typescript
interface ErrorMonitoring {
  // 错误日志记录
  logError(error: Error, context: ErrorContext): Promise<void>
  
  // 错误指标收集
  collectErrorMetrics(error: Error): Promise<void>
  
  // 错误告警
  triggerAlert(error: Error, severity: AlertSeverity): Promise<void>
}

interface ErrorContext {
  userId?: string
  requestId: string
  endpoint: string
  timestamp: Date
  userAgent?: string
  additionalData?: Record<string, any>
}
```

## 测试策略

### 双重测试方法

我们的测试策略采用**单元测试**和**基于属性的测试**相结合的方法：

- **单元测试**: 验证特定示例、边界情况和错误条件
- **基于属性的测试**: 验证所有输入范围内的通用属性
- 两者互补，确保全面覆盖

### 单元测试平衡

单元测试专注于：
- 演示正确行为的具体示例
- 组件间的集成点
- 边界情况和错误条件

基于属性的测试专注于：
- 对所有输入都成立的通用属性
- 通过随机化实现全面的输入覆盖

### 基于属性的测试配置

**测试框架选择**: fast-check (JavaScript/TypeScript的属性测试库)

**配置要求**:
- 每个属性测试最少100次迭代（由于随机化）
- 每个属性测试必须引用其设计文档属性
- 标签格式: **Feature: network-security-learning-platform, Property {number}: {property_text}**

### 测试实现示例

#### 单元测试示例 (Java + JUnit 5)

```java
// 用户注册单元测试
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private UserService userService;
    
    @Test
    @DisplayName("应该使用有效注册数据创建用户账户")
    void shouldCreateUserAccountWithValidRegistrationData() {
        // Given
        UserRegistrationDto userData = UserRegistrationDto.builder()
            .username("testuser")
            .email("test@example.com")
            .password("securePassword123")
            .role(UserRole.STUDENT)
            .build();
            
        User expectedUser = new User();
        expectedUser.setId("user-123");
        expectedUser.setUsername(userData.getUsername());
        expectedUser.setEmail(userData.getEmail());
        expectedUser.setRole(userData.getRole());
        
        when(passwordEncoder.encode(userData.getPassword()))
            .thenReturn("hashedPassword");
        when(userRepository.save(any(User.class)))
            .thenReturn(expectedUser);
        
        // When
        User actualUser = userService.registerUser(userData);
        
        // Then
        assertThat(actualUser.getUsername()).isEqualTo(userData.getUsername());
        assertThat(actualUser.getEmail()).isEqualTo(userData.getEmail());
        assertThat(actualUser.getRole()).isEqualTo(userData.getRole());
        assertThat(actualUser.getId()).isNotNull();
        
        verify(passwordEncoder).encode(userData.getPassword());
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    @DisplayName("应该拒绝无效邮箱的注册")
    void shouldRejectRegistrationWithInvalidEmail() {
        // Given
        UserRegistrationDto userData = UserRegistrationDto.builder()
            .username("testuser")
            .email("invalid-email")
            .password("securePassword123")
            .role(UserRole.STUDENT)
            .build();
        
        // When & Then
        assertThatThrownBy(() -> userService.registerUser(userData))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("邮箱格式无效");
    }
}

// AI评测服务测试
@ExtendWith(MockitoExtension.class)
class AIAssessmentServiceTest {
    
    @Mock
    private RestTemplate restTemplate;
    
    @InjectMocks
    private AIAssessmentService aiAssessmentService;
    
    @Test
    @DisplayName("应该成功评测实验报告")
    void shouldSuccessfullyAssessExperimentReport() throws Exception {
        // Given
        String reportContent = "这是一个实验报告内容...";
        AssessmentRubric rubric = new AssessmentRubric();
        
        AIAssessmentResponse mockResponse = AIAssessmentResponse.builder()
            .score(85)
            .feedback("报告结构清晰，分析深入")
            .suggestions(List.of("可以增加更多实验数据", "结论部分可以更详细"))
            .build();
            
        when(restTemplate.postForEntity(anyString(), any(), eq(AIAssessmentResponse.class)))
            .thenReturn(ResponseEntity.ok(mockResponse));
        
        // When
        CompletableFuture<AssessmentResult> future = 
            aiAssessmentService.assessExperimentReport(reportContent, rubric);
        AssessmentResult result = future.get();
        
        // Then
        assertThat(result.getScore()).isEqualTo(85);
        assertThat(result.getFeedback()).isEqualTo("报告结构清晰，分析深入");
        assertThat(result.getSuggestions()).hasSize(2);
    }
}
```

#### 基于属性的测试示例 (Java + jqwik)

```java
// 属性测试：用户注册完整性
class UserRegistrationPropertyTest {
    
    @Property
    @Label("属性 1: 用户注册完整性")
    // Feature: network-security-learning-platform, Property 1: 用户注册完整性
    void userRegistrationIntegrity(
            @ForAll @StringLength(min = 3, max = 50) String username,
            @ForAll @Email String email,
            @ForAll @StringLength(min = 8, max = 128) String password,
            @ForAll UserRole role) {
        
        // Given
        UserRegistrationDto userData = UserRegistrationDto.builder()
            .username(username)
            .email(email)
            .password(password)
            .role(role)
            .build();
        
        // When
        User user = userService.registerUser(userData);
        
        // Then
        assertThat(user.getId()).isNotNull();
        assertThat(user.getUsername()).isEqualTo(username);
        assertThat(user.getEmail()).isEqualTo(email);
        assertThat(user.getRole()).isEqualTo(role);
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getPasswordHash()).isNotNull();
        assertThat(user.getPasswordHash()).isNotEqualTo(password); // 密码应该被哈希
    }
    
    @Property
    @Label("属性 13: AI评分完整流程")
    // Feature: network-security-learning-platform, Property 13: AI评分完整流程
    void aiAssessmentCompleteWorkflow(
            @ForAll @StringLength(min = 100, max = 5000) String reportContent,
            @ForAll @AlphaChars @StringLength(36) String experimentId,
            @ForAll @AlphaChars @StringLength(36) String studentId) throws Exception {
        
        // Given
        ExperimentReportDto reportData = ExperimentReportDto.builder()
            .content(reportContent)
            .experimentId(experimentId)
            .studentId(studentId)
            .build();
        
        // When
        ExperimentSubmission submission = experimentService.submitReport(reportData);
        
        // Then
        assertThat(submission.getAssessmentStatus()).isEqualTo(AssessmentStatus.PENDING);
        
        // 等待AI评分完成
        AssessmentResult assessment = waitForAssessment(submission.getId());
        
        // 验证评分结果
        assertThat(assessment.getScore()).isBetween(0, 100);
        assertThat(assessment.getFeedback()).isNotNull();
        assertThat(assessment.getSuggestions()).isNotEmpty();
        assertThat(assessment.getAssessmentTime()).isNotNull();
    }
}
```

#### 集成测试示例 (Spring Boot Test)

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(locations = "classpath:application-test.properties")
class LearningPlatformIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private UserRepository userRepository;
    
    @Test
    @DisplayName("完整学习流程集成测试")
    void completelearningWorkflowIntegrationTest() {
        // 1. 用户注册和登录
        UserRegistrationDto registrationData = createTestUserRegistration();
        ResponseEntity<User> registrationResponse = restTemplate.postForEntity(
            "/api/auth/register", registrationData, User.class);
        assertThat(registrationResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        
        LoginCredentials credentials = new LoginCredentials(
            registrationData.getUsername(), registrationData.getPassword());
        ResponseEntity<AuthToken> loginResponse = restTemplate.postForEntity(
            "/api/auth/login", credentials, AuthToken.class);
        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        
        String authToken = loginResponse.getBody().getToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(authToken);
        
        // 2. 访问知识图谱
        ResponseEntity<KnowledgeGraph> graphResponse = restTemplate.exchange(
            "/api/knowledge-graph/course1", HttpMethod.GET, 
            new HttpEntity<>(headers), KnowledgeGraph.class);
        assertThat(graphResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        
        // 3. 选择章节学习
        ResponseEntity<ChapterContent> chapterResponse = restTemplate.exchange(
            "/api/chapters/chapter1/content", HttpMethod.GET,
            new HttpEntity<>(headers), ChapterContent.class);
        assertThat(chapterResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        
        // 4. 完成测验
        QuizSubmission quizData = new QuizSubmission(List.of("A", "B", "C"));
        ResponseEntity<QuizResult> quizResponse = restTemplate.exchange(
            "/api/chapters/chapter1/quiz", HttpMethod.POST,
            new HttpEntity<>(quizData, headers), QuizResult.class);
        assertThat(quizResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        
        // 5. 验证学习进度更新
        ResponseEntity<UserProgress> progressResponse = restTemplate.exchange(
            "/api/users/" + registrationResponse.getBody().getId() + "/progress",
            HttpMethod.GET, new HttpEntity<>(headers), UserProgress.class);
        assertThat(progressResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(progressResponse.getBody().getCompletedChapters()).contains("chapter1");
    }
}
```

#### 基于属性的测试示例

```typescript
import fc from 'fast-check'

// 属性测试：用户注册完整性
describe('Property Tests - User Management', () => {
  it('Property 1: User registration integrity', async () => {
    // Feature: network-security-learning-platform, Property 1: 用户注册完整性
    
    await fc.assert(fc.asyncProperty(
      fc.record({
        username: fc.string({ minLength: 3, maxLength: 50 }),
        email: fc.emailAddress(),
        password: fc.string({ minLength: 8, maxLength: 128 }),
        role: fc.constantFrom(UserRole.STUDENT, UserRole.TEACHER)
      }),
      async (userData) => {
        const user = await userService.registerUser(userData)
        
        // 验证用户账户创建
        expect(user.id).toBeDefined()
        expect(user.username).toBe(userData.username)
        expect(user.email).toBe(userData.email)
        expect(user.role).toBe(userData.role)
        
        // 验证信息完整性
        expect(user.createdAt).toBeInstanceOf(Date)
        expect(user.passwordHash).toBeDefined()
        expect(user.passwordHash).not.toBe(userData.password) // 密码应该被哈希
      }
    ), { numRuns: 100 })
  })
  
  it('Property 13: AI assessment complete workflow', async () => {
    // Feature: network-security-learning-platform, Property 13: AI评分完整流程
    
    await fc.assert(fc.asyncProperty(
      fc.record({
        content: fc.string({ minLength: 100, maxLength: 5000 }),
        experimentId: fc.uuid(),
        studentId: fc.uuid()
      }),
      async (reportData) => {
        const submission = await experimentService.submitReport(reportData)
        
        // 验证AI评分被触发
        expect(submission.assessmentStatus).toBe('PENDING')
        
        // 等待AI评分完成
        const assessment = await waitForAssessment(submission.id)
        
        // 验证评分结果
        expect(assessment.score).toBeGreaterThanOrEqual(0)
        expect(assessment.score).toBeLessThanOrEqual(100)
        expect(assessment.feedback).toBeDefined()
        expect(assessment.suggestions).toBeInstanceOf(Array)
        expect(assessment.suggestions.length).toBeGreaterThan(0)
      }
    ), { numRuns: 100 })
  })
})
```

### 集成测试策略

```typescript
// API集成测试
describe('API Integration Tests', () => {
  it('should handle complete learning workflow', async () => {
    // 1. 用户注册和登录
    const user = await registerTestUser()
    const authToken = await loginUser(user.credentials)
    
    // 2. 访问知识图谱
    const knowledgeGraph = await apiClient.get('/api/v1/knowledge-graph/course1', {
      headers: { Authorization: `Bearer ${authToken}` }
    })
    
    // 3. 选择章节学习
    const chapter = await apiClient.get('/api/v1/chapters/chapter1/content', {
      headers: { Authorization: `Bearer ${authToken}` }
    })
    
    // 4. 完成测验
    const quiz = await apiClient.post('/api/v1/chapters/chapter1/quiz', {
      answers: ['A', 'B', 'C']
    }, {
      headers: { Authorization: `Bearer ${authToken}` }
    })
    
    // 5. 验证学习进度更新
    const progress = await apiClient.get(`/api/v1/users/${user.id}/progress`, {
      headers: { Authorization: `Bearer ${authToken}` }
    })
    
    expect(progress.data.completedChapters).toContain('chapter1')
  })
})
```

### 性能测试

```typescript
// 负载测试
describe('Performance Tests', () => {
  it('should handle concurrent user access', async () => {
    const concurrentUsers = 100
    const promises = Array.from({ length: concurrentUsers }, () => 
      simulateUserSession()
    )
    
    const startTime = Date.now()
    const results = await Promise.all(promises)
    const endTime = Date.now()
    
    const averageResponseTime = (endTime - startTime) / concurrentUsers
    expect(averageResponseTime).toBeLessThan(3000) // 3秒响应时间要求
    
    // 验证所有请求成功
    results.forEach(result => {
      expect(result.success).toBe(true)
    })
  })
})
```

这个测试策略确保了系统的正确性、性能和可靠性，通过单元测试验证具体功能，通过属性测试验证通用规则，通过集成测试验证端到端流程。