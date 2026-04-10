<template>
  <div class="courses-container">
    <el-container>
      <el-header class="courses-header">
        <div class="header-left">
          <el-button :icon="ArrowLeft" @click="goBack" circle />
          <h1>课程学习</h1>
        </div>
      </el-header>

      <el-main class="courses-main">
        <!-- 两门课程卡片 -->
        <div class="courses-grid">
          <el-card
            v-for="course in courses"
            :key="course.id"
            class="course-card"
            shadow="hover"
            @click="enterCourse(course)"
          >
            <div class="course-cover" :style="{ background: course.gradient }">
              <el-icon class="course-icon" :size="60">
                <component :is="course.icon" />
              </el-icon>
            </div>
            <div class="course-info">
              <h3 class="course-title">{{ course.title }}</h3>
              <p class="course-desc">{{ course.description }}</p>
              <div class="course-meta">
                <span><el-icon><Document /></el-icon> {{ course.chapterCount }}章节</span>
                <span><el-icon><Clock /></el-icon> {{ course.estimatedHours }}小时</span>
              </div>
              <el-button type="primary" class="enter-btn">
                进入学习
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </el-card>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ArrowLeft, ArrowRight, Clock, Document, Connection, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 两门课程
const courses = ref([
  {
    id: 'computer-networks',
    title: '计算机网络',
    description: '学习计算机网络的基本概念、协议和架构，包括物理层、数据链路层、网络层、传输层等核心内容。',
    icon: Connection,
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    chapterCount: 6,
    estimatedHours: 30
  },
  {
    id: 'information-security',
    title: '信息安全',
    description: '学习信息安全的基本概念、密码学基础、认证技术、网络安全协议等核心内容。',
    icon: Lock,
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    chapterCount: 11,
    estimatedHours: 45
  }
])

const goBack = () => {
  if (userStore.userRole === 'TEACHER') {
    router.push('/teacher/dashboard')
  } else if (userStore.userRole === 'ADMIN') {
    router.push('/admin/dashboard')
  } else {
    router.push('/dashboard')
  }
}

const enterCourse = (course) => {
  router.push(`/courses/${course.id}`)
}
</script>

<style lang="scss" scoped>
.courses-container {
  height: 100vh;
  background: #f5f7fa;
}

.courses-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0 20px;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;

    h1 {
      font-size: 20px;
      margin: 0;
    }
  }
}

.courses-main {
  padding: 40px;
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.courses-grid {
  display: grid;
  grid-template-columns: repeat(2, 400px);
  gap: 40px;
  max-width: 900px;
}

.course-card {
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  border-radius: 16px;
  overflow: hidden;

  &:hover {
    transform: translateY(-8px);
    box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
  }

  :deep(.el-card__body) {
    padding: 0;
  }
}

.course-cover {
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;

  .course-icon {
    color: rgba(255, 255, 255, 0.9);
  }
}

.course-info {
  padding: 24px;

  .course-title {
    font-size: 22px;
    font-weight: 600;
    margin: 0 0 12px 0;
    color: #333;
  }

  .course-desc {
    font-size: 14px;
    color: #666;
    margin: 0 0 16px 0;
    line-height: 1.6;
    min-height: 66px;
  }

  .course-meta {
    display: flex;
    gap: 24px;
    font-size: 14px;
    color: #999;
    margin-bottom: 20px;

    span {
      display: flex;
      align-items: center;
      gap: 6px;
    }
  }

  .enter-btn {
    width: 100%;
    height: 44px;
    font-size: 16px;
  }
}
</style>
