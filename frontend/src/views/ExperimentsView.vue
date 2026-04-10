<template>
  <div class="experiments-container">
    <el-container>
      <el-header class="page-header">
        <div class="header-left">
          <el-button @click="goBack" :icon="ArrowLeft" circle />
          <h1>虚拟实验</h1>
        </div>
        <div class="header-right">
          <el-button v-if="isTeacher" type="primary" @click="showCreateDialog = true">
            <el-icon><Plus /></el-icon>
            创建实验
          </el-button>
        </div>
      </el-header>

      <el-main class="page-main">
        <!-- 筛选区域 -->
        <el-card class="filter-card">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-select v-model="selectedCourse" placeholder="选择课程" clearable @change="loadExperiments">
                <el-option
                  v-for="course in courses"
                  :key="course.id"
                  :label="course.title"
                  :value="course.id"
                />
              </el-select>
            </el-col>
            <el-col :span="8">
              <el-input v-model="searchKeyword" placeholder="搜索实验..." clearable @input="handleSearch">
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </el-col>
          </el-row>
        </el-card>

        <!-- 实验列表 -->
        <div class="experiments-list">
          <el-row :gutter="20">
            <el-col :span="8" v-for="experiment in filteredExperiments" :key="experiment.id">
              <el-card class="experiment-card" @click="viewExperiment(experiment)">
                <template #header>
                  <div class="card-header">
                    <span class="title">{{ experiment.title }}</span>
                    <el-tag :type="getStatusType(experiment.status)" size="small">
                      {{ getStatusText(experiment.status) }}
                    </el-tag>
                  </div>
                </template>
                <div class="card-content">
                  <p class="description">{{ experiment.description || '暂无描述' }}</p>
                  <div class="meta-info">
                    <span><el-icon><Clock /></el-icon> {{ experiment.estimatedMinutes || 0 }}分钟</span>
                    <span><el-icon><Star /></el-icon> {{ experiment.maxScore || 100 }}分</span>
                    <el-tag :type="getDifficultyType(experiment.difficultyLevel)" size="small">
                      {{ getDifficultyText(experiment.difficultyLevel) }}
                    </el-tag>
                  </div>
                  <div class="teacher-info">
                    <el-icon><User /></el-icon>
                    <span>{{ experiment.teacherName || '未知教师' }}</span>
                  </div>
                </div>
                <template #footer v-if="!isTeacher">
                  <el-button type="primary" size="small" @click.stop="startExperiment(experiment)">
                    开始实验
                  </el-button>
                </template>
                <template #footer v-else>
                  <el-button-group>
                    <el-button size="small" @click.stop="editExperiment(experiment)">编辑</el-button>
                    <el-button size="small" @click.stop="viewSubmissions(experiment)">查看提交</el-button>
                  </el-button-group>
                </template>
              </el-card>
            </el-col>
          </el-row>

          <el-empty v-if="filteredExperiments.length === 0" description="暂无实验" />
        </div>
      </el-main>
    </el-container>

    <!-- 创建实验对话框 -->
    <el-dialog v-model="showCreateDialog" title="创建实验" width="700px">
      <el-form :model="experimentForm" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="实验标题" prop="title">
          <el-input v-model="experimentForm.title" placeholder="请输入实验标题" />
        </el-form-item>
        <el-form-item label="所属课程" prop="courseId">
          <el-select v-model="experimentForm.courseId" placeholder="选择课程" style="width: 100%">
            <el-option
              v-for="course in courses"
              :key="course.id"
              :label="course.title"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="实验描述">
          <el-input v-model="experimentForm.description" type="textarea" :rows="3" placeholder="请输入实验描述" />
        </el-form-item>
        <el-form-item label="难度级别">
          <el-select v-model="experimentForm.difficultyLevel" style="width: 100%">
            <el-option label="初级" value="BEGINNER" />
            <el-option label="中级" value="INTERMEDIATE" />
            <el-option label="高级" value="ADVANCED" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预计时长">
              <el-input-number v-model="experimentForm.estimatedMinutes" :min="10" :max="300" />
              <span style="margin-left: 8px">分钟</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="满分分数">
              <el-input-number v-model="experimentForm.maxScore" :min="10" :max="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="AI评分">
          <el-switch v-model="experimentForm.aiGradingEnabled" />
        </el-form-item>
        <el-form-item label="实验指导书">
          <div class="editor-container">
            <el-input v-model="experimentForm.instructionContent" type="textarea" :rows="8" placeholder="请输入实验指导书内容（支持HTML）" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createExperiment">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'

