<template>
  <div class="course-detail-container">
    <el-container>
      <el-header class="detail-header">
        <div class="header-left">
          <el-button :icon="ArrowLeft" @click="goBack" circle />
          <h1>{{ courseData.title }}</h1>
        </div>
      </el-header>

      <el-container>
        <!-- 章节列表侧边栏 -->
        <el-aside width="280px" class="chapter-aside">
          <div class="chapter-list-header">
            <h3>课程章节</h3>
            <span class="chapter-count">共 {{ chapters.length }} 章</span>
          </div>
          <el-scrollbar height="calc(100vh - 140px)">
            <div class="chapter-list">
              <div
                v-for="(chapter, index) in chapters"
                :key="chapter.id"
                :class="['chapter-item', { active: currentChapter?.id === chapter.id }]"
                @click="selectChapter(chapter)"
              >
                <div class="chapter-index">{{ index + 1 }}</div>
                <div class="chapter-info">
                  <div class="chapter-title">{{ chapter.title }}</div>
                </div>
              </div>
            </div>
          </el-scrollbar>
        </el-aside>

        <!-- 主内容区域 -->
        <el-main class="content-main">
          <template v-if="currentChapter">
            <div class="content-header">
              <h2>{{ currentChapter.title }}</h2>
            </div>

            <!-- 标签页切换 -->
            <el-tabs v-model="activeTab" class="content-tabs">
              <!-- 教材内容 -->
              <el-tab-pane label="教材内容" name="content">
                <div class="pdf-container" v-if="currentChapter.pdfUrl">
                  <iframe :key="currentChapter.id" :src="currentChapter.pdfUrl + '?t=' + cacheKey" class="pdf-viewer"></iframe>
                </div>
                <el-empty v-else description="该章节暂无教材" />
              </el-tab-pane>

              <!-- 动图演示 -->
              <el-tab-pane label="动图演示" name="animation">
                <div class="animation-section">
                  <ProtocolEncapsulationDemo v-if="showProtocolDemo" />
                  <BitSignalEncodingDemo v-else-if="showBitEncodingDemo" />
                  <SwitchMacLearningDemo v-else-if="showSwitchMacDemo" />
                  <NetworkLayerDemoPanel v-else-if="showNetworkLayerDemo" />
                  <TcpConnectionLifecycleDemo v-else-if="showTcpLifecycleDemo" />
                  <HttpPageLoadDemo v-else-if="showHttpPageLoadDemo" />
                  <IpsecSecurityDemo v-else-if="showIpsecDemo" />
                  <TransportLayerSecurityDemo v-else-if="showTlsDemo" />
                  <el-empty v-else description="本章暂无动图演示，后续会逐章补充。" />
                </div>
              </el-tab-pane>

              <!-- 阶段测试 -->
              <el-tab-pane label="阶段测试" name="quiz">
                <div class="quiz-section">
                  <div class="quiz-header">
                    <h3>{{ currentChapter.title }} - 阶段测试</h3>
                    <p>完成以下测试题，检验本章学习效果</p>
                    <el-radio-group v-model="assessmentMode" size="small" style="margin-top: 10px;">
                      <el-radio-button label="checkin">知识掌握打卡</el-radio-button>
                      <el-radio-button label="quiz">题目测试</el-radio-button>
                    </el-radio-group>
                  </div>
                  
                  <div class="quiz-content" v-if="assessmentMode === 'quiz'">
                    <el-card v-for="(q, idx) in currentQuizzes" :key="idx" class="quiz-card">
                      <div class="question-header">
                        <span class="question-num">第 {{ idx + 1 }} 题</span>
                        <el-tag size="small">{{ q.type === 'single' ? '单选题' : '多选题' }}</el-tag>
                        <el-tag v-if="q.year" size="small" type="warning" style="margin-left: 8px;">{{ q.year }}年真题</el-tag>
                      </div>
                      <p class="question-text">{{ q.question }}</p>
                      <el-radio-group v-if="q.type === 'single'" v-model="userAnswers[idx]" class="options" @change="checkAnswer(idx)">
                        <el-radio 
                          v-for="(opt, key) in q.options" 
                          :key="key" 
                          :label="key"
                          :class="getOptionClass(idx, key)"
                        >{{ key }}. {{ opt }}</el-radio>
                      </el-radio-group>
                      <el-checkbox-group v-else v-model="userAnswers[idx]" class="options">
                        <el-checkbox v-for="(opt, key) in q.options" :key="key" :label="key">{{ key }}. {{ opt }}</el-checkbox>
                      </el-checkbox-group>
                      
                      <!-- 答案解析区域 -->
                      <div v-if="answeredQuestions[idx]" class="answer-section">
                        <el-divider />
                        <div class="answer-result" :class="userAnswers[idx] === q.answer ? 'correct' : 'wrong'">
                          <el-icon v-if="userAnswers[idx] === q.answer"><CircleCheckFilled /></el-icon>
                          <el-icon v-else><CircleCloseFilled /></el-icon>
                          <span>{{ userAnswers[idx] === q.answer ? '回答正确！' : '回答错误' }}</span>
                        </div>
                        <div class="correct-answer">
                          <strong>正确答案：</strong>{{ q.answer }}
                        </div>
                        <div class="answer-analysis" v-if="q.analysis">
                          <strong>解析：</strong>{{ q.analysis }}
                        </div>
                      </div>
                    </el-card>
                    
                    <div class="quiz-summary" v-if="allAnswered">
                      <el-card class="summary-card">
                        <div class="summary-content">
                          <h3>本章测试完成</h3>
                          <p>正确：<span class="correct-count">{{ correctCount }}</span> / {{ currentQuizzes.length }}</p>
                          <p>正确率：<span class="score">{{ Math.round(correctCount / currentQuizzes.length * 100) }}%</span></p>
                          <el-button type="primary" @click="retryQuiz">重新测试</el-button>
                        </div>
                      </el-card>
                    </div>
                  </div>

                  <div class="quiz-content" v-else>
                    <el-card class="quiz-card">
                      <template #header>
                        <span>请选择以下知识点的掌握程度</span>
                      </template>

                      <div v-for="(point, idx) in masteryOptions" :key="point + idx" class="mastery-item">
                        <div class="mastery-title">{{ point }}</div>
                        <el-radio-group v-model="masteryRatings[idx]" class="mastery-options">
                          <el-radio :label="1">1-不会</el-radio>
                          <el-radio :label="2">2-了解</el-radio>
                          <el-radio :label="3">3-较熟练</el-radio>
                          <el-radio :label="4">4-熟练掌握</el-radio>
                        </el-radio-group>
                      </div>

                      <div class="quiz-summary" v-if="masteryAllRated">
                        <el-card class="summary-card">
                          <div class="summary-content">
                            <h3>掌握度已填写完成</h3>
                            <p>平均掌握等级：<span class="score">{{ masteryAverageLevel.toFixed(2) }}</span></p>
                            <el-button type="primary" @click="submitMasteryCheckin">提交掌握打卡</el-button>
                            <el-button @click="resetMasteryCheckin">重新选择</el-button>
                          </div>
                        </el-card>
                      </div>
                    </el-card>
                  </div>
                </div>
              </el-tab-pane>

              <!-- 讨论区 -->
              <el-tab-pane label="讨论区" name="discussion">
                <div class="discussion-section">
                  <div class="discussion-header">
                    <h3>{{ currentChapter.title }} - 讨论区</h3>
                    <el-button type="primary" @click="showNewPost = true">
                      <el-icon><Plus /></el-icon> 发起讨论
                    </el-button>
                  </div>
                  
                  <div class="discussion-list">
                    <el-card v-for="post in discussions" :key="post.id" class="discussion-card" @click="viewPost(post)">
                      <div class="post-header">
                        <el-avatar :size="36">{{ post.author[0] }}</el-avatar>
                        <div class="post-info">
                          <span class="author">{{ post.author }}</span>
                          <span class="time">{{ post.time }}</span>
                        </div>
                      </div>
                      <h4 class="post-title">{{ post.title }}</h4>
                      <p class="post-preview">{{ post.content }}</p>
                      <div class="post-stats">
                        <span><el-icon><View /></el-icon> {{ post.views }}</span>
                        <span><el-icon><ChatDotRound /></el-icon> {{ post.replies }}</span>
                      </div>
                    </el-card>
                    
                    <el-empty v-if="discussions.length === 0" description="暂无讨论，快来发起第一个话题吧！" />
                  </div>
                </div>
              </el-tab-pane>
            </el-tabs>

            <!-- 底部导航 -->
            <div class="content-footer">
              <el-button :disabled="!hasPrevChapter" @click="prevChapter">
                <el-icon><ArrowLeft /></el-icon> 上一章
              </el-button>
              <el-button type="primary" @click="openFullscreen" v-if="activeTab === 'content'">
                <el-icon><FullScreen /></el-icon> 全屏查看
              </el-button>
              <el-button 
                type="success" 
                @click="completeChapter" 
                v-if="activeTab === 'content' && !isChapterCompleted"
                :loading="completingChapter"
              >
                <el-icon><CircleCheck /></el-icon> 完成本章学习
              </el-button>
              <el-tag v-if="isChapterCompleted" type="success" size="large">
                <el-icon><CircleCheckFilled /></el-icon> 已完成
              </el-tag>
              <el-button :disabled="!hasNextChapter" @click="nextChapter">
                下一章 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <el-empty v-else description="请选择一个章节开始学习" />
        </el-main>
      </el-container>
    </el-container>

    <!-- 发起讨论对话框 -->
    <el-dialog v-model="showNewPost" title="发起讨论" width="500px">
      <el-form :model="newPost" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="newPost.title" placeholder="请输入讨论标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="newPost.content" type="textarea" :rows="4" placeholder="请输入讨论内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showNewPost = false">取消</el-button>
        <el-button type="primary" @click="submitPost">发布</el-button>
      </template>
    </el-dialog>

    <!-- 查看讨论详情对话框 -->
    <el-dialog v-model="showPostDetail" :title="currentPost?.title" width="600px">
      <div class="post-detail" v-if="currentPost">
        <div class="post-author">
          <el-avatar :size="40">{{ currentPost.author[0] }}</el-avatar>
          <div>
            <div class="author-name">{{ currentPost.author }}</div>
            <div class="post-time">{{ currentPost.time }}</div>
          </div>
        </div>
        <div class="post-content">{{ currentPost.content }}</div>
        <el-divider />
        <div class="replies-section">
          <h4>回复 ({{ currentPost.replyList?.length || 0 }})</h4>
          <div v-for="reply in currentPost.replyList" :key="reply.id" class="reply-item">
            <el-avatar :size="32">{{ reply.author[0] }}</el-avatar>
            <div class="reply-content">
              <div class="reply-header">
                <span class="reply-author">{{ reply.author }}</span>
                <span class="reply-time">{{ reply.time }}</span>
              </div>
              <p>{{ reply.content }}</p>
            </div>
          </div>
        </div>
        <el-divider />
        <div class="reply-input">
          <el-input v-model="replyContent" type="textarea" :rows="2" placeholder="写下你的回复..." />
          <el-button type="primary" @click="submitReply" style="margin-top: 10px">回复</el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showBadgeUnlockDialog" width="460px" class="badge-unlock-dialog" :show-close="false">
      <div class="badge-unlock-wrap">
        <div class="badge-unlock-title">恭喜解锁新徽章</div>
        <div class="badge-unlock-subtitle">你的努力已被记录，继续加油！</div>
        <div class="badge-unlock-list">
          <div v-for="badge in latestUnlockedBadges" :key="badge.badgeCode || badge.badgeId" class="badge-unlock-item">
            <div class="badge-icon-glow" :style="{ borderColor: badge.colorCode || '#ffd700' }">🏅</div>
            <div class="badge-meta">
              <div class="badge-name">{{ badge.badgeName }}</div>
              <div class="badge-level">{{ badge.badgeLevel || 'DEFAULT' }} · +{{ badge.rewardPoints || 0 }} 积分</div>
            </div>
          </div>
        </div>
        <el-button type="primary" @click="showBadgeUnlockDialog = false">太棒了</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, ArrowRight, FullScreen, Plus, View, ChatDotRound, CircleCheckFilled, CircleCloseFilled, CircleCheck } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import ProtocolEncapsulationDemo from '@/components/ProtocolEncapsulationDemo.vue'
