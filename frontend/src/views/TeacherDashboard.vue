<template>
  <div class="teacher-dashboard-container">
    <el-container>
      <el-header class="dashboard-header">
        <div class="header-left">
          <h1>教师管理控制台</h1>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="User" />
              <span class="username">{{ userStore.user?.username || '教师' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-container>
        <el-aside width="220px" class="dashboard-aside">
          <el-menu
            :default-active="activeMenu"
            class="dashboard-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="home">
              <el-icon><HomeFilled /></el-icon>
              <span>概览首页</span>
            </el-menu-item>
            <el-menu-item index="courses">
              <el-icon><Reading /></el-icon>
              <span>课程管理</span>
            </el-menu-item>
            <el-menu-item index="experiments">
              <el-icon><Monitor /></el-icon>
              <span>实验管理</span>
            </el-menu-item>
            <el-menu-item index="analytics">
              <el-icon><DataLine /></el-icon>
              <span>数据分析</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        
        <el-main class="dashboard-main">
          <!-- 顶部欢迎横幅 -->
          <div class="welcome-banner">
            <div class="banner-content">
              <div class="banner-text">
                <h1>欢迎回来，{{ userStore.user?.username || '老师' }}</h1>
                <p>一站式管理课程与实验，实时掌握班级学习动态和学生表现。</p>
                <div class="banner-actions">
                  <el-button size="large" @click="handleMenuSelect('analytics')">
                    <el-icon><DataLine /></el-icon> 查看数据分析
                  </el-button>
                </div>
              </div>
              <div class="banner-illustration">
                <el-icon :size="180" color="rgba(255,255,255,0.2)"><TrendCharts /></el-icon>
              </div>
            </div>
          </div>
          
          <!-- 关键教学统计 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper courses">
                    <el-icon class="stat-icon" :size="28"><Reading /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.courses }}</div>
                    <div class="stat-label">管理课程</div>
                    <div class="stat-sub">网络 {{ stats.networkCourses }} · 安全 {{ stats.securityCourses }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper students">
                    <el-icon class="stat-icon" :size="28"><User /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.students }}</div>
                    <div class="stat-label">覆盖学生</div>
                    <div class="stat-sub">活跃学生 {{ stats.activeStudents }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper grading">
                    <el-icon class="stat-icon" :size="28"><Document /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.pendingReviews }}</div>
                    <div class="stat-label">待批改</div>
                    <div class="stat-sub">实验 {{ stats.pendingExperiments }} · 测验 {{ stats.pendingQuizzes }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper progress">
                    <el-icon class="stat-icon" :size="28"><TrendCharts /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.avgCompletion }}%</div>
                    <div class="stat-label">平均完成率</div>
                    <div class="stat-sub">近 30 天平均得分 {{ stats.avgScore }} 分</div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 教学快捷入口 -->
          <div class="section-block">
            <h3 class="section-title">教学快捷入口</h3>
            <el-row :gutter="20">
              <el-col :span="8">
                <el-card class="quick-card" shadow="hover" @click="handleMenuSelect('courses')">
                  <div class="quick-content">
                    <el-icon :size="40" color="#667eea"><Reading /></el-icon>
                    <h4>课程与资源管理</h4>
                    <p>创建和维护课程内容，配置章节与实验资源。</p>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="quick-card" shadow="hover" @click="handleMenuSelect('experiments')">
                  <div class="quick-content">
                    <el-icon :size="40" color="#00f2fe"><Monitor /></el-icon>
                    <h4>实验任务与提交</h4>
                    <p>布置实验任务，查看学生提交情况与实验日志。</p>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 班级动态与教学提醒 -->
          <div class="section-block bottom-section">
            <el-row :gutter="20">
              <el-col :span="14">
                <h3 class="section-title">近期班级动态</h3>
                <el-card class="overview-card" shadow="hover">
                  <el-timeline>
                    <el-timeline-item
                      v-for="item in classActivities"
                      :key="item.id"
                      :timestamp="item.time"
                      :color="item.color"
                    >
                      <div class="activity-item">
                        <el-icon :size="18" :color="item.color">
                          <component :is="item.icon" />
                        </el-icon>
                        <span class="activity-text">{{ item.text }}</span>
                      </div>
                    </el-timeline-item>
                  </el-timeline>
                  <el-empty
                    v-if="classActivities.length === 0"
                    description="暂无班级动态，布置一次新的学习任务试试。"
                  />
                </el-card>
              </el-col>
              <el-col :span="10">
                <h3 class="section-title">教学提醒</h3>
                <el-card class="todo-card" shadow="hover">
                  <el-empty
                    v-if="teachingTips.length === 0"
                    description="当前没有特别提醒"
                  />
                  <el-timeline v-else>
                    <el-timeline-item
                      v-for="tip in teachingTips"
                      :key="tip.id"
                      :color="tip.color"
                    >
                      <div class="activity-item">
                        <el-icon :size="18" :color="tip.color">
                          <component :is="tip.icon" />
                        </el-icon>
                        <span class="activity-text">{{ tip.text }}</span>
                      </div>
                    </el-timeline-item>
                  </el-timeline>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  HomeFilled,
  Reading,
  Monitor,
  DataLine,
  User,
  Document,
  TrendCharts,
  ArrowDown,
  CircleCheck,
  Warning
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const activeMenu = ref('home')

