<template>
  <div class="knowledge-graph-view">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button text @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <h1>知识图谱</h1>
      </div>
      <div class="header-right">
        <div class="course-switcher" role="tablist" aria-label="课程切换">
          <el-button
            v-for="course in courses"
            :key="course.id"
            :type="currentCourseId === course.id ? 'primary' : 'default'"
            :plain="currentCourseId !== course.id"
            size="large"
            class="course-switch-btn"
            @click="handleCourseChange(course.id)"
          >
            {{ course.name }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- 图谱容器 -->
    <div class="graph-container">
      <KnowledgeGraph
        v-if="currentCourseId"
        :course-id="currentCourseId"
        @node-click="handleNodeClick"
        @start-learning="handleStartLearning"
      />
      <el-empty v-else description="请选择一个课程查看知识图谱" />
    </div>

    <!-- 图例 -->
    <div class="graph-legend">
      <h4>图例</h4>
      <div class="legend-items">
        <div class="legend-item">
          <span class="legend-color chapter"></span>
          <span>章节</span>
        </div>
        <div class="legend-item">
          <span class="legend-color topic"></span>
          <span>主题</span>
        </div>
        <div class="legend-item">
          <span class="legend-color concept"></span>
          <span>概念</span>
        </div>
        <div class="legend-item">
          <span class="legend-color skill"></span>
          <span>技能</span>
        </div>
        <div class="legend-item">
          <span class="legend-color completed"></span>
          <span>已完成</span>
        </div>
      </div>
      <div class="legend-edges">
        <div class="legend-item">
          <span class="legend-line prerequisite"></span>
          <span>前序关系</span>
        </div>
        <div class="legend-item">
          <span class="legend-line related"></span>
          <span>关联关系</span>
        </div>
        <div class="legend-item">
          <span class="legend-line part-of"></span>
          <span>包含关系</span>
        </div>
        <div class="legend-item">
          <span class="legend-line inference"></span>
          <span>推理关系</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import KnowledgeGraph from '@/components/KnowledgeGraph.vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 课程列表
const courses = ref([
  { id: 'computer-networks', name: '计算机网络（完整）' },
  { id: 'information-security', name: '信息安全（完整）' },
])

const currentCourseId = ref('computer-networks')

function goBack() {
  if (userStore.userRole === 'TEACHER') {
    router.push('/teacher/dashboard')
  } else if (userStore.userRole === 'ADMIN') {
    router.push('/admin/dashboard')
  } else {
    router.push('/dashboard')
  }
}

function handleCourseChange(courseId) {
  currentCourseId.value = courseId
}

function handleNodeClick(node) {
  handleStartLearning(node)
}

function handleStartLearning(node) {
  const label = node.label || node.title || ''
  const chapterMatch = label.match(/第(\d+)章/)
  const numMatch = label.match(/^(\d+)\./)
  const chapterNum = chapterMatch ? parseInt(chapterMatch[1]) : (numMatch ? parseInt(numMatch[1]) : null)

  if (chapterNum) {
    router.push({
      path: `/courses/${currentCourseId.value}`,
      query: { chapter: chapterNum }
    })
  } else {
    ElMessage.info(`开始学习: ${label}`)
  }
}

onMounted(() => {
  // 可以从路由参数获取课程ID
  const courseId = router.currentRoute.value.params.courseId
  if (courseId) {
    currentCourseId.value = courseId
  }
})
</script>

<style lang="scss" scoped>
.knowledge-graph-view {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #eee;
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
    
    h1 {
      margin: 0;
      font-size: 20px;
      font-weight: 500;
    }
  }

  .header-right {
    display: flex;
    align-items: center;
  }

  .course-switcher {
    display: flex;
    gap: 10px;
  }

  .course-switch-btn {
    min-width: 170px;
    font-weight: 600;
    border-radius: 10px;
  }
}

@media (max-width: 768px) {
  .page-header {
    padding: 12px;
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;

    .course-switcher {
      width: 100%;
    }

    .course-switch-btn {
      flex: 1;
      min-width: 0;
      font-size: 13px;
      padding: 8px 10px;
    }
  }
}

.graph-container {
  flex: 1;
  position: relative;
  overflow: hidden;
}

.graph-legend {
  position: absolute;
  bottom: 20px;
  right: 20px;
  background: #fff;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  z-index: 5;
  
  h4 {
    margin: 0 0 12px;
    font-size: 14px;
    color: #303133;
  }
  
  .legend-items,
  .legend-edges {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
  }
  
  .legend-edges {
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid #eee;
  }
  
  .legend-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #606266;
  }
  
  .legend-color {
    width: 16px;
    height: 16px;
    border-radius: 50%;
    
    &.chapter { background: #E6A23C; }
    &.topic { background: #67C23A; }
    &.concept { background: #409EFF; }
    &.skill { background: #F56C6C; }
    &.completed { background: #67C23A; border: 2px solid #67C23A; }
  }
  
  .legend-line {
    width: 24px;
    height: 2px;
    
    &.prerequisite { background: #409EFF; }
    &.related { 
      background: repeating-linear-gradient(
        90deg,
        #67C23A,
        #67C23A 4px,
        transparent 4px,
        transparent 8px
      );
    }
    &.part-of { background: #E6A23C; }
    &.inference { 
      background: repeating-linear-gradient(
        90deg,
        #909399,
        #909399 2px,
        transparent 2px,
        transparent 6px
      );
    }
  }
}
</style>