import BitSignalEncodingDemo from '@/components/BitSignalEncodingDemo.vue'
import SwitchMacLearningDemo from '@/components/SwitchMacLearningDemo.vue'
import NetworkLayerDemoPanel from '@/components/NetworkLayerDemoPanel.vue'
import TcpConnectionLifecycleDemo from '@/components/TcpConnectionLifecycleDemo.vue'
import HttpPageLoadDemo from '@/components/HttpPageLoadDemo.vue'
import IpsecSecurityDemo from '@/components/IpsecSecurityDemo.vue'
import TransportLayerSecurityDemo from '@/components/TransportLayerSecurityDemo.vue'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const courseId = route.params.courseId
const initialChapter = route.query.chapter ? parseInt(route.query.chapter) : null

const currentChapter = ref(null)
const activeTab = ref('content')
const cacheKey = ref(Date.now())
const completingChapter = ref(false)
const completedChapters = ref(new Set())
const hasReportedCurrentQuiz = ref(false)
const currentQuizzes = ref([])
const QUIZ_PASS_THRESHOLD = 60
const assessmentMode = ref('checkin')
const masteryOptions = ref([])
const masteryRatings = ref([])
const showBadgeUnlockDialog = ref(false)
const latestUnlockedBadges = ref([])

// 测试相关
const userAnswers = ref([])
const answeredQuestions = ref([])

