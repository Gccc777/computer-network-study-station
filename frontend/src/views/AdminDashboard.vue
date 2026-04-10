<template>
  <div class="admin-dashboard-container">
    <el-container>
      <el-header class="dashboard-header">
        <div class="header-left">
          <h1>管理员控制台</h1>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="User" />
              <span class="username">{{ userStore.user?.username || '管理员' }}</span>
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
            <el-menu-item index="users">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="system">
              <el-icon><Setting /></el-icon>
              <span>系统设置</span>
            </el-menu-item>
            <el-menu-item index="logs">
              <el-icon><Document /></el-icon>
              <span>系统日志</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        
        <el-main class="dashboard-main">
          <!-- 顶部欢迎横幅 -->
          <div class="welcome-banner">
            <div class="banner-content">
              <div class="banner-text">
                <h1>欢迎回来，{{ userStore.user?.username || '管理员' }}</h1>
                <p>这里是平台的中枢控制台，您可以总览运行情况并快速进入各类管理功能。</p>
                <div class="banner-actions">
                  <el-button type="primary" size="large" @click="handleMenuSelect('users')">
                    <el-icon><User /></el-icon> 管理用户
                  </el-button>
                  <el-button size="large" @click="handleMenuSelect('logs')">
                    <el-icon><Document /></el-icon> 查看日志
                  </el-button>
                </div>
              </div>
              <div class="banner-illustration">
                <el-icon :size="180" color="rgba(255,255,255,0.18)"><TrendCharts /></el-icon>
              </div>
            </div>
          </div>
          
          <!-- 关键统计卡片 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper users">
                    <el-icon class="stat-icon" :size="28"><User /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.totalUsers }}</div>
                    <div class="stat-label">总用户数</div>
                    <div class="stat-sub">管理员 {{ stats.admins }} · 教师 {{ stats.teachers }} · 学生 {{ stats.students }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper courses">
                    <el-icon class="stat-icon" :size="28"><Reading /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.courses }}</div>
                    <div class="stat-label">课程总数</div>
                    <div class="stat-sub">网络 {{ stats.networkCourses }} · 安全 {{ stats.securityCourses }}</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper experiments">
                    <el-icon class="stat-icon" :size="28"><Monitor /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.experiments }}</div>
                    <div class="stat-label">实验总数</div>
                    <div class="stat-sub">待评阅 {{ stats.pendingExperiments }} 个</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon-wrapper health">
                    <el-icon class="stat-icon" :size="28"><TrendCharts /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.health }}%</div>
                    <div class="stat-label">系统健康度</div>
                    <div class="stat-sub">近 24 小时 {{ stats.incidents }} 次异常</div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 管理快速入口 -->
          <div class="section-block">
            <h3 class="section-title">管理快捷入口</h3>
            <el-row :gutter="20">
              <el-col :span="8">
                <el-card class="quick-card" shadow="hover" @click="handleMenuSelect('users')">
                  <div class="quick-content">
                    <el-icon :size="40" color="#4facfe"><User /></el-icon>
                    <h4>用户与角色管理</h4>
                    <p>查看与维护平台全部用户，分配管理员、教师与学生角色。</p>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="quick-card" shadow="hover" @click="handleMenuSelect('system')">
                  <div class="quick-content">
                    <el-icon :size="40" color="#f093fb"><Setting /></el-icon>
                    <h4>系统参数配置</h4>
                    <p>统一管理课程、实验、AI 服务等全局配置项。</p>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="quick-card" shadow="hover" @click="handleMenuSelect('logs')">
                  <div class="quick-content">
                    <el-icon :size="40" color="#34d399"><Document /></el-icon>
                    <h4>运行日志与审计</h4>
                    <p>快速定位系统异常与关键操作记录，保障平台安全可追溯。</p>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 运行概览 + 最近动态 -->
          <div class="section-block bottom-section">
            <el-row :gutter="20">
              <el-col :span="14">
                <h3 class="section-title">近期运行概览</h3>
                <el-card class="overview-card" shadow="hover">
                  <el-timeline>
                    <el-timeline-item
                      v-for="item in systemActivities"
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
                    v-if="systemActivities.length === 0"
                    description="暂无系统运行记录，稍后再来看看吧。"
                  />
                </el-card>
              </el-col>
              <el-col :span="10">
                <h3 class="section-title">待办事项</h3>
                <el-card class="todo-card" shadow="hover">
                  <el-empty
                    v-if="pendingTasks.length === 0"
                    description="当前没有待处理任务"
                  />
                  <el-timeline v-else>
                    <el-timeline-item
                      v-for="task in pendingTasks"
                      :key="task.id"
                      :color="task.color"
                    >
                      <div class="activity-item">
                        <el-icon :size="18" :color="task.color">
                          <component :is="task.icon" />
                        </el-icon>
                        <span class="activity-text">{{ task.text }}</span>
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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  HomeFilled,
  User,
  Setting,
  Document,
  ArrowDown,
  Reading,
  Monitor,
  TrendCharts,
  CircleCheck,
  Warning
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const activeMenu = ref('home')

// 仪表盘统计数据（可后续接真实接口）
const stats = ref({
  totalUsers: 128,
  admins: 3,
  teachers: 12,
  students: 113,
  courses: 2,
  networkCourses: 1,
  securityCourses: 1,
  experiments: 8,
  pendingExperiments: 3,
  health: 100,
  incidents: 0
})

// 系统最近运行动态（可与日志接口对接）
const systemActivities = ref([
  {
    id: 1,
    text: '系统启动完成，所有核心服务运行正常',
    time: '今天 09:00',
    color: '#67c23a',
    icon: 'CircleCheck'
  },
  {
    id: 2,
    text: '教师发布了新的实验任务《网络攻击与防御》',
    time: '昨天 16:20',
    color: '#409eff',
    icon: 'Monitor'
  },
  {
    id: 3,
    text: '有 5 名新学生完成了注册',
    time: '昨天 10:15',
    color: '#e6a23c',
    icon: 'User'
  }
])

// 管理员待办事项（后续可与后台统计对接）
const pendingTasks = ref([
  {
    id: 1,
    text: '3 个实验报告待教师/管理员批阅',
    color: '#e6a23c',
    icon: 'Warning'
  },
  {
    id: 2,
    text: '建议检查 AI 服务配置，避免配额耗尽',
    color: '#f56c6c',
    icon: 'Warning'
  }
])

const handleMenuSelect = (index) => {
  activeMenu.value = index
  switch (index) {
    case 'home':
      // 保持在当前页面
      break
    case 'users':
      router.push('/admin/users')
      break
    case 'system':
      router.push('/admin/system-settings')
      break
    case 'logs':
      router.push('/admin/system-logs')
      break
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
  // 这里未来可以接入真实的统计与日志接口
})
</script>

<style lang="scss" scoped>
.admin-dashboard-container {
  height: 100vh;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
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

// 顶部欢迎横幅，风格与学生端保持一致但颜色区分
.welcome-banner {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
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
        color: #fa709a;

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
  border-left: 4px solid #fa709a;
}

.section-block {
  padding: 0 20px 20px;
}

.bottom-section {
  padding-top: 0;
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

    &.users {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }

    &.courses {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }

    &.experiments {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    }

    &.health {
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

// 管理快捷入口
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

// 概览与待办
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
