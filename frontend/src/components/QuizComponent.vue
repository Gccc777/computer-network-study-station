<template>
  <div class="quiz-component">
    <div class="quiz-header">
      <h3>{{ title }}</h3>
      <p v-if="description">{{ description }}</p>
    </div>
    
    <div class="quiz-content">
      <el-card v-for="(question, idx) in questions" :key="idx" class="quiz-card">
        <div class="question-header">
          <span class="question-num">第 {{ idx + 1 }} 题</span>
          <el-tag size="small">{{ getQuestionTypeLabel(question.type) }}</el-tag>
          <el-tag v-if="question.year" size="small" type="warning" style="margin-left: 8px;">
            {{ question.year }}年真题
          </el-tag>
        </div>
        
        <p class="question-text">{{ question.question }}</p>
        
        <!-- 单选题 -->
        <el-radio-group 
          v-if="question.type === 'single'" 
          v-model="answers[idx]" 
          class="options"
          @change="handleAnswer(idx)"
        >
          <el-radio 
            v-for="(opt, key) in question.options" 
            :key="key" 
            :label="key"
            :class="getOptionClass(idx, key)"
          >
            {{ key }}. {{ opt }}
          </el-radio>
        </el-radio-group>
        
        <!-- 多选题 -->
        <el-checkbox-group 
          v-else-if="question.type === 'multiple'" 
          v-model="answers[idx]" 
          class="options"
          @change="handleAnswer(idx)"
        >
          <el-checkbox 
            v-for="(opt, key) in question.options" 
            :key="key" 
            :label="key"
          >
            {{ key }}. {{ opt }}
          </el-checkbox>
        </el-checkbox-group>
        
        <!-- 答案解析区域 -->
        <div v-if="answered[idx]" class="answer-section">
          <el-divider />
          <div class="answer-result" :class="isCorrect(idx) ? 'correct' : 'wrong'">
            <el-icon v-if="isCorrect(idx)"><CircleCheckFilled /></el-icon>
            <el-icon v-else><CircleCloseFilled /></el-icon>
            <span>{{ isCorrect(idx) ? '回答正确！' : '回答错误' }}</span>
          </div>
          <div class="correct-answer">
            <strong>正确答案：</strong>{{ question.answer }}
          </div>
          <div class="answer-analysis" v-if="question.analysis">
            <strong>解析：</strong>{{ question.analysis }}
          </div>
        </div>
      </el-card>
      
      <!-- 测试总结 -->
      <div class="quiz-summary" v-if="allAnswered">
        <el-card class="summary-card">
          <div class="summary-content">
            <h3>测试完成</h3>
            <p>正确：<span class="correct-count">{{ correctCount }}</span> / {{ questions.length }}</p>
            <p>正确率：<span class="score">{{ scorePercentage }}%</span></p>
            <el-button type="primary" @click="handleRetry">重新测试</el-button>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue'

const props = defineProps({
  title: {
    type: String,
    default: '测试题'
  },
  description: {
    type: String,
    default: ''
  },
  questions: {
    type: Array,
    required: true
  }
})

const emit = defineEmits(['complete', 'retry'])

const answers = ref([])
const answered = ref([])

// 初始化答案数组
const initAnswers = () => {
  answers.value = props.questions.map(q => q.type === 'multiple' ? [] : '')
  answered.value = props.questions.map(() => false)
}

watch(() => props.questions, () => {
  initAnswers()
}, { immediate: true })

const correctCount = computed(() => {
  let count = 0
  props.questions.forEach((q, idx) => {
    if (answered.value[idx] && isCorrect(idx)) {
      count++
    }
  })
  return count
})

const scorePercentage = computed(() => {
  if (props.questions.length === 0) return 0
  return Math.round((correctCount.value / props.questions.length) * 100)
})

const allAnswered = computed(() => {
  return props.questions.length > 0 && 
         answered.value.filter(Boolean).length === props.questions.length
})

const getQuestionTypeLabel = (type) => {
  const labels = {
    'single': '单选题',
    'multiple': '多选题',
    'judge': '判断题'
  }
  return labels[type] || '未知类型'
}

const handleAnswer = (idx) => {
  answered.value[idx] = true
}

const isCorrect = (idx) => {
  const question = props.questions[idx]
  const answer = answers.value[idx]
  
  if (question.type === 'multiple') {
    if (!Array.isArray(answer) || answer.length === 0) return false
    const sortedAnswer = [...answer].sort().join('')
    const sortedCorrect = question.answer.split('').sort().join('')
    return sortedAnswer === sortedCorrect
  }
  
  return answer === question.answer
}

const getOptionClass = (questionIdx, optionKey) => {
  if (!answered.value[questionIdx]) return ''
  
  const question = props.questions[questionIdx]
  
  // 高亮正确答案
  if (question.answer.includes(optionKey)) {
    return 'correct-option'
  }
  
  // 高亮错误选择
  if (answers.value[questionIdx] === optionKey) {
    return 'wrong-option'
  }
  
  return ''
}

const handleRetry = () => {
  initAnswers()
  emit('retry')
}

// 监听完成状态
watch(allAnswered, (newVal) => {
  if (newVal) {
    emit('complete', {
      total: props.questions.length,
      correct: correctCount.value,
      score: scorePercentage.value
    })
  }
})
</script>

<style lang="scss" scoped>
.quiz-component {
  .quiz-header {
    margin-bottom: 20px;
    
    h3 {
      margin: 0 0 8px;
      font-size: 18px;
      color: #333;
    }
    
    p {
      color: #666;
      margin: 0;
      font-size: 14px;
    }
  }
  
  .quiz-content {
    .quiz-card {
      margin-bottom: 16px;
      
      .question-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;
        
        .question-num {
          font-weight: 600;
          color: #667eea;
        }
      }
      
      .question-text {
        font-size: 15px;
        margin-bottom: 16px;
        line-height: 1.6;
        color: #333;
      }
      
      .options {
        display: flex;
        flex-direction: column;
        gap: 10px;
        
        :deep(.el-radio), :deep(.el-checkbox) {
          padding: 8px 12px;
          border-radius: 6px;
          transition: all 0.3s;
          
          &.correct-option {
            background: #e8f5e9;
            color: #2e7d32;
          }
          
          &.wrong-option {
            background: #ffebee;
            color: #c62828;
          }
        }
      }
      
      .answer-section {
        margin-top: 16px;
        
        .answer-result {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 15px;
          font-weight: 500;
          margin-bottom: 12px;
          
          &.correct {
            color: #2e7d32;
          }
          
          &.wrong {
            color: #c62828;
          }
        }
        
        .correct-answer {
          margin-bottom: 8px;
          color: #333;
        }
        
        .answer-analysis {
          background: #f5f7fa;
          padding: 12px;
          border-radius: 6px;
          line-height: 1.8;
          color: #555;
        }
      }
    }
    
    .quiz-summary {
      margin-top: 24px;
      
      .summary-card {
        text-align: center;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        
        .summary-content {
          padding: 20px;
          
          h3 {
            margin: 0 0 16px;
          }
          
          p {
            margin: 8px 0;
            font-size: 16px;
          }
          
          .correct-count, .score {
            font-size: 24px;
            font-weight: bold;
          }
          
          .el-button {
            margin-top: 16px;
          }
        }
      }
    }
  }
}
</style>