const correctCount = computed(() => {
  let count = 0
  currentQuizzes.value.forEach((q, idx) => {
    if (answeredQuestions.value[idx] && userAnswers.value[idx] === q.answer) count++
  })
  return count
})

const allAnswered = computed(() => {
  return currentQuizzes.value.length > 0 && answeredQuestions.value.filter(Boolean).length === currentQuizzes.value.length
})

const masteryAllRated = computed(() => {
  return masteryOptions.value.length > 0 && masteryRatings.value.length === masteryOptions.value.length && masteryRatings.value.every(v => !!v)
})

const masteryAverageLevel = computed(() => {
  if (!masteryAllRated.value) return 0
  const sum = masteryRatings.value.reduce((acc, item) => acc + Number(item || 0), 0)
  return sum / masteryRatings.value.length
})

// 讨论相关
const showNewPost = ref(false)
const showPostDetail = ref(false)
const newPost = ref({ title: '', content: '' })
const currentPost = ref(null)
const replyContent = ref('')

// 课程配置
const coursesConfig = {
  'computer-networks': {
    title: '计算机网络',
    chapters: [
      { id: 'ch1', title: '第1章 概述', pdfUrl: '/pdfs/computer-networks/01--概述-2025-发布版 .pdf', hasPdf: true },
      { id: 'ch2', title: '第2章 物理层', pdfUrl: '/pdfs/computer-networks/02--物理层-2025秋-发布版.pdf', hasPdf: true },
      { id: 'ch3', title: '第3章 数据链路层', pdfUrl: '/pdfs/computer-networks/03--数据链路层-2025秋-公布版.pdf', hasPdf: true },
      { id: 'ch4', title: '第4章 网络层', pdfUrl: '/pdfs/computer-networks/04--网络层-2025-授课版.pdf', hasPdf: true },
      { id: 'ch5', title: '第5章 传输层', pdfUrl: '/pdfs/computer-networks/05--运输层--2025秋-授课版.pdf', hasPdf: true },
      { id: 'ch6', title: '第6章 应用层', pdfUrl: '/pdfs/computer-networks/7-application.pdf', hasPdf: true }
    ]
  },
  'information-security': {
    title: '信息安全',
    chapters: [
      { id: 'ch1', title: '第1章 绪论', pdfUrl: '/pdfs/information-security/01 绪论-2025.pdf', hasPdf: true },
      { id: 'ch2', title: '第2章 密码技术(1)——古典密码', pdfUrl: '/pdfs/information-security/02 密码技术(1)——古典密码-2025.pdf', hasPdf: true },
      { id: 'ch3', title: '第3章 密码技术(2)——对称加密技术', pdfUrl: '/pdfs/information-security/03 密码技术(2)——对称加密技术-2025-发布版.pdf', hasPdf: true },
      { id: 'ch4', title: '第4章 密码技术(3)——公钥密码技术', pdfUrl: '/pdfs/information-security/04 密码技术(3)——公钥密码技术-2025--发布版.pdf', hasPdf: true },
      { id: 'ch5', title: '第5章 消息认证', pdfUrl: '/pdfs/information-security/05 消息认证-2025.pdf', hasPdf: true },
      { id: 'ch6', title: '第6章 实体认证', pdfUrl: '/pdfs/information-security/06 实体认证-2025.pdf', hasPdf: true },
      { id: 'ch7', title: '第7章 密钥管理', pdfUrl: '/pdfs/information-security/07 密钥管理--2025.pdf', hasPdf: true },
      { id: 'ch8', title: '第8章 网络层安全-IPSec', pdfUrl: '/pdfs/information-security/08 网络层安全-IPSec--2025 .pdf', hasPdf: true },
      { id: 'ch9', title: '第9章 传输层安全', pdfUrl: '/pdfs/information-security/09 传输层安全--2025.pdf', hasPdf: true },
      { id: 'ch10', title: '第10章 电子邮件安全', pdfUrl: '/pdfs/information-security/10 电子邮件安全--2025.pdf', hasPdf: true },
      { id: 'ch11', title: '第11章 电子商务安全协议-SET', pdfUrl: '/pdfs/information-security/11 电子商务安全协议-SET--2025.pdf', hasPdf: true }
    ]
  }
}

