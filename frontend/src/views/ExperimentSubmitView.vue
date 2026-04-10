<template>
  <div class="experiment-submit-container">
    <el-container>
      <el-header class="page-header">
        <div class="header-left">
          <el-button @click="goBack" :icon="ArrowLeft" circle />
          <h1>提交实验报告 - {{ experiment?.title }}</h1>
        </div>
        <div class="header-right">
          <el-tag v-if="submission" type="info">版本 v{{ submission.version }}</el-tag>
        </div>
      </el-header>

      <el-main class="page-main" v-loading="loading">
        <el-row :gutter="20">
          <!-- 左侧：实验指导书 -->
          <el-col :span="10">
            <!-- PDF指导书 -->
            <el-card class="instruction-card" v-if="experiment?.instructionAttachment">
              <template #header>
                <div class="card-header">
                  <span>实验指导书</span>
                  <el-space>
                    <el-button 
                      size="small" 
                      type="primary" 
                      :icon="Download" 
                      @click="downloadPDF"
                    >
                      下载PDF
                    </el-button>
                    <el-button size="small" @click="toggleView">
                      {{ showContent ? '收起' : '展开' }}
                    </el-button>
                  </el-space>
                </div>
              </template>
              <el-collapse-transition>
                <div v-show="showContent" class="pdf-viewer-container">
                  <iframe 
                    :src="getPdfUrl()" 
                    class="pdf-viewer"
                    frameborder="0"
                  ></iframe>
                </div>
              </el-collapse-transition>
            </el-card>

            <!-- 实验模板 -->
            <el-card class="template-card" v-if="experiment?.templateContent">
              <template #header>
                <div class="card-header">
                  <span>报告模板</span>
                  <el-button size="small" type="primary" @click="useTemplate">使用模板</el-button>
                </div>
              </template>
              <div class="template-preview">{{ experiment.templateContent.substring(0, 200) }}...</div>
            </el-card>
          </el-col>

          <!-- 右侧：报告编辑 -->
          <el-col :span="14">
            <el-card class="editor-card">
              <template #header>
                <div class="card-header">
                  <span>实验报告</span>
                  <el-space>
                    <el-button size="small" @click="saveDraft" :loading="saving">保存草稿</el-button>
                    <el-button size="small" type="primary" @click="submitReport" :loading="submitting">提交报告</el-button>
                  </el-space>
                </div>
              </template>
              
              <div class="editor-container">
                <el-input
                  v-model="reportContent"
                  type="textarea"
                  :rows="20"
                  placeholder="请输入实验报告内容（支持HTML格式）..."
                />
              </div>

              <!-- 附件上传 -->
              <div class="attachment-section">
                <h4>附件上传</h4>
                <el-upload
                  class="attachment-upload"
                  :action="uploadUrl"
                  :headers="uploadHeaders"
                  :on-success="handleUploadSuccess"
                  :on-error="handleUploadError"
                  :on-remove="handleRemoveAttachment"
                  :file-list="attachments"
                  :disabled="!submission?.id"
                >
                  <el-button size="small" :disabled="!submission?.id">
                    <el-icon><Upload /></el-icon>
                    上传附件
                  </el-button>
                  <template #tip>
                    <div class="el-upload__tip">
                      {{ submission?.id ? '支持 PDF、DOC、图片等格式，单个文件不超过50MB' : '请先保存草稿后再上传附件' }}
                    </div>
                  </template>
                </el-upload>
              </div>
            </el-card>

            <!-- 评分结果 -->
            <el-card class="result-card" v-if="submission && (submission.status === 'AI_GRADED' || submission.status === 'TEACHER_REVIEWED') && (submission.aiScore || submission.finalScore)">
              <template #header>
                <div class="card-header">
                  <span>评分结果</span>
                  <el-button 
                    v-if="submission.aiScore" 
                    size="small" 
                    type="primary" 
                    @click="viewDetailedAnalysis"
                  >
                    查看详细分析
                  </el-button>
                </div>
              </template>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="AI评分" v-if="submission.aiScore">
                  <span class="score">{{ submission.aiScore }}</span> 分
                </el-descriptions-item>
                <el-descriptions-item label="最终评分" v-if="submission.finalScore">
                  <span class="score final">{{ submission.finalScore }}</span> 分
                </el-descriptions-item>
              </el-descriptions>
              <div class="feedback-section" v-if="submission.aiFeedback">
                <h4>AI评语</h4>
                <p>{{ submission.aiFeedback }}</p>
              </div>
              <div class="feedback-section" v-if="submission.teacherFeedback">
                <h4>教师评语</h4>
                <p>{{ submission.teacherFeedback }}</p>
              </div>
            </el-card>
            
            <!-- AI评分进行中提示 -->
            <el-card class="ai-processing-card" v-if="submission && (submission.status === 'SUBMITTED' || submission.status === 'AI_GRADING')">
              <template #header>
                <span>AI评分中</span>
              </template>
              <el-alert
                title="AI正在分析您的实验报告"
                type="info"
                description="这通常需要5-10秒，请稍候..."
                :closable="false"
                show-icon
              />
              <div style="margin-top: 16px; text-align: center;">
                <el-button @click="loadSubmission" :loading="loading">刷新查看结果</el-button>
              </div>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const submitting = ref(false)