const router = useRouter()
const userStore = useUserStore()

const experiments = ref([])
const courses = ref([])
const selectedCourse = ref('')
const searchKeyword = ref('')
const showCreateDialog = ref(false)
const formRef = ref(null)

const isTeacher = computed(() => userStore.user?.role === 'TEACHER' || userStore.user?.role === 'ADMIN')

const experimentForm = ref({
  title: '',
  description: '',
  courseId: '',
  difficultyLevel: 'INTERMEDIATE',
  estimatedMinutes: 60,
  maxScore: 100,
  aiGradingEnabled: true,
  instructionContent: ''
})

const formRules = {
  title: [{ required: true, message: '请输入实验标题', trigger: 'blur' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }]
}

const filteredExperiments = computed(() => {
  let result = experiments.value
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(e => 
      e.title?.toLowerCase().includes(keyword) || 
      e.description?.toLowerCase().includes(keyword)
    )
  }
  return result
})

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

const goBack = () => {
  if (userStore.userRole === 'TEACHER') {
    router.push('/teacher/dashboard')
  } else if (userStore.userRole === 'ADMIN') {
    router.push('/admin/dashboard')
  } else {
    router.push('/dashboard')
  }
}

const loadCourses = async () => {
  try {
    const res = await api.get('/api/v1/courses')
    courses.value = res.data?.data || []
  } catch (error) {
    console.error('加载课程失败:', error)
  }
}

const loadExperiments = async () => {
  try {
    let url = '/experiments'
    if (selectedCourse.value) {
      url = `/experiments/course/${selectedCourse.value}/published`
    }
    const res = await api.get(url)
    experiments.value = res.data?.data || []
  } catch (error) {
    console.error('加载实验失败:', error)
    experiments.value = []
  }
}

const handleSearch = () => {
  // 搜索由computed属性处理
}

const viewExperiment = (experiment) => {
  router.push(`/experiments/${experiment.id}`)
}

const startExperiment = (experiment) => {
  router.push(`/experiments/${experiment.id}/submit`)
}

const editExperiment = (experiment) => {
  router.push(`/experiments/${experiment.id}/edit`)
}

const viewSubmissions = (experiment) => {
  router.push(`/experiments/${experiment.id}/submissions`)
}

const createExperiment = async () => {
  try {
    await formRef.value.validate()
    const res = await api.post('/experiments', experimentForm.value)
    if (res.data?.code === 200) {
      ElMessage.success('实验创建成功')
      showCreateDialog.value = false
      loadExperiments()
      // 重置表单
      experimentForm.value = {
        title: '',
        description: '',
        courseId: '',
        difficultyLevel: 'INTERMEDIATE',
        estimatedMinutes: 60,
        maxScore: 100,
        aiGradingEnabled: true,
        instructionContent: ''
      }
    }
  } catch (error) {
    ElMessage.error('创建失败: ' + (error.response?.data?.message || error.message))
  }
}

onMounted(() => {
  loadCourses()
  loadExperiments()
})
</script>

<style lang="scss" scoped>
.experiments-container {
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

.filter-card {
  margin-bottom: 20px;
}

.experiments-list {
  .experiment-card {
    margin-bottom: 20px;
    cursor: pointer;
    transition: transform 0.2s, box-shadow 0.2s;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .title {
        font-weight: bold;
        font-size: 16px;
      }
    }

    .card-content {
      .description {
        color: #666;
        font-size: 14px;
        margin-bottom: 12px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .meta-info {
        display: flex;
        gap: 16px;
        align-items: center;
        margin-bottom: 8px;
        font-size: 13px;
        color: #999;

        span {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }

      .teacher-info {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 13px;
        color: #666;
      }
    }
  }
}

.editor-container {
  width: 100%;
}
</style>