// 讨论数据（按课程+章节）
const discussionBank = ref({
  'computer-networks': {
    'ch1': [
      { id: 101, title: '关于OSI模型和TCP/IP模型的区别', author: '张同学', time: '2025-01-05', content: '请问OSI模型和TCP/IP模型的主要区别是什么？', views: 128, replies: 5, replyList: [
        { id: 1, author: '李同学', time: '2025-01-05', content: 'OSI是7层，TCP/IP是4层，OSI更理论化，TCP/IP更实用。' }
      ]}
    ],
    'ch2': [
      { id: 102, title: '光纤和双绞线的选型实践', author: '赵同学', time: '2025-01-06', content: '在校园网部署中，什么场景应该优先选择光纤？', views: 156, replies: 8, replyList: [] }
    ],
    'ch3': [
      { id: 103, title: 'CRC与海明码如何取舍', author: '周同学', time: '2025-01-07', content: '考试中经常混淆检错和纠错，大家怎么记忆？', views: 96, replies: 4, replyList: [] }
    ],
    'ch4': [
      { id: 104, title: 'CIDR题目快速解法', author: '孙同学', time: '2025-01-08', content: '子网划分题怎么减少计算量？', views: 111, replies: 6, replyList: [] }
    ],
    'ch5': [
      { id: 105, title: 'TCP拥塞控制阶段梳理', author: '吴同学', time: '2025-01-09', content: '慢开始和拥塞避免切换点总是记错。', views: 132, replies: 7, replyList: [] }
    ],
    'ch6': [
      { id: 106, title: 'HTTP与DNS综合题讨论', author: '钱同学', time: '2025-01-10', content: '应用层题目怎么组织答题步骤？', views: 88, replies: 3, replyList: [] }
    ]
  },
  'information-security': {
    'ch1': [
      { id: 201, title: 'CIA三元组在实际系统中的权衡', author: '陈同学', time: '2025-03-01', content: '比如银行系统里可用性和机密性冲突时怎么取舍？', views: 97, replies: 5, replyList: [] }
    ],
    'ch2': [
      { id: 202, title: '古典密码频率分析技巧', author: '林同学', time: '2025-03-02', content: '频率分析题有什么稳定步骤？', views: 84, replies: 4, replyList: [] }
    ],
    'ch3': [
      { id: 203, title: 'CBC和CTR模式考试高频点', author: '黄同学', time: '2025-03-03', content: 'IV、并行性、错误传播这几个点怎么区分记忆？', views: 109, replies: 6, replyList: [] }
    ],
    'ch4': [
      { id: 204, title: 'RSA常见陷阱与签名流程', author: '郭同学', time: '2025-03-04', content: '公钥加密和私钥签名在题目里容易混。', views: 123, replies: 7, replyList: [] }
    ],
    'ch5': [
      { id: 205, title: 'Hash、MAC、HMAC如何区分', author: '何同学', time: '2025-03-05', content: '这三个概念在选择题里总被干扰项误导。', views: 101, replies: 6, replyList: [] }
    ],
    'ch6': [
      { id: 206, title: '实体认证中的重放攻击防护', author: '罗同学', time: '2025-03-06', content: 'nonce和时间戳在不同协议里怎么选？', views: 79, replies: 3, replyList: [] }
    ],
    'ch7': [
      { id: 207, title: 'PFS与证书吊销机制理解', author: '邓同学', time: '2025-03-07', content: 'OCSP/CRL在主观题里怎么展开回答？', views: 92, replies: 4, replyList: [] }
    ],
    'ch8': [
      { id: 208, title: 'IPSec中AH和ESP的考点', author: '冯同学', time: '2025-03-08', content: '传输模式和隧道模式答题模板求分享。', views: 116, replies: 5, replyList: [] }
    ],
    'ch9': [
      { id: 209, title: 'TLS握手抓包怎么看', author: '朱同学', time: '2025-03-09', content: 'ClientHello到Finished每一步的关键字段有哪些？', views: 127, replies: 8, replyList: [] }
    ],
    'ch10': [
      { id: 210, title: 'PGP与S/MIME对比总结', author: '郑同学', time: '2025-03-10', content: '考试中如何快速比较二者在信任模型上的差异？', views: 86, replies: 3, replyList: [] }
    ],
    'ch11': [
      { id: 211, title: 'SET双重签名为什么重要', author: '谢同学', time: '2025-03-11', content: '双重签名在保护订单隐私方面的逻辑可以怎么画图？', views: 90, replies: 4, replyList: [] }
    ]
  }
})

