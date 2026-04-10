<template>
  <div class="admin-system-logs">
    <el-page-header content="系统日志与监控" @back="goBack" />

    <el-row :gutter="20" class="top-row">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>请求统计</span>
              <el-button text size="small" @click="loadStats">刷新</el-button>
            </div>
          </template>
          <el-skeleton :loading="loadingStats" animated>
            <template #template>
              <el-skeleton-item variant="p" style="width: 80%" />
              <el-skeleton-item variant="p" style="width: 60%" />
            </template>
            <template #default>
              <el-descriptions v-if="stats" :column="1" border>
                <el-descriptions-item label="总请求数">
                  {{ stats.totalRequests }}
                </el-descriptions-item>
                <el-descriptions-item label="失败请求数">
                  {{ stats.failedRequests }}
                </el-descriptions-item>
                <el-descriptions-item label="错误率">
                  {{ formatPercent(stats.errorRate) }}
                </el-descriptions-item>
                <el-descriptions-item label="更新时间">
                  {{ stats.timestamp }}
                </el-descriptions-item>
              </el-descriptions>
              <div v-else class="empty-text">暂无统计数据</div>
            </template>
          </el-skeleton>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>错误类型统计</span>
              <el-button text size="small" @click="loadMonitoring">刷新</el-button>
            </div>
          </template>
          <el-skeleton :loading="loadingMonitoring" animated>
            <template #template>
              <el-skeleton-item variant="p" style="width: 80%" />
              <el-skeleton-item variant="p" style="width: 60%" />
            </template>
            <template #default>
              <el-table
                v-if="errorStatsList.length"
                :data="errorStatsList"
                size="small"
                style="width: 100%"
              >
                <el-table-column prop="type" label="错误类型" />
                <el-table-column prop="count" label="次数" width="120" />
              </el-table>
              <div v-else class="empty-text">最近周期内没有记录到错误。</div>
            </template>
          </el-skeleton>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="bottom-card">
      <template #header>
        <div class="card-header">
          <span>端点响应时间统计</span>
          <el-button text size="small" @click="loadMonitoring">刷新</el-button>
        </div>
      </template>
      <el-skeleton :loading="loadingMonitoring" animated>
        <template #template>
          <el-skeleton-item variant="p" style="width: 90%" />
          <el-skeleton-item variant="p" style="width: 80%" />
        </template>
        <template #default>
          <el-table
            v-if="responseTimeList.length"
            :data="responseTimeList"
            size="small"
            style="width: 100%"
          >
            <el-table-column prop="endpoint" label="端点" min-width="260" />
            <el-table-column prop="count" label="请求数" width="100" />
            <el-table-column prop="average" label="平均(ms)" width="120" />
            <el-table-column prop="max" label="最大(ms)" width="120" />
            <el-table-column prop="min" label="最小(ms)" width="120" />
          </el-table>
          <div v-else class="empty-text">暂时没有收集到响应时间统计数据。</div>
        </template>
      </el-skeleton>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const stats = ref(null)
const monitoring = ref(null)
const loadingStats = ref(false)
const loadingMonitoring = ref(false)

const errorStatsList = ref([])
const responseTimeList = ref([])

function goBack() {
  router.push('/admin/dashboard')
}

function formatPercent(value) {
  if (value == null) return '-'
  return `${(value * 100).toFixed(2)}%`
}

async function loadStats() {
  loadingStats.value = true
  try {
    const res = await api.get('/health/stats')
    if (res.data.code === 200) {
      stats.value = res.data.data
    } else {
      ElMessage.error(res.data.message || '获取统计信息失败')
    }
  } catch (e) {
    ElMessage.error('无法获取统计信息')
  } finally {
    loadingStats.value = false
  }
}

async function loadMonitoring() {
  loadingMonitoring.value = true
  try {
    const res = await api.get('/health/monitoring')
    if (res.data.code === 200) {
      monitoring.value = res.data.data
      const errorStats = monitoring.value.errorStats || {}
      errorStatsList.value = Object.keys(errorStats).map((k) => ({
        type: k,
        count: errorStats[k],
      }))

      const responseStats = monitoring.value.responseTimeStats || {}
      responseTimeList.value = Object.keys(responseStats).map((endpoint) => ({
        endpoint,
        count: responseStats[endpoint].count,
        average: responseStats[endpoint].average,
        max: responseStats[endpoint].max,
        min: responseStats[endpoint].min,
      }))
    } else {
      ElMessage.error(res.data.message || '获取监控信息失败')
    }
  } catch (e) {
    ElMessage.error('无法获取监控信息')
  } finally {
    loadingMonitoring.value = false
  }
}

onMounted(() => {
  loadStats()
  loadMonitoring()
})
</script>

<style lang="scss" scoped>
.admin-system-logs {
  padding: 20px;
}

.top-row {
  margin-top: 20px;
}

.bottom-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.empty-text {
  color: #999;
  font-size: 13px;
}
</style>

