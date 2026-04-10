<template>
  <div class="ai-assessment-result">
    <el-card class="result-card">
      <template #header>
        <div class="card-header">
          <span>AI智能评测结果</span>
          <el-tag :type="getScoreType(result.score)" size="large">
            {{ result.score }} 分
          </el-tag>
        </div>
      </template>
      
      <div class="result-content">
        <!-- 总体评价 -->
        <div class="section">
          <h4><el-icon><Document /></el-icon> 总体评价</h4>
          <p class="feedback">{{ result.feedback || '暂无评价' }}</p>
        </div>
        
        <!-- 评分细节 -->
        <div class="section" v-if="result.rubricScores">
          <h4><el-icon><DataLine /></el-icon> 评分细节</h4>
          <el-row :gutter="20">
            <el-col :span="12" v-for="(score, key) in result.rubricScores" :key="key">
              <div class="rubric-item">
                <div class="rubric-label">{{ getRubricLabel(key) }}</div>
                <el-progress 
                  :percentage="score" 
                  :color="getProgressColor(score)"
                  :stroke-width="12"
                />
              </div>
            </el-col>
          </el-row>
        </div>
        
        <!-- 改进建议 -->
        <div class="section" v-if="result.suggestions && result.suggestions.length > 0">
          <h4><el-icon><Promotion /></el-icon> 改进建议</h4>
          <ul class="suggestions-list">
            <li v-for="(suggestion, idx) in result.suggestions" :key="idx">
              {{ suggestion }}
            </li>
          </ul>
        </div>
        
        <!-- 薄弱点分析 -->
        <div class="section" v-if="result.weakPoints && result.weakPoints.length > 0">
          <h4><el-icon><Warning /></el-icon> 薄弱点分析</h4>
          <div class="weak-points">
            <el-tag 
              v-for="(point, idx) in result.weakPoints" 
              :key="idx" 
              type="warning"
              class="weak-point-tag"
            >
              {{ point }}
            </el-tag>
          </div>
        </div>
        
        <!-- 评测时间 -->
        <div class="section meta-info">
          <el-icon><Clock /></el-icon>
          <span>评测时间：{{ formatDate(result.assessedAt) }}</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { Document, DataLine, Promotion, Warning, Clock } from '@element-plus/icons-vue'

const props = defineProps({
  result: {
    type: Object,
    required: true
  }
})

const getScoreType = (score) => {
  if (score >= 90) return 'success'
  if (score >= 75) return 'primary'
  if (score >= 60) return 'warning'
  return 'danger'
}

const getProgressColor = (score) => {
  if (score >= 90) return '#67c23a'
  if (score >= 75) return '#409eff'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

const getRubricLabel = (key) => {
  const labels = {
    purpose: '实验目的理解',
    procedure: '实验步骤完整性',
    analysis: '报文分析准确性',
    conclusion: '总结与思考',
    format: '报告格式规范'
  }
  return labels[key] || key
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}
</script>

<style lang="scss" scoped>
.ai-assessment-result {
  .result-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-size: 16px;
      font-weight: 600;
    }
    
    .result-content {
      .section {
        margin-bottom: 24px;
        
        &:last-child {
          margin-bottom: 0;
        }
        
        h4 {
          display: flex;
          align-items: center;
          gap: 8px;
          margin: 0 0 12px 0;
          font-size: 15px;
          color: #333;
        }
        
        .feedback {
          background: #f5f7fa;
          padding: 16px;
          border-radius: 8px;
          line-height: 1.8;
          color: #555;
          margin: 0;
        }
        
        .rubric-item {
          margin-bottom: 16px;
          
          .rubric-label {
            margin-bottom: 8px;
            font-size: 14px;
            color: #666;
          }
        }
        
        .suggestions-list {
          margin: 0;
          padding-left: 20px;
          
          li {
            margin-bottom: 8px;
            line-height: 1.6;
            color: #666;
          }
        }
        
        .weak-points {
          display: flex;
          flex-wrap: wrap;
          gap: 8px;
          
          .weak-point-tag {
            font-size: 13px;
          }
        }
        
        &.meta-info {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 13px;
          color: #999;
          padding-top: 16px;
          border-top: 1px solid #eee;
        }
      }
    }
  }
}
</style>
