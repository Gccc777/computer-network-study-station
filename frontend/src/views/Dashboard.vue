<template>
  <div class="dashboard-container">
    <el-container>
      <el-header class="dashboard-header">
        <div class="header-left">
          <h1>计算机网络与信息安全课程智能体</h1>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="User" />
              <span class="username">{{ userStore.user?.username || '用户' }}</span>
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
        <el-aside width="200px" class="dashboard-aside">
          <el-menu
            :default-active="activeMenu"
            class="dashboard-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="home">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="knowledge-graph">
              <el-icon><Share /></el-icon>
              <span>知识图谱</span>
            </el-menu-item>
            <el-menu-item index="courses">
              <el-icon><Reading /></el-icon>
              <span>课程学习</span>
            </el-menu-item>
            <el-menu-item index="experiments">
              <el-icon><Monitor /></el-icon>
              <span>虚拟实验</span>
            </el-menu-item>
            <el-menu-item index="progress">
              <el-icon><DataLine /></el-icon>
              <span>学习进度</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        
        <el-main class="dashboard-main">
          <!-- 欢迎横幅 -->
          <div class="welcome-banner">
            <div class="banner-content">
              <div class="banner-text">
                <h1>欢迎回来，{{ userStore.user?.username || '同学' }}！</h1>
                <p>继续你的学习之旅，探索计算机网络与信息安全的奥秘</p>
                <div class="banner-actions">
                  <el-button type="primary" size="large" @click="handleMenuSelect('courses')">
                    <el-icon><Reading /></el-icon> 开始学习
                  </el-button>
                  <el-button size="large" @click="handleMenuSelect('experiments')">
                    <el-icon><Monitor /></el-icon> 虚拟实验
                  </el-button>
                </div>
              </div>
              <div class="banner-illustration">
                <el-icon :size="200" color="rgba(255,255,255,0.2)"><TrendCharts /></el-icon>
              </div>
            </div>
          </div>
          
          <!-- 学习统计 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                    <el-icon class="stat-icon" :size="32"><Reading /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.courses }}</div>
                    <div class="stat-label">学习课程</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
                    <el-icon class="stat-icon" :size="32"><Monitor /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.experiments }}</div>
                    <div class="stat-label">完成实验</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
                    <el-icon class="stat-icon" :size="32"><Trophy /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.badges }}</div>
                    <div class="stat-label">获得徽章</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);">
                    <el-icon class="stat-icon" :size="32"><Timer /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.hours }}h</div>
                    <div class="stat-label">学习时长</div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 快速入口 -->
          <div class="quick-access-section">
            <h3 class="section-title">快速入口</h3>
            <el-row :gutter="20">
              <el-col :span="8">
                <el-card class="quick-card" shadow="hover" @click="handleMenuSelect('courses')">
                  <div class="quick-content">
                    <el-icon :size="48" color="#667eea"><Reading /></el-icon>
                    <h4>课程学习</h4>
                    <p>系统化学习计算机网络与信息安全知识</p>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="quick-card" shadow="hover" @click="handleMenuSelect('knowledge-graph')">
                  <div class="quick-content">
                    <el-icon :size="48" color="#f5576c"><Share /></el-icon>
                    <h4>知识图谱</h4>
                    <p>可视化探索知识点之间的关联关系</p>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="quick-card" shadow="hover" @click="handleMenuSelect('experiments')">
                  <div class="quick-content">
                    <el-icon :size="48" color="#00f2fe"><Monitor /></el-icon>
                    <h4>虚拟实验</h4>
                    <p>通过实践加深对网络协议的理解</p>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 课程推荐 -->
          <div class="courses-section">
            <h3 class="section-title">推荐课程</h3>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-card class="course-card" shadow="hover" @click="router.push('/courses')">
                  <div class="course-header" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                    <el-icon :size="60"><Reading /></el-icon>
                  </div>
                  <div class="course-body">
                    <h4>计算机网络</h4>
                    <p>深入学习网络体系结构、协议原理与应用</p>
                    <div class="course-meta">
                      <el-tag size="small">6章节</el-tag>
                      <el-tag size="small" type="success">热门</el-tag>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card class="course-card" shadow="hover" @click="router.push('/courses')">
                  <div class="course-header" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
                    <el-icon :size="60"><Lock /></el-icon>
                  </div>
                  <div class="course-body">
                    <h4>信息安全</h4>
                    <p>掌握密码学、网络安全协议与防护技术</p>
                    <div class="course-meta">
                      <el-tag size="small">11章节</el-tag>
                      <el-tag size="small" type="warning">推荐</el-tag>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 学习动态 -->
          <div class="activity-section">
            <h3 class="section-title">最近动态</h3>
            <el-card>
              <el-timeline>
                <el-timeline-item
                  v-for="activity in recentActivities"
                  :key="activity.id"
                  :timestamp="activity.time"
                  :color="activity.color"
                >
                  <div class="activity-item">
                    <el-icon :size="20" :color="activity.color">
                      <component :is="activity.icon" />
                    </el-icon>
                    <span>{{ activity.text }}</span>
                  </div>
                </el-timeline-item>
              </el-timeline>
              <el-empty v-if="recentActivities.length === 0" description="暂无学习动态，开始你的学习之旅吧！" />
            </el-card>
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { 
  HomeFilled, 
  Share, 
  Reading, 
  Monitor, 
  DataLine, 
  ArrowDown, 
  Trophy, 
  Timer,
  TrendCharts,
  Lock,
  CircleCheck,
  Document
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const activeMenu = ref('home')

// 学习统计数据
const stats = ref({
  courses: 0,
  experiments: 0,
  badges: 0,
  hours: 0
})

// 最近动态
const recentActivities = ref([])

// 加载学习统计
const loadStats = () => {
  if (!userStore.user) return
  
  // 从localStorage加载课程进度
  const networkCompleted = getCompletedChapters('computer-networks')
  const securityCompleted = getCompletedChapters('information-security')
  
  stats.value.courses = (networkCompleted.length > 0 ? 1 : 0) + (securityCompleted.length > 0 ? 1 : 0)
  
  // 加载最近动态
  loadRecentActivities()
}

// 获取已完成章节
const getCompletedChapters = (courseId) => {
  const stored = localStorage.getItem(`completed_chapters_${courseId}_${userStore.user.id}`)
  return stored ? JSON.parse(stored) : []
}

// 加载最近动态
const loadRecentActivities = () => {
  const activities = []
  
  // 检查计算机网络课程
  const networkChapters = getCompletedChapters('computer-networks')
  if (networkChapters.length > 0) {
    activities.push({
      id: 1,
      text: `完成了《计算机网络》${networkChapters.length}个章节的学习`,
      time: '最近',
      color: '#667eea',
      icon: 'Reading'
    })
  }
  
  // 检查信息安全课程
  const securityChapters = getCompletedChapters('information-security')
  if (securityChapters.length > 0) {
    activities.push({
      id: 2,
      text: `完成了《信息安全》${securityChapters.length}个章节的学习`,
      time: '最近',
      color: '#f5576c',
      icon: 'Reading'
    })
  }
  
  // 如果没有动态，添加欢迎信息
  if (activities.length === 0) {
    activities.push({
      id: 0,
      text: '欢迎加入学习平台！开始你的第一个课程吧',
      time: '刚刚',
      color: '#409EFF',
      icon: 'TrendCharts'
    })
  }
  
  recentActivities.value = activities
}

const handleMenuSelect = (index) => {
  activeMenu.value = index
  switch (index) {
    case 'knowledge-graph':
      router.push('/knowledge-graph')
      break
    case 'courses':
      router.push('/courses')
      break
    case 'experiments':
      router.push('/experiments')
      break
    case 'progress':
      router.push('/profile')
      break
    case 'home':
    default:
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

onMounted(() => {
  loadStats()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  height: 100vh;
  overflow: hidden;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  
  h1 {
    font-size: 18px;
    margin: 0;
    font-weight: 600;
  }
}

.header-right {
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    color: white;
    transition: opacity 0.3s;
    
    &:hover {
      opacity: 0.8;
    }
    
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
  
  :deep(.el-menu-item) {
    &:hover {
      background: #f5f7fa;
    }
    
    &.is-active {
      background: #ecf5ff;
      color: #667eea;
    }
  }
}

.dashboard-main {
  background: #f5f7fa;
  padding: 0;
  overflow-y: auto;
  height: calc(100vh - 60px);
}

// 欢迎横幅
.welcome-banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 40px;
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
      font-size: 32px;
      margin: 0 0 12px 0;
      font-weight: 600;
    }
    
    p {
      font-size: 16px;
      margin: 0 0 24px 0;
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
        color: #667eea;
        
        &:hover {
          background: #f5f7fa;
        }
      }
      
      &:not(.el-button--primary) {
        background: rgba(255,255,255,0.2);
        color: white;
        
        &:hover {
          background: rgba(255,255,255,0.3);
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

// 统计卡片
.stats-row {
  padding: 0 20px 20px;
}

.stat-card {
  border: none;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-4px);
  }
  
  .stat-content {
    display: flex;
    align-items: center;
    gap: 16px;
  }
  
  .stat-icon-wrapper {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .stat-icon {
      color: white;
    }
  }
  
  .stat-info {
    flex: 1;
    
    .stat-value {
      font-size: 28px;
      font-weight: bold;
      color: #333;
      margin-bottom: 4px;
    }
    
    .stat-label {
      font-size: 14px;
      color: #666;
    }
  }
}

// 区块标题
.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px 0;
  padding-left: 12px;
  border-left: 4px solid #667eea;
}

// 快速入口
.quick-access-section {
  padding: 20px;
  
  .quick-card {
    cursor: pointer;
    transition: all 0.3s;
    border: none;
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 16px rgba(0,0,0,0.1);
    }
    
    .quick-content {
      text-align: center;
      padding: 20px;
      
      h4 {
        margin: 16px 0 8px;
        font-size: 18px;
        color: #333;
      }
      
      p {
        margin: 0;
        font-size: 14px;
        color: #666;
        line-height: 1.6;
      }
    }
  }
}

// 课程推荐
.courses-section {
  padding: 20px;
  
  .course-card {
    cursor: pointer;
    transition: all 0.3s;
    border: none;
    overflow: hidden;
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 16px rgba(0,0,0,0.1);
    }
    
    :deep(.el-card__body) {
      padding: 0;
    }
    
    .course-header {
      height: 120px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
    }
    
    .course-body {
      padding: 20px;
      
      h4 {
        margin: 0 0 8px;
        font-size: 18px;
        color: #333;
      }
      
      p {
        margin: 0 0 16px;
        font-size: 14px;
        color: #666;
        line-height: 1.6;
      }
      
      .course-meta {
        display: flex;
        gap: 8px;
      }
    }
  }
}

// 学习动态
.activity-section {
  padding: 20px;
  
  .activity-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    color: #333;
  }
  
  :deep(.el-timeline-item__timestamp) {
    color: #999;
    font-size: 12px;
  }
}
</style>