// 教学统计数据（后续可接教师端数据分析接口）
const stats = ref({
  courses: 2,
  networkCourses: 1,
  securityCourses: 1,
  students: 60,
  activeStudents: 48,
  pendingReviews: 7,
  pendingExperiments: 4,
  pendingQuizzes: 3,
  avgCompletion: 82,
  avgScore: 86
})

// 班级近期动态（可与数据分析/实验接口对接）
const classActivities = ref([
  {
    id: 1,
    text: '实验《网络抓包与分析》已有 24 名学生提交',
    time: '今天 10:20',
    color: '#409EFF',
    icon: 'Monitor'
  },
  {
    id: 2,
    text: '测验《TCP 协议基础》平均得分 86 分',
    time: '昨天 18:30',
    color: '#67C23A',
    icon: 'Document'
  },
  {
    id: 3,
    text: '有 5 名学生在信息安全章节完成度低于 40%',
    time: '昨天 15:10',
    color: '#E6A23C',
    icon: 'Warning'
  }
])

// 教学提醒（可与问题学生识别等接口对接）
const teachingTips = ref([
  {
    id: 1,
    text: '建议重点讲解「对称加密 vs 非对称加密」实例，部分学生掌握度较低。',
    color: '#F56C6C',
    icon: 'Warning'
  },
  {
    id: 2,
    text: '本周实验提交集中在晚上高峰时段，可适当延长截止时间。',
    color: '#E6A23C',
    icon: 'CircleCheck'
  }
])

const handleMenuSelect = (index) => {
  activeMenu.value = index
  
  switch (index) {
    case 'analytics':
      router.push('/teacher/analytics')
      break
    case 'courses':
      router.push('/courses')
      break
    case 'experiments':
      router.push('/experiments')
      break
    case 'home':
    default:
      // 保持在当前页面
      break
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style lang="scss" scoped>
.teacher-dashboard-container {
  height: 100vh;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  padding: 0 20px;
  
  h1 {
    font-size: 18px;
    margin: 0;
  }
}

.header-right {
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    color: white;
    
    .username {
      font-size: 14px;
    }
  }
}

.dashboard-aside {
  background: #fff;
  border-right: 1px solid #e6e6e6;
}

.dashboard-menu {
  border-right: none;
  height: 100%;
}

.dashboard-main {
  background: #f5f7fa;
  padding: 0;
  overflow-y: auto;
  height: calc(100vh - 60px);
}

// 顶部欢迎横幅，结构与管理员端一致但配色为教师风格
.welcome-banner {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  padding: 32px 40px;
  margin-bottom: 20px;
  position: relative;
  overflow: hidden;

  .banner-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
    position: relative;
    z-index: 1;
  }

  .banner-text {
    flex: 1;

    h1 {
      font-size: 28px;
      margin: 0 0 10px 0;
      font-weight: 600;
    }

    p {
      font-size: 14px;
      margin: 0 0 20px 0;
      opacity: 0.9;
    }
  }

  .banner-actions {
    display: flex;
    gap: 12px;

    .el-button {
      border: none;

      &.el-button--primary {
        background: white;
        color: #f5576c;

        &:hover {
          background: #f5f7fa;
        }
      }

      &:not(.el-button--primary) {
        background: rgba(255, 255, 255, 0.2);
        color: white;

        &:hover {
          background: rgba(255, 255, 255, 0.3);
        }
      }
    }
  }

  .banner-illustration {
    position: absolute;
    right: 40px;
    top: 50%;
    transform: translateY(-50%);
  }
}

// 区块通用标题
.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px 0;
  padding-left: 12px;
  border-left: 4px solid #f5576c;
}

.section-block {
  padding: 0 20px 20px;
}

.bottom-section {
  padding-top: 0;
}

// 统计卡片，与管理员端一致布局
.stats-row {
  padding: 0 20px 20px;
}

.stat-card {
  border: none;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.08);
  }

  .stat-content {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .stat-icon-wrapper {
    width: 56px;
    height: 56px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;

    &.courses {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }

    &.students {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }

    &.grading {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    }

    &.progress {
      background: linear-gradient(135deg, #34d399 0%, #a7f3d0 100%);
    }

    .stat-icon {
      color: white;
    }
  }

  .stat-info {
    flex: 1;

    .stat-value {
      font-size: 24px;
      font-weight: bold;
      color: #333;
      margin-bottom: 4px;
    }

    .stat-label {
      font-size: 14px;
      color: #666;
      margin-bottom: 4px;
    }

    .stat-sub {
      font-size: 12px;
      color: #999;
    }
  }
}

// 快捷入口卡片
.quick-card {
  cursor: pointer;
  transition: all 0.3s;
  border: none;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
  }

  .quick-content {
    text-align: left;
    padding: 18px 20px;

    h4 {
      margin: 12px 0 6px;
      font-size: 16px;
      color: #333;
    }

    p {
      margin: 0;
      font-size: 13px;
      color: #666;
      line-height: 1.6;
    }
  }
}

// 概览和提醒卡片
.overview-card,
.todo-card {
  border: none;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 8px;

  .activity-text {
    font-size: 13px;
    color: #333;
  }
}

:deep(.el-timeline-item__timestamp) {
  color: #999;
  font-size: 12px;
}
</style>
