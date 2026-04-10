<template>
  <div class="experiment-detail-container">
    <el-container>
      <el-header class="page-header">
        <div class="header-left">
          <el-button @click="goBack" :icon="ArrowLeft" circle />
          <h1>{{ experiment?.title || '实验详情' }}</h1>
        </div>
        <div class="header-right">
          <el-tag :type="getStatusType(experiment?.status)" size="large">
            {{ getStatusText(experiment?.status) }}
          </el-tag>
        </div>
      </el-header>

      <el-main class="page-main" v-loading="loading">
        <el-row :gutter="20">
          <!-- 左侧：实验信息 -->
          <el-col :span="16">
            <!-- PDF指导书查看器 -->
            <el-card class="pdf-card" v-if="experiment?.instructionAttachment">
              <template #header>
                <div class="card-header">
                  <span>实验指导书</span>
                  <el-button size="small" type="primary" :icon="Download" @click="downloadPDF">
                    下载PDF
                  </el-button>
                </div>
              </template>
              <div class="pdf-viewer-container">
                <iframe 
                  :src="getPdfUrl()" 
                  class="pdf-viewer"
                  frameborder="0"
                ></iframe>
              </div>
            </el-card>

            <!-- 如果没有PDF -->
            <el-card class="info-card" v-else>
              <el-empty description="暂无实验指导书" />
            </el-card>
          </el-col>

          <!-- 右侧：实验信息和操作 -->
          <el-col :span="8">
            <el-card class="meta-card">
              <template #header>
                <span>实验信息</span>
              </template>
              <el-descriptions :column="1" border>
                <el-descriptions-item label="所属课程">{{ experiment?.courseName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="创建教师">{{ experiment?.teacherName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="难度级别">
                  <el-tag :type="getDifficultyType(experiment?.difficultyLevel)" size="small">
                    {{ getDifficultyText(experiment?.difficultyLevel) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="预计时长">{{ experiment?.estimatedMinutes || 0 }} 分钟</el-descriptions-item>
                <el-descriptions-item label="满分分数">{{ experiment?.maxScore || 100 }} 分</el-descriptions-item>
                <el-descriptions-item label="AI评分">
                  <el-tag :type="experiment?.aiGradingEnabled ? 'success' : 'info'" size="small">
                    {{ experiment?.aiGradingEnabled ? '已启用' : '未启用' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="截止时间">
                  {{ experiment?.deadline ? formatDate(experiment.deadline) : '无截止时间' }}
                </el-descriptions-item>
              </el-descriptions>
            </el-card>

            <!-- 我的提交 -->
            <el-card class="submission-card" v-if="!isTeacher">
              <template #header>
                <span>我的提交</span>
              </template>
              <div v-if="mySubmission">
                <el-descriptions :column="1" size="small">
                  <el-descriptions-item label="状态">
                    <el-tag :type="getSubmissionStatusType(mySubmission.status)" size="small">
                      {{ getSubmissionStatusText(mySubmission.status) }}
                    </el-tag>
                  </el-descriptions-item>
                  <el-descriptions-item label="版本">v{{ mySubmission.version }}</el-descriptions-item>
                  <el-descriptions-item label="提交时间">
                    {{ mySubmission.submittedAt ? formatDate(mySubmission.submittedAt) : '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="AI评分" v-if="mySubmission.aiScore">
                    {{ mySubmission.aiScore }} 分
                  </el-descriptions-item>
                  <el-descriptions-item label="最终评分" v-if="mySubmission.finalScore">
                    {{ mySubmission.finalScore }} 分
                  </el-descriptions-item>
                </el-descriptions>
                <el-space direction="vertical" fill style="width: 100%; margin-top: 16px">
                  <el-button type="primary" style="width: 100%" @click="continueSubmission">
                    {{ mySubmission.status === 'DRAFT' ? '继续编辑' : '查看详情' }}
                  </el-button>
                  <el-button 
                    style="width: 100%" 
                    @click="viewAnalysis"
                    v-if="mySubmission.status !== 'DRAFT' && (mySubmission.aiScore || mySubmission.finalScore)"
                  >
                    查看分析结果
                  </el-button>
                  <el-button 
                    style="width: 100%" 
                    type="warning"
                    @click="triggerAIAssessment"
                    v-if="mySubmission.status === 'SUBMITTED' && !mySubmission.aiScore"
                    :loading="triggeringAI"
                  >
                    触发AI评分
                  </el-button>
                </el-space>
              </div>
              <div v-else>
                <el-empty description="尚未提交" :image-size="60" />
                <el-button type="primary" style="width: 100%; margin-top: 16px" @click="startSubmission">
                  开始实验
                </el-button>
              </div>
            </el-card>

            <!-- 教师操作 -->
            <el-card class="action-card" v-if="isTeacher">
              <template #header>
                <span>教师操作</span>
              </template>
              <el-space direction="vertical" fill style="width: 100%">
                <el-button type="primary" style="width: 100%" @click="viewSubmissions" v-if="experiment?.status === 'PUBLISHED'">
                  查看学生提交 ({{ experiment?.submissionCount || 0 }})
                </el-button>
                <el-button style="width: 100%" @click="editExperiment">编辑实验</el-button>
                <el-button type="success" style="width: 100%" @click="publishExperiment" v-if="experiment?.status === 'DRAFT'">
                  发布实验
                </el-button>
              </el-space>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const experiment = ref(null)
const mySubmission = ref(null)
const triggeringAI = ref(false)

const isTeacher = computed(() => userStore.user?.role === 'TEACHER' || userStore.user?.role === 'ADMIN')

const getStatusType = (status) => {
  const types = { DRAFT: 'info', PUBLISHED: 'success', ARCHIVED: 'warning' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { DRAFT: '草稿', PUBLISHED: '已发布', ARCHIVED: '已归档' }
  return texts[status] || status
}

const getDifficultyType = (level) => {
  const types = { BEGINNER: 'success', INTERMEDIATE: 'warning', ADVANCED: 'danger' }
  return types[level] || 'info'
}

const getDifficultyText = (level) => {
  const texts = { BEGINNER: '初级', INTERMEDIATE: '中级', ADVANCED: '高级' }
  return texts[level] || level
}

const getSubmissionStatusType = (status) => {
  const types = {
    DRAFT: 'info',
    SUBMITTED: 'warning',
    AI_GRADING: 'warning',
    AI_GRADED: 'success',
    TEACHER_REVIEWED: 'success',
    RETURNED: 'danger'
  }
  return types[status] || 'info'
}

const getSubmissionStatusText = (status) => {
  const texts = {
    DRAFT: '草稿',
    SUBMITTED: '已提交',
    AI_GRADING: 'AI评分中',
    AI_GRADED: 'AI已评分',
    TEACHER_REVIEWED: '已评阅',
    RETURNED: '已退回'
  }
  return texts[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

const goBack = () => {
  // 从实验详情返回统一回到实验列表，再由实验列表的返回判断角色
  router.push('/experiments')
}

const loadExperiment = async () => {
  loading.value = true
  try {
    const res = await api.get(`/experiments/${route.params.id}`)
    experiment.value = res.data?.data
  } catch (error) {
    ElMessage.error('加载实验失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadMySubmission = async () => {
  if (isTeacher.value) return
  try {
    const res = await api.get(`/experiments/${route.params.id}/my-submission`)
    mySubmission.value = res.data?.data
  } catch (error) {
    console.error('加载提交失败:', error)
  }
}

const startSubmission = () => {
  router.push(`/experiments/${route.params.id}/submit`)
}

const continueSubmission = () => {
  router.push(`/experiments/${route.params.id}/submit`)
}

const viewAnalysis = () => {
  if (mySubmission.value?.id) {
    router.push(`/submissions/${mySubmission.value.id}/result`)
  }
}

const triggerAIAssessment = async () => {
  if (!mySubmission.value?.id) return
  
  triggeringAI.value = true
  try {
    await api.post(`/ai/trigger/${mySubmission.value.id}`)
    ElMessage.success('AI评分已触发，请稍后刷新查看结果')
    // 3秒后自动刷新
    setTimeout(() => {
      loadMySubmission()
    }, 3000)
  } catch (error) {
    ElMessage.error('触发AI评分失败: ' + (error.response?.data?.message || error.message))
  } finally {
    triggeringAI.value = false
  }
}


const viewSubmissions = () => {
  router.push(`/experiments/${route.params.id}/submissions`)
}

const editExperiment = () => {
  router.push(`/experiments/${route.params.id}/edit`)
}

const publishExperiment = async () => {
  try {
    await api.post(`/experiments/${route.params.id}/publish`)
    ElMessage.success('实验发布成功')
    loadExperiment()
  } catch (error) {
    ElMessage.error('发布失败: ' + (error.response?.data?.message || error.message))
  }
}

const getPdfUrl = () => {
  if (!experiment.value?.instructionAttachment) return ''
  // 从路径中提取文件名
  const filename = experiment.value.instructionAttachment.split('/').pop()
  return `/api/experiments/instructions/${filename}`
}

const downloadPDF = () => {
  const url = getPdfUrl()
  if (url) {
    window.open(url, '_blank')
  }
}

onMounted(() => {
  loadExperiment()
  loadMySubmission()
})
</script>

<style lang="scss" scoped>
.experiment-detail-container {
  height: 100vh;
  background: #f5f7fa;
}

.page-header {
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
      font-size: 18px;
      margin: 0;
    }
  }
}

.page-main {
  padding: 20px;
}

.info-card {
  .instruction-content {
    min-height: 400px;
    line-height: 1.8;

    :deep(h1), :deep(h2), :deep(h3) {
      margin-top: 16px;
      margin-bottom: 8px;
    }

    :deep(p) {
      margin-bottom: 8px;
    }

    :deep(ol), :deep(ul) {
      padding-left: 20px;
    }
  }
}

.pdf-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .pdf-viewer-container {
    width: 100%;
    height: 800px;
    background: #f5f5f5;
    border-radius: 4px;
    overflow: hidden;

    .pdf-viewer {
      width: 100%;
      height: 100%;
      border: none;
    }
  }
}

.meta-card, .submission-card, .action-card {
  margin-bottom: 20px;
}
</style>
