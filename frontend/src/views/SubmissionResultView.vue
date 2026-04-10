<template>
  <div class="submission-result-container">
    <el-container>
      <el-header class="page-header">
        <div class="header-left">
          <el-button @click="goBack" :icon="ArrowLeft" circle />
          <h1>实验报告分析结果</h1>
        </div>
      </el-header>

      <el-main class="page-main" v-loading="loading">
        <div v-if="analysis">
          <!-- 总体评分卡片 -->
          <el-card class="score-summary-card" shadow="hover">
            <template #header>
              <div class="card-header">
                <span class="card-title">总体评分</span>
                <el-tag :type="getGradeType(analysis.scoreSummary.grade)" size="large">
                  {{ analysis.scoreSummary.grade }}
                </el-tag>
              </div>
            </template>
            <div class="score-content">
              <div class="score-item">
                <div class="score-label">实验名称</div>
                <div class="score-value">{{ analysis.experimentTitle }}</div>
              </div>
              <div class="score-item">
                <div class="score-label">学生姓名</div>
                <div class="score-value">{{ analysis.studentName }}</div>
              </div>
              <div class="score-item">
                <div class="score-label">AI评分</div>
                <div class="score-value">
                  <span class="score-number">{{ analysis.scoreSummary.aiScore || '-' }}</span>
                  <span class="score-max">/ {{ analysis.scoreSummary.maxScore }}</span>
                </div>
              </div>
              <div class="score-item" v-if="analysis.scoreSummary.finalScore">
                <div class="score-label">教师最终评分</div>
                <div class="score-value">
                  <span class="score-number final">{{ analysis.scoreSummary.finalScore }}</span>
                  <span class="score-max">/ {{ analysis.scoreSummary.maxScore }}</span>
                </div>
              </div>
              <div class="score-item">
                <div class="score-label">得分率</div>
                <div class="score-value">
                  <el-progress 
                    :percentage="analysis.scoreSummary.scoreRate" 
                    :color="getProgressColor(analysis.scoreSummary.scoreRate)"
                    :stroke-width="20"
                  />
                </div>
              </div>
            </div>
          </el-card>

          <el-row :gutter="20">
            <!-- 左侧：详细分析 -->
            <el-col :span="16">
              <!-- 评分项详情 -->
              <el-card class="rubric-card" v-if="analysis.rubricScores && analysis.rubricScores.length > 0">
                <template #header>
                  <span class="card-title">评分项详情</span>
                </template>
                <div class="rubric-list">
                  <div v-for="item in analysis.rubricScores" :key="item.name" class="rubric-item">
                    <div class="rubric-header">
                      <div class="rubric-info">
                        <span class="rubric-name">{{ item.description }}</span>
                        <span class="rubric-weight">权重: {{ item.weight }}%</span>
                      </div>
                      <div class="rubric-score">
                        <span class="score-value">{{ item.score }}</span>
                        <span class="score-max">/ {{ item.maxScore }}</span>
                      </div>
                    </div>
                    <el-progress 
                      :percentage="item.scoreRate" 
                      :color="getProgressColor(item.scoreRate)"
                      :show-text="false"
                    />
                    <div class="rubric-criteria" v-if="item.criteria">
                      <el-text type="info" size="small">评价标准: {{ item.criteria }}</el-text>
                    </div>
                  </div>
                </div>
              </el-card>

              <!-- AI分析 -->
              <el-card class="ai-analysis-card" v-if="analysis.aiAnalysis">
                <template #header>
                  <span class="card-title">AI智能分析</span>
                </template>
                <div class="ai-content">
                  <div class="feedback-section" v-if="analysis.aiAnalysis.overallFeedback">
                    <h4>总体评价</h4>
                    <el-text>{{ analysis.aiAnalysis.overallFeedback }}</el-text>
                  </div>
                  
                  <div class="strengths-section" v-if="analysis.aiAnalysis.strengths && analysis.aiAnalysis.strengths.length > 0">
                    <h4><el-icon><CircleCheck /></el-icon> 优点</h4>
                    <ul>
                      <li v-for="(strength, index) in analysis.aiAnalysis.strengths" :key="index">
                        {{ strength }}
                      </li>
                    </ul>
                  </div>
                  
                  <div class="weaknesses-section" v-if="analysis.aiAnalysis.weaknesses && analysis.aiAnalysis.weaknesses.length > 0">
                    <h4><el-icon><WarningFilled /></el-icon> 需要改进</h4>
                    <ul>
                      <li v-for="(weakness, index) in analysis.aiAnalysis.weaknesses" :key="index">
                        {{ weakness }}
                      </li>
                    </ul>
                  </div>
                </div>
              </el-card>

              <!-- 教师评价 -->
              <el-card class="teacher-review-card" v-if="analysis.teacherReview">
                <template #header>
                  <span class="card-title">教师评价</span>
                </template>
                <div class="teacher-content">
                  <div class="teacher-info">
                    <el-avatar :size="40">{{ analysis.teacherReview.teacherName.charAt(0) }}</el-avatar>
                    <div class="teacher-details">
                      <div class="teacher-name">{{ analysis.teacherReview.teacherName }}</div>
                      <div class="review-time">{{ formatDate(analysis.teacherReview.reviewedAt) }}</div>
                    </div>
                  </div>
                  <div class="teacher-feedback">
                    <el-text>{{ analysis.teacherReview.feedback }}</el-text>
                  </div>
                </div>
              </el-card>
            </el-col>

            <!-- 右侧：改进建议 -->
            <el-col :span="8">
              <el-card class="suggestions-card" v-if="analysis.suggestions && analysis.suggestions.length > 0">
                <template #header>
                  <span class="card-title">改进建议</span>
                </template>
                <div class="suggestions-list">
                  <div v-for="(suggestion, index) in analysis.suggestions" :key="index" class="suggestion-item">
                    <div class="suggestion-header">
                      <el-tag 
                        :type="getPriorityType(suggestion.priority)" 
                        size="small"
                      >
                        {{ getPriorityText(suggestion.priority) }}
                      </el-tag>
                      <span class="suggestion-rubric" v-if="suggestion.relatedRubric">
                        {{ suggestion.relatedRubric }}
                      </span>
                    </div>
                    <div class="suggestion-content">
                      {{ suggestion.content }}
                    </div>
                  </div>
                </div>
              </el-card>

              <!-- 操作按钮 -->
              <el-card class="actions-card">
                <template #header>
                  <span class="card-title">操作</span>
                </template>
                <el-space direction="vertical" fill style="width: 100%">
                  <el-button type="primary" style="width: 100%" @click="viewReport">
                    查看完整报告
                  </el-button>
                  <el-button style="width: 100%" @click="downloadAnalysis">
                    下载分析报告
                  </el-button>
                  <el-button style="width: 100%" @click="goToExperiment">
                    返回实验详情
                  </el-button>
                </el-space>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, CircleCheck, WarningFilled } from '@element-plus/icons-vue'