const courseData = computed(() => coursesConfig[courseId] || { title: '未知课程', chapters: [] })
const chapters = computed(() => courseData.value.chapters)
const discussions = computed(() => discussionBank.value[courseId]?.[currentChapter.value?.id] || [])

const hasPrevChapter = computed(() => {
  if (!currentChapter.value) return false
  const index = chapters.value.findIndex(c => c.id === currentChapter.value.id)
  return index > 0
})

const hasNextChapter = computed(() => {
  if (!currentChapter.value) return false
  const index = chapters.value.findIndex(c => c.id === currentChapter.value.id)
  return index < chapters.value.length - 1
})

const isChapterCompleted = computed(() => {
  return currentChapter.value && completedChapters.value.has(currentChapter.value.id)
})

const showProtocolDemo = computed(() => {
  return courseId === 'computer-networks' && currentChapter.value?.id === 'ch1'
})

const showBitEncodingDemo = computed(() => {
  return courseId === 'computer-networks' && currentChapter.value?.id === 'ch2'
})

const showSwitchMacDemo = computed(() => {
  return courseId === 'computer-networks' && currentChapter.value?.id === 'ch3'
})

const showNetworkLayerDemo = computed(() => {
  return courseId === 'computer-networks' && currentChapter.value?.id === 'ch4'
})

const showTcpLifecycleDemo = computed(() => {
  return courseId === 'computer-networks' && currentChapter.value?.id === 'ch5'
})

const showHttpPageLoadDemo = computed(() => {
  return courseId === 'computer-networks' && currentChapter.value?.id === 'ch6'
})

const showIpsecDemo = computed(() => {
  return courseId === 'information-security' && currentChapter.value?.id === 'ch8'
})

const showTlsDemo = computed(() => {
  return courseId === 'information-security' && currentChapter.value?.id === 'ch9'
})

const goBack = () => router.push('/courses')

const selectChapter = async (chapter) => {
  currentChapter.value = chapter
  activeTab.value = 'content'
  cacheKey.value = Date.now()
  await loadChapterQuiz()
  await loadChapterMasteryOptions()
  resetQuiz()
}

const prevChapter = () => {
  const index = chapters.value.findIndex(c => c.id === currentChapter.value.id)
  if (index > 0) selectChapter(chapters.value[index - 1])
}

const nextChapter = () => {
  const index = chapters.value.findIndex(c => c.id === currentChapter.value.id)
  if (index < chapters.value.length - 1) selectChapter(chapters.value[index + 1])
}

