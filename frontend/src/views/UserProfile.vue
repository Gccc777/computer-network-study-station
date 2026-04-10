<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人中心</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" class="profile-tabs">
        <!-- 基本信息标签页 -->
        <el-tab-pane label="基本信息" name="basic">
          <div class="profile-content">
            <!-- 用户头像和基本信息 -->
            <div class="profile-header">
              <el-avatar :size="100" icon="User" class="profile-avatar" />
              <div class="profile-basic">
                <h2>{{ userStore.user?.username }}</h2>
                <el-tag :type="getRoleTagType(userStore.user?.role)">
                  {{ userStore.getRoleName(userStore.user?.role) }}
                </el-tag>
              </div>
            </div>
            
            <!-- 用户信息表单 -->
            <el-divider />
            
            <el-form
              ref="profileFormRef"
              :model="profileForm"
              :rules="profileRules"
              label-width="100px"
              class="profile-form"
            >
              <el-form-item label="用户名" prop="username">
                <el-input v-model="profileForm.username" disabled />
              </el-form-item>
              
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="profileForm.email" />
              </el-form-item>
              
              <el-form-item label="姓名" prop="firstName">
                <el-input v-model="profileForm.firstName" placeholder="请输入姓名" />
              </el-form-item>
              
              <el-form-item label="学号/工号" prop="studentId" v-if="userStore.isStudent || userStore.isTeacher">
                <el-input 
                  v-model="profileForm.studentId" 
                  :placeholder="userStore.isStudent ? '请输入学号' : '请输入工号'" 
                />
              </el-form-item>
              
              <el-form-item label="专业" prop="major" v-if="userStore.isStudent">
                <el-input v-model="profileForm.major" placeholder="请输入专业" />
              </el-form-item>
              
              <el-form-item label="年级" prop="grade" v-if="userStore.isStudent">
                <el-select v-model="profileForm.grade" placeholder="请选择年级" style="width: 100%">
                  <el-option label="大一" :value="1" />
                  <el-option label="大二" :value="2" />
                  <el-option label="大三" :value="3" />
                  <el-option label="大四" :value="4" />
                  <el-option label="研一" :value="5" />
                  <el-option label="研二" :value="6" />
                  <el-option label="研三" :value="7" />
                </el-select>
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="handleUpdateProfile" :loading="updateLoading">
                  保存修改
                </el-button>
                <el-button @click="resetForm">重置</el-button>
              </el-form-item>
            </el-form>
            
            <!-- 修改密码 -->
            <el-divider />
            
            <el-collapse v-model="activeCollapse">
              <el-collapse-item title="修改密码" name="password">
                <el-form
                  ref="passwordFormRef"
                  :model="passwordForm"
                  :rules="passwordRules"
                  label-width="100px"
                >
                  <el-form-item label="当前密码" prop="oldPassword">
                    <el-input 
                      v-model="passwordForm.oldPassword" 
                      type="password" 
                      show-password
                      placeholder="请输入当前密码"
                    />
                  </el-form-item>
                  
                  <el-form-item label="新密码" prop="newPassword">
                    <el-input 
                      v-model="passwordForm.newPassword" 
                      type="password" 
                      show-password
                      placeholder="请输入新密码（至少8位）"
                    />
                  </el-form-item>
                  
                  <el-form-item label="确认密码" prop="confirmPassword">
                    <el-input 
                      v-model="passwordForm.confirmPassword" 
                      type="password" 
                      show-password
                      placeholder="请再次输入新密码"
                    />
                  </el-form-item>
                  
                  <el-form-item>
                    <el-button type="primary" @click="handleChangePassword" :loading="passwordLoading">
                      修改密码
                    </el-button>
                  </el-form-item>
                </el-form>
              </el-collapse-item>
            </el-collapse>
          </div>
        </el-tab-pane>
        
        <!-- 学习进度标签页 -->
        <el-tab-pane label="学习进度" name="progress" v-if="userStore.isStudent">
          <div class="progress-content" v-loading="progressLoading">
            <el-row :gutter="20" class="stats-row">
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <el-icon class="stat-icon" :size="40" color="#409EFF"><Reading /></el-icon>
                    <div class="stat-info">
                      <div class="stat-value">{{ learningStats.totalCourses || 0 }}</div>
                      <div class="stat-label">学习课程</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <el-icon class="stat-icon" :size="40" color="#67C23A"><CircleCheck /></el-icon>
                    <div class="stat-info">
                      <div class="stat-value">{{ learningStats.completedChapters || 0 }}</div>
                      <div class="stat-label">完成章节</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <el-icon class="stat-icon" :size="40" color="#E6A23C"><Timer /></el-icon>
                    <div class="stat-info">
                      <div class="stat-value">{{ learningStats.totalHours || 0 }}h</div>
                      <div class="stat-label">学习时长</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <el-icon class="stat-icon" :size="40" color="#F56C6C"><TrendCharts /></el-icon>
                    <div class="stat-info">
                      <div class="stat-value">{{ learningStats.averageScore || 0 }}%</div>
                      <div class="stat-label">平均分数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            
            <el-divider />
            
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
              <h3 style="margin: 0;">课程进度</h3>
              <el-button 
                type="primary" 
                :icon="Refresh" 
                @click="loadLearningProgress"
                :loading="progressLoading"
                size="small"
              >
                刷新数据
              </el-button>
            </div>
            <div class="course-progress-list">
              <el-empty v-if="!courseProgress || courseProgress.length === 0" description="暂无学习记录" />
              
              <!-- 计算机网络进度 -->
              <el-card v-if="networkProgress" class="course-progress-card featured-course">
                <div class="course-progress-header">
                  <div class="course-title-section">
                    <el-icon :size="24" color="#667eea"><Reading /></el-icon>
                    <h4>计算机网络</h4>
                  </div>
                  <el-tag :type="networkProgress.progress >= 100 ? 'success' : 'info'">
                    {{ networkProgress.progress >= 100 ? '已完成' : '学习中' }}
                  </el-tag>
                </div>
                <div class="progress-bar-section">
                  <el-progress 
                    :percentage="networkProgress.progress" 
                    :color="networkProgress.progress >= 100 ? '#67C23A' : '#667eea'"
                    :stroke-width="12"
                  />
                </div>
                <div class="course-progress-stats">
                  <span><el-icon><Document /></el-icon> 已完成: {{ networkProgress.completedChapters }}/{{ networkProgress.totalChapters }} 章节</span>
                  <span><el-icon><Timer /></el-icon> 学习时长: {{ formatStudyTime(networkProgress.studyTime) }}</span>
                </div>
              </el-card>
              
              <!-- 信息安全进度 -->
              <el-card v-if="securityProgress" class="course-progress-card featured-course">
                <div class="course-progress-header">
                  <div class="course-title-section">
                    <el-icon :size="24" color="#764ba2"><Lock /></el-icon>
                    <h4>信息安全</h4>
                  </div>
                  <el-tag :type="securityProgress.progress >= 100 ? 'success' : 'info'">
                    {{ securityProgress.progress >= 100 ? '已完成' : '学习中' }}
                  </el-tag>
                </div>
                <div class="progress-bar-section">
                  <el-progress 
                    :percentage="securityProgress.progress" 
                    :color="securityProgress.progress >= 100 ? '#67C23A' : '#764ba2'"
                    :stroke-width="12"
                  />
                </div>
                <div class="course-progress-stats">
                  <span><el-icon><Document /></el-icon> 已完成: {{ securityProgress.completedChapters }}/{{ securityProgress.totalChapters }} 章节</span>
                  <span><el-icon><Timer /></el-icon> 学习时长: {{ formatStudyTime(securityProgress.studyTime) }}</span>
                </div>
              </el-card>
              
              <!-- 其他课程 -->
              <el-card v-for="course in otherCourses" :key="course.courseId" class="course-progress-card">
                <div class="course-progress-header">
                  <h4>{{ course.courseName }}</h4>
                  <el-tag :type="course.progress >= 100 ? 'success' : 'info'">
                    {{ course.progress >= 100 ? '已完成' : '学习中' }}
                  </el-tag>
                </div>
                <el-progress 
                  :percentage="course.progress" 
                  :color="course.progress >= 100 ? '#67C23A' : '#409EFF'"
                />
                <div class="course-progress-stats">
                  <span>已完成: {{ course.completedChapters }}/{{ course.totalChapters }} 章节</span>
                  <span>学习时长: {{ formatStudyTime(course.studyTime) }}</span>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>
        
        <!-- 成就徽章标签页 -->
        <el-tab-pane label="成就徽章" name="achievements" v-if="userStore.isStudent">
          <div class="achievements-content" v-loading="achievementsLoading">
            <el-row :gutter="20">
              <el-col :span="24">
                <div class="achievement-summary">
                  <el-statistic title="获得徽章" :value="achievements.length" />
                  <el-statistic title="总积分" :value="totalPoints" />
                </div>
              </el-col>
            </el-row>
            
            <el-divider />
            
            <h3>我的徽章</h3>
            <div class="badges-grid">
              <el-empty v-if="!displayBadges || displayBadges.length === 0" description="暂无徽章，继续努力吧！" />
              <el-card v-for="achievement in displayBadges" :key="achievement.id" class="badge-card" shadow="hover" :class="{ locked: !achievement.unlocked }">
                <div class="badge-icon">
                  <el-icon :size="60" :color="achievement.color || '#409EFF'">
                    <Trophy v-if="achievement.type === 'GOLD'" />
                    <Medal v-else-if="achievement.type === 'SILVER'" />
                    <Star v-else />
                  </el-icon>
                </div>
                <h4>{{ achievement.name }}</h4>
                <p>{{ achievement.description }}</p>
                <div class="badge-date">
                  <el-tag v-if="achievement.unlocked" size="small">{{ formatDate(achievement.earnedAt) }}</el-tag>
                  <el-tag v-else type="info" size="small">未解锁</el-tag>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>
        
        <!-- 学习统计标签页 -->
        <el-tab-pane label="学习统计" name="statistics" v-if="userStore.isStudent">
          <div class="statistics-content" v-loading="statisticsLoading">
            <h3>最近30天学习趋势</h3>
            <div ref="learningTrendChart" style="width: 100%; height: 300px;"></div>
            
            <el-divider />
            
            <h3>知识点掌握情况</h3>
            <div ref="knowledgeRadarChart" style="width: 100%; height: 400px;"></div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'