const experiment = ref(null)
const submission = ref(null)
const reportContent = ref('')
const attachments = ref([])
const showContent = ref(true)

const uploadUrl = computed(() => {
  if (!submission.value?.id) return ''
  return `/api/experiments/submissions/${submission.value.id}/attachments`
})

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const goBack = () => {
  // 返回实验详情，再由实验详情或上层决定回到哪个首页
  router.push(`/experiments/${route.params.id}`)
}

const toggleView = () => {
  showContent.value = !showContent.value
}

const getPdfUrl = () => {
  if (!experiment.value?.instructionAttachment) return ''
  const filename = experiment.value.instructionAttachment.split('/').pop()
  return `/api/experiments/instructions/${filename}`
}

const downloadPDF = () => {
  const url = getPdfUrl()
  if (url) {
    window.open(url, '_blank')
  }
}

const useTemplate = () => {
  if (reportContent.value) {
    ElMessageBox.confirm('使用模板将覆盖当前内容，是否继续？', '提示', {
      type: 'warning'
    }).then(() => {
      reportContent.value = experiment.value.templateContent
    }).catch(() => {})
  } else {
    reportContent.value = experiment.value.templateContent
  }
}

const loadExperiment = async () => {
  try {
    const res = await api.get(`/experiments/${route.params.id}`)
    experiment.value = res.data?.data
  } catch (error) {
    ElMessage.error('加载实验失败')
    console.error(error)
  }
}

const loadSubmission = async () => {
  try {
    const res = await api.get(`/experiments/${route.params.id}/my-submission`)
    if (res.data?.data) {
      submission.value = res.data.data
      reportContent.value = submission.value.reportContent || ''
      attachments.value = submission.value.attachments?.map(a => ({
        name: a.originalName,
        url: a.downloadUrl
      })) || []
      
      // 调试日志
      console.log('=== 提交数据已加载 ===')
      console.log('提交ID:', submission.value.id)
      console.log('状态:', submission.value.status)
      console.log('AI评分:', submission.value.aiScore)
      console.log('AI反馈:', submission.value.aiFeedback?.substring(0, 100))
      console.log('最终评分:', submission.value.finalScore)
      console.log('==================')
    }
  } catch (error) {
    console.error('加载提交失败:', error)
  }
}

const saveDraft = async () => {
  saving.value = true
  try {
    const res = await api.post('/experiments/submissions', {
      experimentId: route.params.id,
      reportContent: reportContent.value,
      isDraft: true
    })
    if (res.data?.code === 200) {
      submission.value = res.data.data
      ElMessage.success('草稿已保存')
    }
  } catch (error) {
    ElMessage.error('保存失败: ' + (error.response?.data?.message || error.message))
  } finally {
    saving.value = false
  }
}

