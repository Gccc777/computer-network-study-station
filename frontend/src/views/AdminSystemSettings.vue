<template>
  <div class="admin-system-settings">
    <el-page-header content="系统设置" @back="goBack">
      <template #extra>
        <el-tag type="info">只读配置预览</el-tag>
      </template>
    </el-page-header>

    <el-row :gutter="20" class="settings-row">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>基础健康状态</span>
            </div>
          </template>
          <el-skeleton :loading="loadingHealth" animated>
            <template #template>
              <el-skeleton-item variant="p" style="width: 80%" />
              <el-skeleton-item variant="p" style="width: 60%" />
            </template>
            <template #default>
              <el-descriptions v-if="health" :column="1" border>
                <el-descriptions-item label="服务状态">
                  <el-tag :type="health.systemHealthy ? 'success' : 'danger'">
                    {{ health.systemHealthy ? '健康' : '异常' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="错误率">
                  {{ formatPercent(health.errorRate) }}
                </el-descriptions-item>
                <el-descriptions-item label="应用名称">
                  {{ health.appName || health.service || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="版本号">
                  {{ health.version || '1.0.0' }}
                </el-descriptions-item>
                <el-descriptions-item label="最近检查时间">
                  {{ health.timestamp || '-' }}
                </el-descriptions-item>
              </el-descriptions>
              <div v-else class="empty-text">暂时无法获取健康信息</div>
            </template>
          </el-skeleton>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>运行参数概览</span>
            </div>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="JWT 有效期">
              24 小时
            </el-descriptions-item>
            <el-descriptions-item label="AI 服务模型">
              qwen-plus
            </el-descriptions-item>
            <el-descriptions-item label="Redis 缓存">
              开启
            </el-descriptions-item>
            <el-descriptions-item label="Neo4j 知识图谱">
              开启
            </el-descriptions-item>
            <el-descriptions-item label="限流策略">
              普通接口 100 次/分钟，AI 接口 10 次/分钟
            </el-descriptions-item>
          </el-descriptions>
          <el-alert
            class="hint"
            title="当前页面仅展示关键配置，若需真正修改系统设置，请在后端配置文件或运维平台中调整。"
            type="info"
            :closable="false"
            show-icon
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const health = ref(null)
const loadingHealth = ref(false)

function goBack() {
  router.push('/admin/dashboard')
}

function formatPercent(value) {
  if (value == null) return '-'
  return `${(value * 100).toFixed(2)}%`
}

async function loadHealth() {
  loadingHealth.value = true
  try {
    const res = await api.get('/health/detailed')
    if (res.data.code === 200) {
      health.value = {
        ...res.data.data,
        appName: res.data.data.appName || res.data.data.service,
      }
    } else {
      ElMessage.error(res.data.message || '获取健康状态失败')
    }
  } catch (e) {
    ElMessage.error('无法连接到服务器，健康状态暂不可用')
  } finally {
    loadingHealth.value = false
  }
}

onMounted(() => {
  loadHealth()
})
</script>

<style lang="scss" scoped>
.admin-system-settings {
  padding: 20px;
}

.settings-row {
  margin-top: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.hint {
  margin-top: 16px;
}

.empty-text {
  color: #999;
  font-size: 13px;
}
</style>