import * as echarts from 'echarts'
import { Reading, Lock, Document, Timer, Refresh, CircleCheck, TrendCharts } from '@element-plus/icons-vue'

const userStore = useUserStore()

const activeTab = ref('basic')
const profileFormRef = ref(null)
const passwordFormRef = ref(null)
const updateLoading = ref(false)
const passwordLoading = ref(false)
const progressLoading = ref(false)
const achievementsLoading = ref(false)
const statisticsLoading = ref(false)
const activeCollapse = ref([])

// 图表引用
const learningTrendChart = ref(null)
const knowledgeRadarChart = ref(null)
let trendChartInstance = null
let radarChartInstance = null

const profileForm = reactive({
  username: '',
  email: '',
  firstName: '',
  studentId: '',
  major: '',
  grade: null
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 学习统计数据
const learningStats = ref({
  totalCourses: 0,
  completedChapters: 0,
  totalHours: 0,
  averageScore: 0
})

// 课程进度数据
const courseProgress = ref([])

// 计算机网络进度
const networkProgress = computed(() => {
  return courseProgress.value.find(c => c.courseId === 'computer-networks')
})

// 信息安全进度
const securityProgress = computed(() => {
  return courseProgress.value.find(c => c.courseId === 'information-security')
})

// 其他课程
const otherCourses = computed(() => {
  return courseProgress.value.filter(c => 
    c.courseId !== 'computer-networks' && c.courseId !== 'information-security'
  )
})

// 成就数据
const achievements = ref([])
const badgeCatalog = ref([])

// 计算总积分
const totalPoints = computed(() => {
  return achievements.value.reduce((sum, achievement) => sum + (achievement.points || 0), 0)
})

const displayBadges = computed(() => {
  if (!badgeCatalog.value.length) return achievements.value
  const unlockedMap = new Map(achievements.value.map(item => [item.badgeId, item]))
  return badgeCatalog.value.map(badge => {
    const unlocked = unlockedMap.get(badge.id)
    return {
      id: badge.id,
      badgeId: badge.id,
      name: badge.name,
      description: badge.unlockCriteria || badge.description,
      type: badge.badgeLevel || 'BRONZE',
      color: badge.colorCode || '#409EFF',
      points: badge.rewardPoints || 0,
      unlocked: !!unlocked,
      earnedAt: unlocked?.unlockedAt
    }
  })
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const profileRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, message: '密码至少8位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const getRoleTagType = (role) => {
  const typeMap = {
    'ADMIN': 'danger',
    'TEACHER': 'warning',
    'STUDENT': 'success'
  }
  return typeMap[role] || 'info'
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

const formatStudyTime = (seconds) => {
  if (!seconds) return '0分钟'
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  if (hours > 0) {
    return `${hours}小时${minutes > 0 ? minutes + '分钟' : ''}`
  }
  return `${minutes}分钟`
}

const loadUserProfile = async () => {
  try {
    const response = await api.get('/users/me')
    const userData = response.data.data
    
    profileForm.username = userData.username
    profileForm.email = userData.email
    profileForm.firstName = userData.profile?.firstName || ''
    profileForm.studentId = userData.profile?.studentId || ''
    profileForm.major = userData.profile?.major || ''
    profileForm.grade = userData.profile?.grade || null
  } catch (error) {
    ElMessage.error('加载用户信息失败')
  }
}

// 加载学习进度数据
const loadLearningProgress = async () => {
  if (!userStore.isStudent) return
  
  progressLoading.value = true
  try {
    // 从本地存储计算进度
    const networkChapters = calculateLocalProgress('computer-networks', 6)
    const securityChapters = calculateLocalProgress('information-security', 11)
    
    // 更新统计数据
    learningStats.value = {
      totalCourses: 2,
      completedChapters: networkChapters.completed + securityChapters.completed,
      totalHours: 0,
      averageScore: 0
    }
    
    // 更新课程进度
    courseProgress.value = [
      {
        courseId: 'computer-networks',
        courseName: '计算机网络',
        progress: networkChapters.progress,
        completedChapters: networkChapters.completed,
        totalChapters: networkChapters.total,
        studyTime: 0
      },
      {
        courseId: 'information-security',
        courseName: '信息安全',
        progress: securityChapters.progress,
        completedChapters: securityChapters.completed,
        totalChapters: securityChapters.total,
        studyTime: 0
      }
    ]
    
    console.log('📊 学习进度已加载:', courseProgress.value)
  } catch (error) {
    console.error('加载学习进度失败:', error)
  } finally {
    progressLoading.value = false
  }
}

// 从本地存储计算课程进度
const calculateLocalProgress = (courseId, totalChapters) => {
  const storageKey = `completed_chapters_${courseId}_${userStore.user.id}`
  const stored = localStorage.getItem(storageKey)
  
  if (!stored) {
    return {
      total: totalChapters,
      completed: 0,
      progress: 0
    }
  }
  
  try {
    const completedList = JSON.parse(stored)
    const completed = completedList.length
    const progress = Math.round((completed / totalChapters) * 100)
    
    return {
      total: totalChapters,
      completed,
      progress
    }
  } catch (error) {
    console.error('解析本地进度数据失败:', error)
    return {
      total: totalChapters,
      completed: 0,
      progress: 0
    }
  }
}

// 加载成就数据
const loadAchievements = async () => {
  if (!userStore.isStudent) return
  
  achievementsLoading.value = true
  try {
    const [achievementRes, badgeRes] = await Promise.all([
      api.get(`/api/personalization/achievements/${userStore.user.id}`),
      api.get('/api/personalization/badges')
    ])

    if (achievementRes.data.code === 200) {
      achievements.value = (achievementRes.data.data || [])
        .filter(item => item.unlocked)
        .map(item => ({
          id: item.id,
          badgeId: item.badgeId,
          name: item.name,
          description: item.description,
          type: item.achievementLevel || 'BRONZE',
          color: '#409EFF',
          points: item.rewardPoints || 0,
          earnedAt: item.unlockedAt,
          unlocked: true
        }))
    }

    if (badgeRes.data.code === 200) {
      badgeCatalog.value = badgeRes.data.data || []
    }
  } catch (error) {
    console.error('加载成就数据失败:', error)
    achievements.value = []
    badgeCatalog.value = []
  } finally {
    achievementsLoading.value = false
  }
}

// 加载学习统计图表
const loadStatistics = async () => {
  if (!userStore.isStudent) return
  
  statisticsLoading.value = true
  try {
    // 等待 DOM 更新
    await nextTick()
    
    // 初始化图表
    initLearningTrendChart()
    initKnowledgeRadarChart()
  } catch (error) {
    console.error('加载统计数据失败:', error)
  } finally {
    statisticsLoading.value = false
  }
}

// 初始化学习趋势图表
const initLearningTrendChart = () => {
  if (!learningTrendChart.value) return
  
  if (trendChartInstance) {
    trendChartInstance.dispose()
  }
  
  trendChartInstance = echarts.init(learningTrendChart.value)
  
  // 生成最近30天的模拟数据
  const dates = []
  const studyMinutes = []
  const today = new Date()
  
  for (let i = 29; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    studyMinutes.push(Math.floor(Math.random() * 120) + 30) // 30-150分钟
  }
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      name: '学习时长(分钟)'
    },
    series: [{
      data: studyMinutes,
      type: 'line',
      smooth: true,
      areaStyle: {
        color: 'rgba(64, 158, 255, 0.2)'
      },
      itemStyle: {
        color: '#409EFF'
      }
    }]
  }
  
  trendChartInstance.setOption(option)
}

// 初始化知识点雷达图
const initKnowledgeRadarChart = () => {
  if (!knowledgeRadarChart.value) return
  
  if (radarChartInstance) {
    radarChartInstance.dispose()
  }
  
  radarChartInstance = echarts.init(knowledgeRadarChart.value)
  
  const option = {
    tooltip: {},
    radar: {
      indicator: [
        { name: '网络基础', max: 100 },
        { name: '传输层', max: 100 },
        { name: '网络层', max: 100 },
        { name: '数据链路层', max: 100 },
        { name: '物理层', max: 100 },
        { name: '应用层', max: 100 }
      ],
      radius: 120
    },
    series: [{
      type: 'radar',
      data: [
        {
          value: [85, 75, 90, 70, 80, 65],
          name: '掌握程度',
          areaStyle: {
            color: 'rgba(64, 158, 255, 0.3)'
          },
          itemStyle: {
            color: '#409EFF'
          }
        }
      ]
    }]
  }
  
  radarChartInstance.setOption(option)
}

const handleUpdateProfile = async () => {
  if (!profileFormRef.value) return
  
  await profileFormRef.value.validate(async (valid) => {
    if (valid) {
      updateLoading.value = true
      
      try {
        const updateData = {
          email: profileForm.email,
          profile: {
            firstName: profileForm.firstName,
            studentId: profileForm.studentId,
            major: profileForm.major,
            grade: profileForm.grade
          }
        }
        
        await api.put(`/users/${userStore.user.id}`, updateData)
        
        // 更新本地用户信息
        await userStore.fetchUserProfile()
        
        ElMessage.success('个人信息更新成功')
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '更新失败')
      } finally {
        updateLoading.value = false
      }
    }
  })
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      passwordLoading.value = true
      
      try {
        await api.put('/users/change-password', {
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        
        ElMessage.success('密码修改成功，请重新登录')
        
        // 清空表单
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
        
        // 退出登录
        setTimeout(() => {
          userStore.logout()
          window.location.href = '/login'
        }, 1500)
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '密码修改失败')
      } finally {
        passwordLoading.value = false
      }
    }
  })
}