import api from '@/utils/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const analysis = ref(null)

const goBack = () => {
  // 学生查看结果：返回实验详情；教师查看：返回教师评分管理
  if (userStore.userRole === 'TEACHER') {
    router.push('/teacher/grading')
  } else if (userStore.userRole === 'ADMIN') {
    router.push('/admin/system-logs')
  } else {
    // 默认学生：回到实验详情
    router.push('/experiments')
  }
}

const getGradeType = (grade) => {
  const types = {
    '优秀': 'success',
    '良好': 'primary',
    '及格': 'warning',
    '不及格': 'danger'
  }
  return types[grade] || 'info'
}

const getProgressColor = (percentage) => {
  if (percentage >= 90) return '#67c23a'
  if (percentage >= 80) return '#409eff'
  if (percentage >= 60) return '#e6a23c'
  return '#f56c6c'
}

const getPriorityType = (priority) => {
  const types = {
    'high': 'danger',
    'medium': 'warning',
    'low': 'info'
  }
  return types[priority] || 'info'
}

const getPriorityText = (priority) => {
  const texts = {
    'high': '重要',
    'medium': '一般',
    'low': '建议'
  }
  return texts[priority] || priority
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

const loadAnalysis = async () => {
  loading.value = true
  try {
    const res = await api.get(`/experiments/submissions/${route.params.submissionId}/analysis`)
    analysis.value = res.data?.data
    console.log('加载的分析数据:', analysis.value)
    console.log('AI评分:', analysis.value?.scoreSummary?.aiScore)
    console.log('评分项数量:', analysis.value?.rubricScores?.length)
    console.log('建议数量:', analysis.value?.suggestions?.length)
  } catch (error) {
    ElMessage.error('加载分析结果失败: ' + (error.response?.data?.message || error.message))
    console.error(error)
  } finally {
    loading.value = false
  }
}

const viewReport = () => {
  // 跳转到报告详情页（需要实现）
  ElMessage.info('查看完整报告功能开发中')
}

const downloadAnalysis = () => {
  // 下载分析报告（需要实现）
  ElMessage.info('下载功能开发中')
}

const goToExperiment = () => {
  // 返回实验详情页
  router.go(-1)
}

onMounted(() => {
  loadAnalysis()
})
</script>

<style lang="scss" scoped>
.submission-result-container {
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

.score-summary-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .score-content {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;

    .score-item {
      .score-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 8px;
      }

      .score-value {
        font-size: 18px;
        font-weight: 600;
        display: flex;
        align-items: baseline;
        gap: 4px;

        .score-number {
          font-size: 32px;
          color: #409eff;

          &.final {
            color: #67c23a;
          }
        }

        .score-max {
          font-size: 16px;
          color: #909399;
        }
      }
    }
  }
}