const submitReport = async () => {
  if (!reportContent.value.trim()) {
    ElMessage.warning('请输入实验报告内容')
    return
  }

  try {
    await ElMessageBox.confirm('提交后将无法修改，是否确认提交？', '确认提交', {
      type: 'warning',
      confirmButtonText: '确认提交',
      cancelButtonText: '取消'
    })

    submitting.value = true
    const res = await api.post('/experiments/submissions', {
      experimentId: route.params.id,
      reportContent: reportContent.value,
      isDraft: false
    })
    if (res.data?.code === 200) {
      submission.value = res.data.data
      ElMessage.success('报告已提交，AI正在评分中...')
      
      // 轮询检查AI评分结果（最多检查6次，每次5秒）
      let attempts = 0
      const maxAttempts = 6
      const checkInterval = setInterval(async () => {
        attempts++
        await loadSubmission()
        
        // 检查状态是否为AI_GRADED或TEACHER_REVIEWED，或者有AI评分
        if (submission.value && (submission.value.status === 'AI_GRADED' || submission.value.status === 'TEACHER_REVIEWED' || submission.value.aiScore)) {
          clearInterval(checkInterval)
          ElMessage.success('AI评分完成！')
        } else if (attempts >= maxAttempts) {
          clearInterval(checkInterval)
          ElMessage.info('AI评分需要更长时间，请稍后手动刷新查看')
        }
      }, 5000)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('提交失败: ' + (error.response?.data?.message || error.message))
    }
  } finally {
    submitting.value = false
  }
}

const viewDetailedAnalysis = () => {
  if (submission.value?.id) {
    router.push(`/submissions/${submission.value.id}/result`)
  }
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    ElMessage.success('附件上传成功')
    loadSubmission()  // 重新加载提交信息以更新附件列表
  } else {
    ElMessage.error('上传失败: ' + response.message)
  }
}

const handleUploadError = (error) => {
  ElMessage.error('上传失败')
  console.error(error)
}

const handleRemoveAttachment = async (file) => {
  // 如果文件有uid，说明是刚上传的，从attachments中找到对应的附件ID
  const attachment = submission.value?.attachments?.find(a => a.originalName === file.name)
  if (attachment) {
    try {
      await api.delete(`/experiments/attachments/${attachment.id}`)
      ElMessage.success('附件已删除')
      await loadSubmission()  // 重新加载以更新列表
    } catch (error) {
      ElMessage.error('删除失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

onMounted(async () => {
  loading.value = true
  await loadExperiment()
  await loadSubmission()
  loading.value = false
})
</script>

<style lang="scss" scoped>
.experiment-submit-container {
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
  height: calc(100vh - 60px);
  overflow-y: auto;
}

.instruction-card, .template-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .pdf-viewer-container {
    width: 100%;
    height: 600px;
    background: #f5f5f5;
    border-radius: 4px;
    overflow: hidden;

    .pdf-viewer {
      width: 100%;
      height: 100%;
      border: none;
    }
  }

  .template-preview {
    color: #666;
    font-size: 13px;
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
    height: 600px;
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

.editor-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .editor-container {
    margin-bottom: 20px;
  }

  .attachment-section {
    border-top: 1px solid #eee;
    padding-top: 16px;

    h4 {
      margin-bottom: 12px;
      font-size: 14px;
    }
  }
}

.result-card, .ai-processing-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .score {
    font-size: 24px;
    font-weight: bold;
    color: #409eff;

    &.final {
      color: #67c23a;
    }
  }

  .feedback-section {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #eee;

    h4 {
      margin-bottom: 8px;
      font-size: 14px;
    }

    p {
      color: #666;
      line-height: 1.6;
    }
  }
}

.ai-processing-card {
  margin-bottom: 20px;
}
</style>