const openFullscreen = () => {
  if (currentChapter.value?.pdfUrl) window.open(currentChapter.value.pdfUrl, '_blank')
}

const loadChapterQuiz = async () => {
  if (!currentChapter.value?.id) {
    currentQuizzes.value = []
    return
  }

  try {
    const res = await api.get(`/api/v1/chapter-quizzes/${courseId}/${currentChapter.value.id}`)
    currentQuizzes.value = res.data?.data || []
  } catch (error) {
    currentQuizzes.value = []
    ElMessage.error('阶段测试题目加载失败')
    console.error('加载阶段测试题目失败:', error)
  }
}

const loadChapterMasteryOptions = async () => {
  if (!currentChapter.value?.id) {
    masteryOptions.value = []
    masteryRatings.value = []
    return
  }

  try {
    const res = await api.get(`/api/v1/chapter-mastery-checkins/${courseId}/${currentChapter.value.id}`, {
      params: { chapterTitle: currentChapter.value.title }
    })
    masteryOptions.value = res.data?.data?.knowledgePoints || []
    masteryRatings.value = masteryOptions.value.map(() => null)
  } catch (error) {
    masteryOptions.value = []
    masteryRatings.value = []
    console.error('加载掌握度打卡选项失败:', error)
  }
}

// 测试功能
const resetQuiz = () => {
  userAnswers.value = currentQuizzes.value.map(q => q.type === 'multiple' ? [] : '')
  answeredQuestions.value = currentQuizzes.value.map(() => false)
  masteryRatings.value = masteryOptions.value.map(() => null)
  hasReportedCurrentQuiz.value = false
}

const resetMasteryCheckin = () => {
  masteryRatings.value = masteryOptions.value.map(() => null)
}

const checkAnswer = (idx) => {
  answeredQuestions.value[idx] = true
}

const getOptionClass = (questionIdx, optionKey) => {
  if (!answeredQuestions.value[questionIdx]) return ''
  const q = currentQuizzes.value[questionIdx]
  if (optionKey === q.answer) return 'correct-option'
  if (userAnswers.value[questionIdx] === optionKey) return 'wrong-option'
  return ''
}

const retryQuiz = () => resetQuiz()

const showUnlockedBadges = (badges) => {
  if (!badges || badges.length === 0) return
  latestUnlockedBadges.value = badges
  showBadgeUnlockDialog.value = true
}

const reportQuizBehavior = async () => {
  if (!userStore.user || !currentChapter.value || !allAnswered.value || hasReportedCurrentQuiz.value || assessmentMode.value !== 'quiz') return

  try {
    const answers = currentQuizzes.value.map((q, idx) => ({
      questionId: q.id,
      answer: Array.isArray(userAnswers.value[idx])
        ? userAnswers.value[idx].join(',')
        : userAnswers.value[idx]
    }))

    const res = await api.post('/api/v1/chapter-quizzes/submit', {
      courseId,
      chapterId: currentChapter.value.id,
      chapterTitle: currentChapter.value.title,
      answers,
      timeSpent: 0
    })

    const result = res.data?.data
    if (result) {
      const masteryStatus = result.masteryStatus

      if (result.score < QUIZ_PASS_THRESHOLD || result.weak) {
        ElMessage.warning(`阶段测试已提交：${result.correctCount}/${result.totalQuestions}，得分 ${result.score}。当前正确率未达到60%，建议先回看「${currentChapter.value.title}」再练习一次。`)
      } else if (masteryStatus === 'IMPROVING') {
        ElMessage.info(`阶段测试已提交：得分 ${result.score}。本次已达标，建议再巩固一次以确认稳定掌握。`)
      } else if (masteryStatus === 'MASTERED') {
        ElMessage.success(`阶段测试已提交：得分 ${result.score}。重测达标，已判定该章节掌握通过。`)
      } else {
        ElMessage.success(`阶段测试已提交：${result.correctCount}/${result.totalQuestions}，得分 ${result.score}`)
      }

      showUnlockedBadges(result.unlockedBadges)
    }

    hasReportedCurrentQuiz.value = true
  } catch (error) {
    console.error('提交阶段测试失败:', error)
    ElMessage.error('阶段测试提交失败')
  }
}

const submitMasteryCheckin = async () => {
  if (!userStore.user || !currentChapter.value || !masteryAllRated.value) return

  try {
    const assessments = masteryOptions.value.map((item, idx) => ({
      knowledgePoint: item,
      masteryLevel: masteryRatings.value[idx]
    }))

    const res = await api.post('/api/v1/chapter-mastery-checkins/submit', {
      courseId,
      chapterId: currentChapter.value.id,
      chapterTitle: currentChapter.value.title,
      assessments,
      timeSpent: 120
    })

    const result = res.data?.data
    if (!result) return

    if (result.weak || result.score < QUIZ_PASS_THRESHOLD) {
      ElMessage.warning(`掌握打卡结果：${result.score}。当前未达标，建议先复习本章后再打卡。`)
    } else if (result.masteryStatus === 'IMPROVING') {
      ElMessage.info(`掌握打卡结果：${result.score}。已达标，建议再完成一次巩固打卡。`)
    } else if (result.masteryStatus === 'MASTERED') {
      ElMessage.success(`掌握打卡结果：${result.score}。已判定章节掌握达标。`)
    } else {
      ElMessage.success(`掌握打卡结果：${result.score}`)
    }

    showUnlockedBadges(result.unlockedBadges)
  } catch (error) {
    ElMessage.error('提交掌握打卡失败')
    console.error('提交掌握打卡失败:', error)
  }
}