const resetForm = () => {
  loadUserProfile()
}

// 监听标签页切换，切换到学习进度时自动刷新
watch(activeTab, (newTab) => {
  if (newTab === 'progress') {
    loadLearningProgress()
  } else if (newTab === 'achievements' && achievements.value.length === 0) {
    loadAchievements()
  } else if (newTab === 'statistics') {
    loadStatistics()
  }
})

onMounted(() => {
  loadUserProfile()
  
  // 如果是学生，默认加载学习进度
  if (userStore.isStudent) {
    loadLearningProgress()
  }
})
</script>

<style lang="scss" scoped>
.profile-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.profile-card {
  .card-header {
    font-size: 18px;
    font-weight: 600;
  }
}

.profile-tabs {
  :deep(.el-tabs__content) {
    padding: 20px 0;
  }
}

.profile-content {
  padding: 20px 0;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 30px;
  margin-bottom: 20px;
  
  .profile-avatar {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
  
  .profile-basic {
    h2 {
      margin: 0 0 10px 0;
      font-size: 24px;
      color: #333;
    }
  }
}

.profile-form {
  max-width: 600px;
}

// 学习进度样式
.progress-content {
  .stats-row {
    margin-bottom: 30px;
  }
  
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      gap: 16px;
    }
    
    .stat-icon {
      flex-shrink: 0;
    }
    
    .stat-info {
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
  
  h3 {
    margin: 20px 0;
    color: #333;
  }
  
  .course-progress-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  
  .course-progress-card {
    transition: all 0.3s;
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0,0,0,0.1);
    }
    
    &.featured-course {
      border: 2px solid #f0f0f0;
      
      &:hover {
        border-color: #667eea;
      }
    }
    
    .course-progress-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      
      .course-title-section {
        display: flex;
        align-items: center;
        gap: 12px;
      }
      
      h4 {
        margin: 0;
        color: #333;
        font-size: 18px;
      }
    }
    
    .progress-bar-section {
      margin-bottom: 16px;
    }
    
    .course-progress-stats {
      display: flex;
      justify-content: space-between;
      margin-top: 12px;
      font-size: 14px;
      color: #666;
      
      span {
        display: flex;
        align-items: center;
        gap: 6px;
      }
    }
  }
}

// 成就徽章样式
.achievements-content {
  .achievement-summary {
    display: flex;
    gap: 60px;
    justify-content: center;
    padding: 20px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 8px;
    
    :deep(.el-statistic) {
      .el-statistic__head {
        color: rgba(255, 255, 255, 0.8);
        font-size: 14px;
      }
      
      .el-statistic__content {
        color: white;
        font-size: 32px;
        font-weight: bold;
      }
    }
  }
  
  h3 {
    margin: 20px 0;
    color: #333;
  }
  
  .badges-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 20px;
  }
  
  .badge-card {
    text-align: center;
    padding: 20px;
    transition: transform 0.3s;
    
    &:hover {
      transform: translateY(-5px);
    }
    
    .badge-icon {
      margin-bottom: 16px;
    }
    
    h4 {
      margin: 0 0 8px 0;
      color: #333;
      font-size: 16px;
    }
    
    p {
      margin: 0 0 12px 0;
      color: #666;
      font-size: 14px;
      min-height: 40px;
    }
    
    .badge-date {
      margin-top: 12px;
    }
  }
}

// 统计图表样式
.statistics-content {
  h3 {
    margin: 20px 0;
    color: #333;
  }
}
</style>