.rubric-card {
  margin-bottom: 20px;

  .rubric-list {
    display: flex;
    flex-direction: column;
    gap: 20px;

    .rubric-item {
      .rubric-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;

        .rubric-info {
          display: flex;
          flex-direction: column;
          gap: 4px;

          .rubric-name {
            font-size: 15px;
            font-weight: 500;
          }

          .rubric-weight {
            font-size: 12px;
            color: #909399;
          }
        }

        .rubric-score {
          display: flex;
          align-items: baseline;
          gap: 4px;

          .score-value {
            font-size: 24px;
            font-weight: 600;
            color: #409eff;
          }

          .score-max {
            font-size: 14px;
            color: #909399;
          }
        }
      }

      .rubric-criteria {
        margin-top: 8px;
        padding: 8px;
        background: #f5f7fa;
        border-radius: 4px;
      }
    }
  }
}

.ai-analysis-card {
  margin-bottom: 20px;

  .ai-content {
    display: flex;
    flex-direction: column;
    gap: 20px;

    h4 {
      display: flex;
      align-items: center;
      gap: 8px;
      margin: 0 0 12px 0;
      font-size: 15px;
    }

    ul {
      margin: 0;
      padding-left: 20px;

      li {
        margin-bottom: 8px;
        line-height: 1.6;
      }
    }

    .strengths-section h4 {
      color: #67c23a;
    }

    .weaknesses-section h4 {
      color: #e6a23c;
    }
  }
}

.teacher-review-card {
  margin-bottom: 20px;

  .teacher-content {
    .teacher-info {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 16px;

      .teacher-details {
        .teacher-name {
          font-size: 15px;
          font-weight: 500;
        }

        .review-time {
          font-size: 12px;
          color: #909399;
        }
      }
    }

    .teacher-feedback {
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;
      line-height: 1.8;
    }
  }
}

.suggestions-card {
  margin-bottom: 20px;

  .suggestions-list {
    display: flex;
    flex-direction: column;
    gap: 16px;

    .suggestion-item {
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;
      border-left: 3px solid #409eff;

      .suggestion-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;

        .suggestion-rubric {
          font-size: 12px;
          color: #909399;
        }
      }

      .suggestion-content {
        font-size: 14px;
        line-height: 1.6;
      }

      &:has(.el-tag--danger) {
        border-left-color: #f56c6c;
      }

      &:has(.el-tag--warning) {
        border-left-color: #e6a23c;
      }
    }
  }
}

.actions-card {
  margin-bottom: 20px;
}
</style>
