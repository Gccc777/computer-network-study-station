<template>
  <div class="teacher-submission-container">
    <el-container>
      <el-header class="page-header">
        <div class="header-left">
          <el-button @click="goBack" :icon="ArrowLeft" circle />
          <h1>学生提交详情</h1>
        </div>
        <div class="header-right">
          <el-tag :type="getStatusType(submission?.status)" size="large">
            {{ getStatusText(submission?.status) }}
          </el-tag>
        </div>
      </el-header>

      <el-main class="page-main" v-loading="loading">
        <el-row :gutter="20" v-if="submission">
          <!-- 左侧：报告内容 -->
          <el-col :span="16">
            <!-- 学生信息 -->
            <el-card class="student-info-card">
              <template #header>
                <span class="card-title">学生信息</span>
              </template>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="学生姓名">{{ submission.studentName }}</el-descriptions-item>
                <el-descriptions-item label="学号">{{ submission.studentId }}</el-descriptions-item>
                <el-descriptions-item label="实验名称" :span="2">{{ submission.experimentTitle }}</el-descriptions-item>
                <el-descriptions-item label="提交时间">{{ formatDate(submission.submittedAt) }}</el-descriptions-item>
                <el-descriptions-item label="版本">v{{ submission.version }}</el-descriptions-item>
              </el-descriptions>
            </el-card>

            <!-- 报告内容 -->
            <el-card class="report-content-card">
              <template #header>
                <div class="card-header">
                  <span class="card-title">实验报告内容</span>
                  <el-button size="small" @click="togglePreview">
                    {{ showPreview ? '查看源码' : '预览模式' }}
                  </el-button>
                </div>
              </template>
              <div v-if="showPreview" class="report-preview" v-html="submission.reportContent"></div>
              <div v-else class="report-source">
                <pre>{{ submission.reportContent }}</pre>
              </div>
            </el-card>

            <!-- 附件列表 -->
            <el-card class="attachments-card" v-if="submission.attachments && submission.attachments.length > 0">
              <template #header>
                <span class="card-title">附件列表</span>
              </template>
              <el-table :data="submission.attachments" stripe>
                <el-table-column prop="originalName" label="文件名" />
                <el-table-column prop="fileSize" label="大小" width="120">
                  <template #default="{ row }">
                    {{ formatFileSize(row.fileSize) }}
                  </template>
                </el-table-column>
                <el-table-column prop="uploadedAt" label="上传时间" width="180">
                  <template #default="{ row }">
                    {{ formatDate(row.uploadedAt) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120">
                  <template #default="{ row }">
                    <el-button size="small" type="primary" @click="downloadAttachment(row)">
                      下载
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>

            <!-- AI评分结果 -->
            <el-card class="ai-grading-card" v-if="submission.aiScore">
              <template #header>
                <span class="card-title">AI评分结果</span>
              </template>
              <div class="ai-grading-content">
                <div class="score-display">
                  <div class="score-label">AI评分</div>
                  <div class="score-value">{{ submission.aiScore }} / 100</div>
                </div>
                <el-divider />
                <div class="feedback-section" v-if="submission.aiFeedback">
                  <h4>AI评语</h4>
                  <el-text>{{ submission.aiFeedback }}</el-text>
                </div>
                <div class="suggestions-section" v-if="submission.aiSuggestions">
                  <h4>改进建议</h4>
                  <el-text>{{ submission.aiSuggestions }}</el-text>
                </div>
                <el-button type="primary" style="margin-top: 16px" @click="viewAnalysis">
                  查看详细分析
                </el-button>
              </div>
            </el-card>
          </el-col>

          <!-- 右侧：评分操作 -->
          <el-col :span="8">
            <!-- 快速操作 -->
            <el-card class="quick-actions-card">
              <template #header>
                <span class="card-title">快速操作</span>
              </template>
              <el-space direction="vertical" fill style="width: 100%">
                <el-button type="primary" style="width: 100%" @click="viewAnalysis">
                  查看AI分析结果
                </el-button>
                <el-button 
                  style="width: 100%" 
                  type="warning"
                  @click="triggerAIAssessment"
                  v-if="!submission.aiScore"
                  :loading="triggeringAI"
                >
                  触发AI评分
                </el-button>
                <el-button style="width: 100%" @click="showReviewDialog = true">
                  评阅报告
                </el-button>
                <el-button style="width: 100%" @click="showScoreDialog = true" v-if="submission.finalScore">
                  调整分数
                </el-button>
              </el-space>
            </el-card>

            <!-- 当前评分 -->
            <el-card class="current-score-card">
              <template #header>
                <span class="card-title">当前评分</span>
              </template>
              <div class="score-info">
                <div class="score-item">
                  <span class="label">AI评分</span>
                  <span class="value">{{ submission.aiScore || '-' }}</span>
                </div>
                <div class="score-item final" v-if="submission.finalScore">
                  <span class="label">最终评分</span>
                  <span class="value">{{ submission.finalScore }}</span>
                </div>
                <div class="score-item" v-if="submission.reviewedAt">
                  <span class="label">评阅时间</span>
                  <span class="value">{{ formatDate(submission.reviewedAt) }}</span>
                </div>
              </div>
            </el-card>

            <!-- 教师评语 -->
            <el-card class="teacher-feedback-card" v-if="submission.teacherFeedback">
              <template #header>
                <span class="card-title">教师评语</span>
              </template>
              <div class="feedback-content">
                <el-text>{{ submission.teacherFeedback }}</el-text>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>

    <!-- 评阅对话框 -->
    <el-dialog v-model="showReviewDialog" title="评阅报告" width="600px">
      <el-form :model="reviewForm" label-width="100px">
        <el-form-item label="最终评分">
          <el-input-number 
            v-model="reviewForm.finalScore" 
            :min="0" 
            :max="100" 
            :precision="1"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="教师评语">
          <el-input 
            v-model="reviewForm.feedback" 
            type="textarea" 
            :rows="6"
            placeholder="请输入评语..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="reviewing">提交评阅</el-button>
      </template>
    </el-dialog>

    <!-- 调整分数对话框 -->
    <el-dialog v-model="showScoreDialog" title="调整分数" width="500px">
      <el-form :model="scoreForm" label-width="100px">
        <el-form-item label="新分数">
          <el-input-number 
            v-model="scoreForm.newScore" 
            :min="0" 
            :max="100" 
            :precision="1"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="调整原因">
          <el-input 
            v-model="scoreForm.reason" 
            type="textarea" 
            :rows="4"
            placeholder="请说明调整原因..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showScoreDialog = false">取消</el-button>
        <el-button type="primary" @click="submitScoreAdjustment" :loading="adjusting">确认调整</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import api from '@/utils/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const submission = ref(null)
const showPreview = ref(true)
const showReviewDialog = ref(false)
const showScoreDialog = ref(false)
const reviewing = ref(false)
const adjusting = ref(false)
const triggeringAI = ref(false)

const reviewForm = ref({
  finalScore: null,
  feedback: ''
})

const scoreForm = ref({
  newScore: null,
  reason: ''
})

const goBack = () => {
  // 教师查看学生提交详情页面，统一返回教师评分管理
  if (userStore.userRole === 'TEACHER') {
    router.push('/teacher/grading')
  } else if (userStore.userRole === 'ADMIN') {
    router.push('/admin/system-logs')
  } else {
    router.push('/dashboard')
  }
}

const getStatusType = (status) => {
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

const getStatusText = (status) => {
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

const formatFileSize = (bytes) => {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(2) + ' MB'
}

const togglePreview = () => {
  showPreview.value = !showPreview.value
}

const loadSubmission = async () => {
  loading.value = true
  try {
    const res = await api.get(`/experiments/submissions/${route.params.submissionId}`)
    submission.value = res.data?.data
    
    // 初始化评阅表单
    if (submission.value.finalScore) {
      reviewForm.value.finalScore = submission.value.finalScore
      reviewForm.value.feedback = submission.value.teacherFeedback || ''
      scoreForm.value.newScore = submission.value.finalScore
    } else if (submission.value.aiScore) {
      reviewForm.value.finalScore = submission.value.aiScore
    }
  } catch (error) {
    ElMessage.error('加载提交失败: ' + (error.response?.data?.message || error.message))
    console.error(error)
  } finally {
    loading.value = false
  }
}

const viewAnalysis = () => {
  router.push(`/submissions/${route.params.submissionId}/result`)
}

const triggerAIAssessment = async () => {
  triggeringAI.value = true
  try {
    await api.post(`/ai/trigger/${route.params.submissionId}`)
    ElMessage.success('AI评分已触发，请稍后刷新查看结果')
    // 3秒后自动刷新
    setTimeout(() => {
      loadSubmission()
    }, 3000)
  } catch (error) {
    ElMessage.error('触发AI评分失败: ' + (error.response?.data?.message || error.message))
  } finally {
    triggeringAI.value = false
  }
}

const downloadAttachment = (attachment) => {
  window.open(attachment.downloadUrl, '_blank')
}

const submitReview = async () => {
  if (!reviewForm.value.finalScore) {
    ElMessage.warning('请输入最终评分')
    return
  }
  
  reviewing.value = true
  try {
    await api.post(`/experiments/submissions/${route.params.submissionId}/review`, {
      finalScore: reviewForm.value.finalScore,
      feedback: reviewForm.value.feedback
    })
    ElMessage.success('评阅成功')
    showReviewDialog.value = false
    loadSubmission()
  } catch (error) {
    ElMessage.error('评阅失败: ' + (error.response?.data?.message || error.message))
  } finally {
    reviewing.value = false
  }
}

const submitScoreAdjustment = async () => {
  if (!scoreForm.value.newScore) {
    ElMessage.warning('请输入新分数')
    return
  }
  if (!scoreForm.value.reason) {
    ElMessage.warning('请说明调整原因')
    return
  }
  
  adjusting.value = true
  try {
    await api.post(`/experiments/submissions/${route.params.submissionId}/adjust-score`, {
      newScore: scoreForm.value.newScore,
      reason: scoreForm.value.reason
    })
    ElMessage.success('分数调整成功')
    showScoreDialog.value = false
    loadSubmission()
  } catch (error) {
    ElMessage.error('调整失败: ' + (error.response?.data?.message || error.message))
  } finally {
    adjusting.value = false
  }
}

onMounted(() => {
  loadSubmission()
})
</script>

<style lang="scss" scoped>
.teacher-submission-container {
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
  overflow-y: auto;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
}

.student-info-card,
.report-content-card,
.attachments-card,
.ai-grading-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.report-content-card {
  .report-preview {
    line-height: 1.8;
    padding: 20px;
    background: #fff;
    border-radius: 4px;
    min-height: 400px;

    :deep(h1), :deep(h2), :deep(h3) {
      margin-top: 16px;
      margin-bottom: 8px;
    }

    :deep(p) {
      margin-bottom: 8px;
    }

    :deep(pre) {
      background: #f5f7fa;
      padding: 12px;
      border-radius: 4px;
      overflow-x: auto;
    }
  }

  .report-source {
    pre {
      background: #f5f7fa;
      padding: 20px;
      border-radius: 4px;
      overflow-x: auto;
      line-height: 1.6;
      margin: 0;
    }
  }
}

.ai-grading-card {
  .ai-grading-content {
    .score-display {
      text-align: center;
      padding: 20px;

      .score-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 8px;
      }

      .score-value {
        font-size: 36px;
        font-weight: 600;
        color: #409eff;
      }
    }

    h4 {
      margin: 16px 0 8px 0;
      font-size: 15px;
    }
  }
}

.quick-actions-card,
.current-score-card,
.teacher-feedback-card {
  margin-bottom: 20px;
}

.current-score-card {
  .score-info {
    display: flex;
    flex-direction: column;
    gap: 16px;

    .score-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;

      .label {
        font-size: 14px;
        color: #606266;
      }

      .value {
        font-size: 18px;
        font-weight: 600;
        color: #409eff;
      }

      &.final {
        background: #f0f9ff;
        border: 1px solid #409eff;

        .value {
          color: #67c23a;
          font-size: 24px;
        }
      }
    }
  }
}

.teacher-feedback-card {
  .feedback-content {
    padding: 12px;
    background: #f5f7fa;
    border-radius: 4px;
    line-height: 1.8;
  }
}
</style>
