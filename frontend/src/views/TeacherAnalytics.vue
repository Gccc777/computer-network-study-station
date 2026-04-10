<template>
  <div class="teacher-analytics-container">
    <el-container>
      <el-header class="page-header">
        <div class="header-left">
          <el-button @click="goBack" :icon="ArrowLeft" circle />
          <h1>班级数据分析</h1>
        </div>
      </el-header>

      <el-main class="page-main">
        <!-- 统计卡片 -->
        <el-row :gutter="20" class="stats-row">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <el-icon class="stat-icon" :size="40"><User /></el-icon>
                <div class="stat-info">
                  <div class="stat-value">{{ analytics.totalStudents || 0 }}</div>
                  <div class="stat-label">学生总数</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <el-icon class="stat-icon" :size="40"><TrendCharts /></el-icon>
                <div class="stat-info">
                  <div class="stat-value">{{ analytics.averageProgress || 0 }}%</div>
                  <div class="stat-label">平均进度</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <el-icon class="stat-icon" :size="40"><Document /></el-icon>
                <div class="stat-info">
                  <div class="stat-value">{{ analytics.completedExperiments || 0 }}</div>
                  <div class="stat-label">完成实验数</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <el-icon class="stat-icon" :size="40"><Star /></el-icon>
                <div class="stat-info">
                  <div class="stat-value">{{ analytics.averageScore || 0 }}</div>
                  <div class="stat-label">平均分数</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 阶段测试看板 -->
        <el-card class="chapter-quiz-card">
          <template #header>
            <div class="card-header">
              <span>阶段测试看板（按章节）</span>
              <el-tag type="info">{{ normalizedChapterQuizOverview.length }} 个章节</el-tag>
            </div>
          </template>

          <el-row :gutter="20" class="quiz-summary-row">
            <el-col :span="6">
              <div class="quiz-summary-item">
                <div class="quiz-summary-label">测验提交次数</div>
                <div class="quiz-summary-value">{{ chapterQuizSummary.totalAttempts }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quiz-summary-item">
                <div class="quiz-summary-label">章节参与人次</div>
                <div class="quiz-summary-value">{{ chapterQuizSummary.participants }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quiz-summary-item">
                <div class="quiz-summary-label">全局平均分</div>
                <div class="quiz-summary-value">{{ chapterQuizSummary.avgScore.toFixed(1) }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quiz-summary-item warning">
                <div class="quiz-summary-label">低于60分章节</div>
                <div class="quiz-summary-value">{{ chapterQuizSummary.weakChapters }}</div>
              </div>
            </el-col>
          </el-row>

          <el-table :data="normalizedChapterQuizOverview" stripe>
            <el-table-column prop="chapterTitle" label="章节" min-width="240" />
            <el-table-column prop="attemptCount" label="提交次数" width="110" />
            <el-table-column prop="participantCount" label="参与人数" width="110" />
            <el-table-column label="平均分" width="120">
              <template #default="{ row }">
                <el-tag :type="row.averageScore >= 80 ? 'success' : row.averageScore >= 60 ? 'warning' : 'danger'">
                  {{ Number(row.averageScore || 0).toFixed(1) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="通过率" width="120">
              <template #default="{ row }">
                {{ Number(row.passRate || 0).toFixed(1) }}%
              </template>
            </el-table-column>
            <el-table-column prop="lowScoreCount" label="低分次数(<60)" width="130" />
            <el-table-column label="最近提交时间" min-width="180">
              <template #default="{ row }">
                {{ row.latestSubmitAt ? new Date(row.latestSubmitAt).toLocaleString() : '-' }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <el-card class="chapter-quiz-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>学生薄弱章节明细</span>
              <el-tag type="danger">{{ normalizedChapterQuizWeaknesses.length }} 条</el-tag>
            </div>
          </template>

          <el-table :data="normalizedChapterQuizWeaknesses" stripe>
            <el-table-column prop="username" label="学生" width="140" />
            <el-table-column prop="chapterTitle" label="薄弱章节" min-width="220" />
            <el-table-column label="最近得分" width="120">
              <template #default="{ row }">
                <el-tag :type="(row.latestScore || 0) >= 60 ? 'warning' : 'danger'">
                  {{ row.latestScore ?? '-' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="attemptCount" label="尝试次数" width="110" />
            <el-table-column label="掌握状态" width="130">
              <template #default="{ row }">
                <el-tag :type="row.masteryStatus === 'MASTERED' ? 'success' : row.masteryStatus === 'IMPROVING' ? 'warning' : 'danger'">
                  {{ row.masteryStatus === 'MASTERED' ? '已掌握' : row.masteryStatus === 'IMPROVING' ? '巩固中' : '薄弱' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="最近测验时间" min-width="180">
              <template #default="{ row }">
                {{ row.lastAttemptAt ? new Date(row.lastAttemptAt).toLocaleString() : '-' }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <!-- 问题学生列表 -->
        <el-card class="students-card">
          <template #header>
            <div class="card-header">
              <span>需要关注的学生</span>
              <el-tag type="warning">{{ focusedStudents.length }} 人</el-tag>
            </div>
          </template>
          <el-table :data="focusedStudents" stripe>
            <el-table-column prop="studentName" label="姓名" width="120" />
            <el-table-column prop="studentNumber" label="学号" width="180" />
            <el-table-column label="问题章节" min-width="320">
              <template #default="{ row }">
                <el-tag v-for="chapter in row.issueChapters" :key="chapter" type="warning" size="small" style="margin-right: 4px">
                  {{ chapter }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, User, TrendCharts, Document, Star } from '@element-plus/icons-vue'
import api from '@/utils/api'

const router = useRouter()

const analytics = ref({})
const problematicStudents = ref([])
const chapterQuizOverview = ref([])
const chapterQuizWeaknesses = ref([])

const NETWORK_CHAPTER_TITLE_MAP = new Map([
  [1, '概述'],
  [2, '物理层'],
  [3, '数据链路层'],
  [4, '网络层'],
  [5, '传输层'],
  [6, '应用层']
])

const SECURITY_CHAPTER_TITLE_MAP = new Map([
  [1, '绪论'],
  [2, '密码技术(1)——古典密码'],
  [3, '密码技术(2)——对称加密技术'],
  [4, '密码技术(3)——公钥密码技术'],
  [5, '消息认证'],
  [6, '实体认证'],
  [7, '密钥管理'],
  [8, '网络层安全-IPSec'],
  [9, '传输层安全'],
  [10, '电子邮件安全'],
  [11, '电子商务安全协议-SET']
])

const toArabicNumber = (value) => {
  if (!value) return null
  if (/^\d+$/.test(value)) return Number(value)

  const map = {
    一: 1,
    二: 2,
    三: 3,
    四: 4,
    五: 5,
    六: 6,
    七: 7,
    八: 8,
    九: 9,
    十: 10
  }

  if (value === '十') return 10
  if (value.startsWith('十')) return 10 + (map[value[1]] || 0)
  if (value.endsWith('十')) return (map[value[0]] || 0) * 10
  if (value.includes('十')) {
    const [left, right] = value.split('十')
    return (map[left] || 0) * 10 + (map[right] || 0)
  }

  return map[value] || null
}

const parseChapterInfo = (rawTitle) => {
  const title = String(rawTitle || '').trim()
  if (!title) return { number: null, title: '' }

  const cleaned = title
    .replace(/[?？]+/g, ' ')
    .replace(/[\s_\-]+/g, ' ')
    .trim()

  const cnMatch = cleaned.match(/^第\s*([0-9一二三四五六七八九十]+)\s*章\s*(.*)$/i)
  if (cnMatch) {
    const chapterNo = toArabicNumber(cnMatch[1])
    const suffix = (cnMatch[2] || '').replace(/^[:：]/, '').trim()
    if (!chapterNo) return { number: null, title: cleaned }
    return { number: chapterNo, title: suffix }
  }

  const enMatch = cleaned.match(/^chapter\s*([0-9]+)\s*(.*)$/i)
  if (enMatch) {
    const chapterNo = Number(enMatch[1])
    const suffix = (enMatch[2] || '').replace(/^[:：]/, '').trim()
    return { number: chapterNo, title: suffix }
  }

  const numberMatch = cleaned.match(/([0-9]{1,2})/)
  if (numberMatch) {
    const chapterNo = Number(numberMatch[1])
    const suffix = cleaned.replace(numberMatch[0], '').replace(/^[:：]/, '').trim()
    return { number: chapterNo, title: suffix }
  }

  return { number: null, title: cleaned }
}

const detectCourseType = (rawTitle, parsedTitle) => {
  const text = `${String(rawTitle || '')} ${String(parsedTitle || '')}`
  if (/安全|密码|认证|密钥|IPSec|SET/i.test(text)) {
    return 'security'
  }
  return 'network'
}

const formatChapterTitle = (rawTitle) => {
  const parsed = parseChapterInfo(rawTitle)
  if (!parsed.number) {
    return parsed.title || '未命名章节'
  }

  const courseType = detectCourseType(rawTitle, parsed.title)
  const chapterMap = courseType === 'security' ? SECURITY_CHAPTER_TITLE_MAP : NETWORK_CHAPTER_TITLE_MAP
  const resolvedTitle = chapterMap.get(parsed.number) || parsed.title || '未命名'
  return `第${parsed.number}章 ${resolvedTitle}`
}

const normalizedChapterQuizOverview = computed(() => {
  return chapterQuizOverview.value.map(item => ({
    ...item,
    chapterTitle: formatChapterTitle(item.chapterTitle)
  }))
})

const normalizedChapterQuizWeaknesses = computed(() => {
  return chapterQuizWeaknesses.value.map(item => ({
    ...item,
    chapterTitle: formatChapterTitle(item.chapterTitle)
  }))
})

const chapterQuizSummary = computed(() => {
  const rows = normalizedChapterQuizOverview.value
  const totalAttempts = rows.reduce((sum, item) => sum + (item.attemptCount || 0), 0)
  const participants = rows.reduce((sum, item) => sum + (item.participantCount || 0), 0)
  const weightedScore = rows.reduce((sum, item) => {
    const attempts = item.attemptCount || 0
    return sum + (item.averageScore || 0) * attempts
  }, 0)
  const avgScore = totalAttempts > 0 ? weightedScore / totalAttempts : 0
  const weakChapters = rows.filter(item => (item.averageScore || 0) < 60).length

  return {
    totalAttempts,
    participants,
    avgScore,
    weakChapters
  }
})

const focusedStudents = computed(() => {
  const studentMap = new Map()

  for (const item of problematicStudents.value) {
    const key = item.studentId || item.studentName
    if (!key) continue
    if (!studentMap.has(key)) {
      studentMap.set(key, {
        studentName: item.studentName || '-',
        studentNumber: item.studentNumber || '-',
        issueChapters: new Set((item.weakKnowledgePoints || []).map(chapter => formatChapterTitle(chapter)))
      })
    } else {
      const current = studentMap.get(key)
      ;(item.weakKnowledgePoints || []).forEach(chapter => current.issueChapters.add(formatChapterTitle(chapter)))
      if ((!current.studentNumber || current.studentNumber === '-') && item.studentNumber) {
        current.studentNumber = item.studentNumber
      }
    }
  }

  for (const item of normalizedChapterQuizWeaknesses.value) {
    const key = item.userId || item.username
    if (!key) continue
    if (!studentMap.has(key)) {
      studentMap.set(key, {
        studentName: item.username || '-',
        studentNumber: '-',
        issueChapters: new Set(item.chapterTitle ? [item.chapterTitle] : [])
      })
    } else if (item.chapterTitle) {
      studentMap.get(key).issueChapters.add(item.chapterTitle)
    }
  }

  return Array.from(studentMap.values())
    .map(item => ({
      studentName: item.studentName,
      studentNumber: item.studentNumber,
      issueChapters: Array.from(item.issueChapters)
    }))
    .filter(item => item.issueChapters.length > 0)
})

const goBack = () => router.push('/teacher/dashboard')

const loadAnalytics = async () => {
  try {
    const params = {}
    
    const res = await api.get('/api/data-analysis/class-statistics', { params })
    analytics.value = res.data?.data || {}
    
    // 加载问题学生
    const studentsRes = await api.get('/api/data-analysis/problematic-students', { params })
    problematicStudents.value = studentsRes.data?.data || []

    const chapterQuizRes = await api.get('/api/data-analysis/chapter-quiz-overview', { params })
    chapterQuizOverview.value = chapterQuizRes.data?.data || []

    const weakRes = await api.get('/api/data-analysis/chapter-quiz-weaknesses', {
      params: {
        onlyWeak: true
      }
    })
    chapterQuizWeaknesses.value = weakRes.data?.data || []
  } catch (error) {
    console.error('加载分析数据失败:', error)
  }
}

onMounted(() => {
  loadAnalytics()
})
</script>

<style lang="scss" scoped>
.teacher-analytics-container {
  height: 100vh;
  background: #f5f7fa;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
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

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  .stat-content {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .stat-icon {
    color: #f5576c;
  }

  .stat-info {
    .stat-value {
      font-size: 24px;
      font-weight: bold;
      color: #333;
    }

    .stat-label {
      font-size: 14px;
      color: #666;
    }
  }
}

.chapter-quiz-card {
  margin-bottom: 20px;
}

.quiz-summary-row {
  margin-bottom: 16px;
}

.quiz-summary-item {
  background: #f7f9fc;
  border: 1px solid #e4e7ed;
  border-radius: 10px;
  padding: 14px;

  &.warning {
    border-color: #f8d7da;
    background: #fff6f7;
  }

  .quiz-summary-label {
    color: #606266;
    font-size: 13px;
    margin-bottom: 8px;
  }

  .quiz-summary-value {
    font-size: 24px;
    font-weight: bold;
    color: #303133;
  }
}

.students-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
