<template>
  <div class="experiment-submissions-container">
    <el-container>
      <el-header class="page-header">
        <div class="header-left">
          <el-button @click="goBack" :icon="ArrowLeft" circle />
          <h1>学生提交列表 - {{ experiment?.title || '加载中...' }}</h1>
        </div>
        <div class="header-right">
          <el-tag type="info" size="large">共 {{ total || 0 }} 份提交</el-tag>
        </div>
      </el-header>

      <el-main class="page-main">
        <!-- 筛选器 -->
        <el-card class="filter-card">
          <template #header>
            <span>筛选条件</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="6">
              <el-select v-model="filterStatus" placeholder="选择提交状态" clearable @change="loadSubmissions">
                <el-option label="全部状态" value="" />
                <el-option label="已提交" value="SUBMITTED" />
                <el-option label="AI评分中" value="AI_GRADING" />
                <el-option label="AI已评分" value="AI_GRADED" />
                <el-option label="已评阅" value="TEACHER_REVIEWED" />
                <el-option label="已退回" value="RETURNED" />
              </el-select>
            </el-col>
            <el-col :span="6">
              <el-input v-model="searchKeyword" placeholder="搜索学生姓名或学号..." clearable @input="handleSearch">
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </el-col>
            <el-col :span="6">
              <el-select v-model="sortBy" placeholder="选择排序方式" @change="loadSubmissions">
                <el-option label="提交时间（最新）" value="submittedAt_desc" />
                <el-option label="提交时间（最早）" value="submittedAt_asc" />
                <el-option label="AI评分（高到低）" value="aiScore_desc" />
                <el-option label="AI评分（低到高）" value="aiScore_asc" />
                <el-option label="最终评分（高到低）" value="finalScore_desc" />
                <el-option label="最终评分（低到高）" value="finalScore_asc" />
              </el-select>
            </el-col>
            <el-col :span="6">
              <el-button type="primary" @click="exportSubmissions" :icon="Download" style="width: 100%">
                导出数据
              </el-button>
            </el-col>
          </el-row>
        </el-card>

        <!-- 统计卡片 -->
        <el-row :gutter="20" class="stats-row" v-loading="loading && !stats.total">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-label">总提交数</div>
                <div class="stat-value">{{ stats.total || 0 }}</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-label">待评阅</div>
                <div class="stat-value pending">{{ stats.pending || 0 }}</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-label">已评阅</div>
                <div class="stat-value reviewed">{{ stats.reviewed || 0 }}</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-label">平均分</div>
                <div class="stat-value">{{ stats.avgScore ? stats.avgScore.toFixed(1) : '0.0' }}</div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 提交列表 -->
        <el-card class="submissions-card">
          <el-table :data="submissions" stripe v-loading="loading">
            <el-table-column type="index" label="#" width="60" :index="(index) => (currentPage - 1) * pageSize + index + 1" />
            <el-table-column prop="studentName" label="学生姓名" width="120">
              <template #default="{ row }">
                <span>{{ row.studentName || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="studentId" label="学号" width="150">
              <template #default="{ row }">
                <span>{{ row.studentId || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="AI评分" width="100" sortable>
              <template #default="{ row }">
                <span class="score" :class="{ 'has-score': row.aiScore }">
                  {{ row.aiScore != null ? row.aiScore.toFixed(1) : '-' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="最终评分" width="100" sortable>
              <template #default="{ row }">
                <span class="score final" :class="{ 'has-score': row.finalScore }">
                  {{ row.finalScore != null ? row.finalScore.toFixed(1) : '-' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="version" label="版本" width="80">
              <template #default="{ row }">
                v{{ row.version || 1 }}
              </template>
            </el-table-column>
            <el-table-column prop="submittedAt" label="提交时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.submittedAt) }}
              </template>
            </el-table-column>
            <el-table-column prop="reviewedAt" label="评阅时间" width="180">
              <template #default="{ row }">
                {{ row.reviewedAt ? formatDate(row.reviewedAt) : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="240">
              <template #default="{ row }">
                <el-button-group>
                  <el-button size="small" @click="viewSubmission(row)" :icon="View">
                    查看
                  </el-button>
                  <el-button size="small" type="primary" @click="viewAnalysis(row)" :icon="DataAnalysis">
                    分析
                  </el-button>
                  <el-button 
                    size="small" 
                    :type="row.status === 'AI_GRADED' ? 'success' : 'warning'" 
                    @click="gradeSubmission(row)"
                    :icon="Edit"
                  >
                    {{ row.status === 'AI_GRADED' ? '评阅' : '调整' }}
                  </el-button>
                </el-button-group>
              </template>
            </el-table-column>
            <template #empty>
              <el-empty description="暂无提交数据" />
            </template>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
              :pager-count="7"
              background
            />
          </div>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Search, Download, View, DataAnalysis, Edit } from '@element-plus/icons-vue'
import api from '@/utils/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const experiment = ref(null)
const submissions = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)
const filterStatus = ref('')
const searchKeyword = ref('')
const sortBy = ref('submittedAt_desc')

// 统计数据（从后端获取）
const totalStats = ref({
  total: 0,
  pending: 0,
  reviewed: 0,
  avgScore: 0
})

const stats = computed(() => {
  // 如果有后端统计数据，使用后端数据
  if (totalStats.value.total > 0) {
    return totalStats.value
  }
  
  // 否则基于当前页面数据计算
  const pageTotal = submissions.value.length
  const pending = submissions.value.filter(s => s.status === 'AI_GRADED').length
  const reviewed = submissions.value.filter(s => s.status === 'TEACHER_REVIEWED').length
  const scores = submissions.value
    .map(s => s.finalScore || s.aiScore)
    .filter(s => s != null)
  const avgScore = scores.length > 0 ? scores.reduce((a, b) => a + b, 0) / scores.length : 0
  
  return { total: pageTotal, pending, reviewed, avgScore }
})

const goBack = () => {
  // 教师/管理员查看提交列表，返回各自 dashboard
  if (userStore.userRole === 'TEACHER') {
    router.push('/teacher/dashboard')
  } else if (userStore.userRole === 'ADMIN') {
    router.push('/admin/dashboard')
  } else {
    router.push('/dashboard')
  }
}

const getStatusType = (status) => {
  const types = {
    DRAFT: 'info',
    SUBMITTED: 'warning',
    AI_GRADING: 'warning',
    AI_GRADED: 'primary',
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

const loadExperiment = async () => {
  try {
    const res = await api.get(`/experiments/${route.params.experimentId}`)
    experiment.value = res.data?.data
  } catch (error) {
    ElMessage.error('加载实验失败: ' + (error.response?.data?.message || error.message))
    console.error(error)
  }
}

const loadSubmissions = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value
    }
    
    if (filterStatus.value) {
      params.status = filterStatus.value
    }
    
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    
    // 解析排序参数
    if (sortBy.value) {
      const [field, direction] = sortBy.value.split('_')
      params.sort = `${field},${direction}`
    }
    
    const res = await api.get(`/experiments/${route.params.experimentId}/submissions`, { params })
    submissions.value = res.data?.data?.content || []
    total.value = res.data?.data?.totalElements || 0
    
    // 计算统计数据（基于所有数据）
    calculateStats()
  } catch (error) {
    ElMessage.error('加载提交列表失败: ' + (error.response?.data?.message || error.message))
    console.error(error)
  } finally {
    loading.value = false
  }
}

const calculateStats = async () => {
  try {
    // 获取所有提交（不分页）来计算统计
    const res = await api.get(`/experiments/${route.params.experimentId}/submissions`, {
      params: {
        page: 0,
        size: 1000, // 获取足够多的数据
        status: filterStatus.value || undefined
      }
    })
    
    const allSubmissions = res.data?.data?.content || []
    
    totalStats.value = {
      total: allSubmissions.length,
      pending: allSubmissions.filter(s => s.status === 'AI_GRADED').length,
      reviewed: allSubmissions.filter(s => s.status === 'TEACHER_REVIEWED').length,
      avgScore: calculateAvgScore(allSubmissions)
    }
  } catch (error) {
    console.error('计算统计失败:', error)
  }
}

const calculateAvgScore = (submissions) => {
  const scores = submissions
    .map(s => s.finalScore || s.aiScore)
    .filter(s => s != null)
  return scores.length > 0 ? scores.reduce((a, b) => a + b, 0) / scores.length : 0
}
const handleSearch = () => {
  currentPage.value = 1
  loadSubmissions()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadSubmissions()
}

const handlePageChange = () => {
  loadSubmissions()
}

const viewSubmission = (submission) => {
  router.push(`/teacher/submissions/${submission.id}`)
}

const viewAnalysis = (submission) => {
  router.push(`/submissions/${submission.id}/result`)
}

const gradeSubmission = (submission) => {
  router.push(`/teacher/submissions/${submission.id}`)
}

const exportSubmissions = () => {
  ElMessage.info('导出功能开发中')
  // TODO: 实现导出功能
}

onMounted(() => {
  loadExperiment()
  loadSubmissions()
})
</script>

<style lang="scss" scoped>
.experiment-submissions-container {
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

.filter-card {
  margin-bottom: 20px;

  :deep(.el-select) {
    width: 100%;
  }

  :deep(.el-input) {
    width: 100%;
  }
}

.stats-row {
  margin-bottom: 20px;

  .stat-card {
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .stat-content {
      text-align: center;
      padding: 10px;

      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 8px;
      }

      .stat-value {
        font-size: 32px;
        font-weight: 600;
        color: #409eff;

        &.pending {
          color: #e6a23c;
        }

        &.reviewed {
          color: #67c23a;
        }
      }
    }
  }
}

.submissions-card {
  .score {
    font-size: 16px;
    font-weight: 500;
    color: #909399;

    &.has-score {
      color: #409eff;
      font-weight: 600;
    }

    &.final.has-score {
      color: #67c23a;
      font-weight: 700;
      font-size: 18px;
    }
  }

  :deep(.el-table) {
    .el-table__empty-text {
      padding: 40px 0;
    }
  }

  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
    padding: 20px 0;

    :deep(.el-pagination) {
      .el-pagination__total {
        font-weight: 500;
      }

      .el-pagination__sizes {
        .el-select {
          .el-input__wrapper {
            min-width: 100px;
          }
        }
      }

      .el-pager {
        li {
          font-weight: 500;

          &.is-active {
            color: #fff;
            background-color: #409eff;
          }
        }
      }

      .el-pagination__jump {
        margin-left: 12px;

        .el-input__wrapper {
          width: 50px;
        }
      }
    }
  }
}
</style>