// 讨论功能
const submitPost = () => {
  if (!newPost.value.title || !newPost.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  const activeCourseId = courseId
  const chapterId = currentChapter.value?.id
  if (!discussionBank.value[activeCourseId]) discussionBank.value[activeCourseId] = {}
  if (!discussionBank.value[activeCourseId][chapterId]) discussionBank.value[activeCourseId][chapterId] = []
  discussionBank.value[activeCourseId][chapterId].unshift({
    id: Date.now(), title: newPost.value.title, author: '我', time: new Date().toLocaleDateString(),
    content: newPost.value.content, views: 0, replies: 0, replyList: []
  })
  showNewPost.value = false
  newPost.value = { title: '', content: '' }
  ElMessage.success('发布成功！')
}

const viewPost = (post) => {
  currentPost.value = post
  post.views++
  showPostDetail.value = true
}

const submitReply = () => {
  if (!replyContent.value) return
  currentPost.value.replyList.push({
    id: Date.now(), author: '我', time: new Date().toLocaleDateString(), content: replyContent.value
  })
  currentPost.value.replies++
  replyContent.value = ''
  ElMessage.success('回复成功！')
}

// 完成章节学习
const completeChapter = async () => {
  if (!currentChapter.value || !userStore.user) return
  
  completingChapter.value = true
  try {
    // 保存到本地存储
    completedChapters.value.add(currentChapter.value.id)
    saveCompletedChapters()
    
    ElMessage.success('恭喜！本章学习已完成')
    console.log('✅ 章节已标记为完成')
  } catch (error) {
    console.error('完成章节失败:', error)
    ElMessage.error('操作失败: ' + error.message)
  } finally {
    completingChapter.value = false
  }
}

// 加载已完成的章节
const loadCompletedChapters = async () => {
  if (!userStore.user) return
  
  try {
    // 从本地存储加载
    const stored = localStorage.getItem(`completed_chapters_${courseId}_${userStore.user.id}`)
    if (stored) {
      completedChapters.value = new Set(JSON.parse(stored))
      console.log('✅ 已完成章节列表:', [...completedChapters.value])
    }
  } catch (error) {
    console.error('加载完成章节失败:', error)
  }
}

// 保存已完成章节到本地存储
const saveCompletedChapters = () => {
  if (userStore.user) {
    localStorage.setItem(
      `completed_chapters_${courseId}_${userStore.user.id}`,
      JSON.stringify([...completedChapters.value])
    )
  }
}

onMounted(async () => {
  await loadCompletedChapters()
  
  if (chapters.value.length > 0) {
    if (initialChapter && initialChapter <= chapters.value.length) {
      selectChapter(chapters.value[initialChapter - 1])
    } else {
      selectChapter(chapters.value[0])
    }
  }
})

// 监听完成章节变化，保存到本地
watch(completedChapters, () => {
  saveCompletedChapters()
}, { deep: true })

watch(allAnswered, (newVal) => {
  if (newVal && assessmentMode.value === 'quiz') {
    reportQuizBehavior()
  }
})

watch(() => currentChapter.value?.id, () => {
  hasReportedCurrentQuiz.value = false
})
</script>

<style lang="scss" scoped>
.course-detail-container { height: 100vh; background: #f5f7fa; }

.detail-header {
  display: flex; align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white; padding: 0 20px;
  .header-left { display: flex; align-items: center; gap: 16px;
    h1 { font-size: 20px; margin: 0; }
  }
}

.chapter-aside { background: white; border-right: 1px solid #e6e6e6; }
.chapter-list-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 16px; border-bottom: 1px solid #e6e6e6;
  h3 { margin: 0; font-size: 16px; }
  .chapter-count { font-size: 12px; color: #999; }
}
.chapter-list { padding: 8px; }
.chapter-item {
  display: flex; gap: 12px; padding: 14px 12px; border-radius: 8px; cursor: pointer; transition: all 0.3s;
  &:hover { background: #f5f7fa; }
  &.active { background: #ecf5ff; border-left: 3px solid #667eea; }
  .chapter-index {
    width: 28px; height: 28px; background: #667eea; color: white;
    border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 12px;
  }
  .chapter-info { flex: 1; .chapter-title { font-size: 14px; color: #333; } }
}

.content-main { padding: 20px; display: flex; flex-direction: column; overflow: hidden; }
.content-header { margin-bottom: 16px; h2 { margin: 0; color: #333; font-size: 18px; } }
.content-tabs { flex: 1; display: flex; flex-direction: column;
  :deep(.el-tabs__content) { flex: 1; overflow: hidden; }
  :deep(.el-tab-pane) { height: 100%; }
}

.pdf-container {
  height: calc(100vh - 200px); background: #e0e0e0; border-radius: 8px; overflow: hidden;
  .pdf-viewer { width: 100%; height: 100%; border: none; }
}

.animation-section {
  padding: 20px;
  height: calc(100vh - 200px);
  overflow-y: auto;
}

.quiz-section {
  padding: 20px; height: calc(100vh - 200px); overflow-y: auto;
  .quiz-header { margin-bottom: 20px; h3 { margin: 0 0 8px; } p { color: #666; margin: 0; } }
  .quiz-card { margin-bottom: 16px;
    .question-header { display: flex; align-items: center; gap: 12px; margin-bottom: 12px;
      .question-num { font-weight: 600; color: #667eea; }
    }
    .question-text { font-size: 15px; margin-bottom: 16px; line-height: 1.6; }
    .options { display: flex; flex-direction: column; gap: 10px;
      :deep(.el-radio) { 
        padding: 8px 12px; border-radius: 6px; transition: all 0.3s;
        &.correct-option { background: #e8f5e9; color: #2e7d32; }
        &.wrong-option { background: #ffebee; color: #c62828; }
      }
    }
    .answer-section { margin-top: 16px;
      .answer-result { display: flex; align-items: center; gap: 8px; font-size: 15px; font-weight: 500; margin-bottom: 12px;
        &.correct { color: #2e7d32; }
        &.wrong { color: #c62828; }
      }
      .correct-answer { margin-bottom: 8px; color: #333; }
      .answer-analysis { background: #f5f7fa; padding: 12px; border-radius: 6px; line-height: 1.8; color: #555; }
    }
  }
  .mastery-item {
    margin-bottom: 16px;
    padding: 12px;
    border: 1px solid #ebeef5;
    border-radius: 8px;
    .mastery-title {
      font-weight: 500;
      color: #303133;
      margin-bottom: 10px;
    }
    .mastery-options {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
    }
  }
  .quiz-summary { margin-top: 24px;
    .summary-card { text-align: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white;
      .summary-content { padding: 20px;
        h3 { margin: 0 0 16px; }
        p { margin: 8px 0; }
        .correct-count, .score { font-size: 24px; font-weight: bold; }
        .el-button { margin-top: 16px; }
      }
    }
  }
}

.discussion-section {
  padding: 20px; height: calc(100vh - 280px); overflow-y: auto;
  .discussion-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;
    h3 { margin: 0; }
  }
  .discussion-card { margin-bottom: 12px; cursor: pointer; transition: box-shadow 0.3s;
    &:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
    .post-header { display: flex; align-items: center; gap: 12px; margin-bottom: 12px;
      .post-info { .author { font-weight: 500; } .time { font-size: 12px; color: #999; margin-left: 8px; } }
    }
    .post-title { margin: 0 0 8px; font-size: 16px; }
    .post-preview { color: #666; font-size: 14px; margin: 0 0 12px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
    .post-stats { display: flex; gap: 16px; font-size: 13px; color: #999;
      span { display: flex; align-items: center; gap: 4px; }
    }
  }
}

.post-detail {
  .post-author { display: flex; align-items: center; gap: 12px; margin-bottom: 16px;
    .author-name { font-weight: 500; } .post-time { font-size: 12px; color: #999; }
  }
  .post-content { line-height: 1.8; color: #333; }
  .replies-section { h4 { margin: 0 0 16px; } }
  .reply-item { display: flex; gap: 12px; margin-bottom: 16px;
    .reply-content { flex: 1;
      .reply-header { margin-bottom: 4px; .reply-author { font-weight: 500; } .reply-time { font-size: 12px; color: #999; margin-left: 8px; } }
      p { margin: 0; color: #666; }
    }
  }
}

.content-footer { display: flex; justify-content: center; gap: 16px; padding: 16px 0; }

:deep(.badge-unlock-dialog .el-dialog__body) {
  padding: 20px;
}

.badge-unlock-wrap {
  text-align: center;
  animation: badgePopIn 0.35s ease-out;
}

.badge-unlock-title {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.badge-unlock-subtitle {
  margin-top: 8px;
  color: #606266;
}

.badge-unlock-list {
  margin: 18px 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.badge-unlock-item {
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 10px 12px;
}

.badge-icon-glow {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: 2px solid #ffd700;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  box-shadow: 0 0 16px rgba(255, 215, 0, 0.35);
}

.badge-meta {
  text-align: left;
}

.badge-name {
  font-weight: 600;
  color: #303133;
}

.badge-level {
  margin-top: 4px;
  color: #909399;
  font-size: 13px;
}

@keyframes badgePopIn {
  from {
    opacity: 0;
    transform: scale(0.92) translateY(8px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}
</style>
