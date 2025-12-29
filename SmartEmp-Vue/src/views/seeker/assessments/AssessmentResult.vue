<template>
  <div class="result-page">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <!-- 结果内容 -->
    <div v-else-if="result" class="result-content">
      <!-- 结果头部 -->
      <div class="result-header">
        <div class="result-icon" :class="getTypeClass(result.questionnaireType)">
          {{ getTypeIcon(result.questionnaireType) }}
        </div>
        <h1 class="result-title">{{ result.questionnaireTitle }}</h1>
        <span class="type-tag" :class="getTypeClass(result.questionnaireType)">
          {{ getTypeName(result.questionnaireType) }}
        </span>
        <p class="result-time">完成时间: {{ formatTime(result.createTime) }}</p>
      </div>

      <!-- 结果卡片 -->
      <div class="score-card">
        <div class="score-main">
          <div class="result-type-display">
            <span class="type-value">{{ result.resultType || '已完成' }}</span>
            <span class="type-label">测评结果</span>
          </div>
        </div>
        
        <div class="score-info">
          <div class="info-item">
            <span class="label">答题数</span>
            <span class="value">{{ getAnsweredCount() }} 题</span>
          </div>
          <div v-if="result.completeTime" class="info-item">
            <span class="label">用时</span>
            <span class="value">{{ formatDuration(result.completeTime) }}</span>
          </div>
        </div>
      </div>

      <!-- 维度得分 -->
      <div v-if="dimensionScores && Object.keys(dimensionScores).length > 0" class="dimension-section">
        <h3 class="section-title">📊 各维度得分</h3>
        <div class="dimension-list">
          <div 
            v-for="(score, dimension) in dimensionScores" 
            :key="dimension"
            class="dimension-item"
          >
            <div class="dimension-header">
              <span class="dimension-name">{{ getDimensionName(dimension as string) }}</span>
              <span class="dimension-score">{{ score }}分</span>
            </div>
            <div class="dimension-bar">
              <div 
                class="dimension-fill" 
                :style="{ width: getDimensionPercent(score) + '%' }"
              ></div>
            </div>
          </div>
        </div>
      </div>

      <!-- 结果解读 -->
      <div v-if="result.resultContent" class="interpret-section">
        <h3 class="section-title">📖 结果解读</h3>
        <div class="interpret-content">
          <p>{{ result.resultContent }}</p>
        </div>
      </div>

      <!-- 职业建议 -->
      <div v-if="result.careerSuggestion" class="suggestion-section">
        <h3 class="section-title">💼 职业建议</h3>
        <div class="suggestion-content">
          <p>{{ result.careerSuggestion }}</p>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <button class="action-btn primary" @click="goToAssessments">
          继续测评
        </button>
        <button class="action-btn secondary" @click="goToJobs">
          查看推荐职位
        </button>
      </div>
    </div>

    <!-- 无结果 -->
    <div v-else class="empty-state">
      <div class="empty-icon">📊</div>
      <p>未找到测评结果</p>
      <button class="primary-btn" @click="goToAssessments">返回测评列表</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getResultDetail } from '@/api/seeker/assessment'
import type { AssessmentResult } from '@/api/seeker/assessment'

const router = useRouter()
const route = useRoute()

// 状态
const loading = ref(true)
const result = ref<AssessmentResult | null>(null)

// 获取答题数量
const getAnsweredCount = () => {
  if (!result.value || !result.value.answers) return 0
  try {
    const answers = JSON.parse(result.value.answers)
    return Array.isArray(answers) ? answers.length : Object.keys(answers).length
  } catch {
    return 0
  }
}

// 获取维度名称（霍兰德六型）
const getDimensionName = (dimension: string) => {
  const names: Record<string, string> = {
    'R': 'R - 实际型',
    'I': 'I - 研究型',
    'A': 'A - 艺术型',
    'S': 'S - 社会型',
    'E': 'E - 企业型',
    'C': 'C - 常规型'
  }
  return names[dimension] || dimension
}

// 计算维度得分百分比（基于所有维度的最大值）
const getDimensionPercent = (score: number) => {
  if (!dimensionScores.value) return 0
  const scores = Object.values(dimensionScores.value) as number[]
  const maxScore = Math.max(...scores, 1)
  return Math.round((score / maxScore) * 100)
}

const dimensionScores = computed(() => {
  if (!result.value) return null
  
  // 优先使用 dimensionScoreMap
  if (result.value.dimensionScoreMap) {
    return result.value.dimensionScoreMap
  }
  
  // 尝试解析 dimensionScores 字符串
  if (result.value.dimensionScores) {
    try {
      return JSON.parse(result.value.dimensionScores)
    } catch {
      return null
    }
  }
  
  return null
})

// 加载结果详情
const loadResult = async () => {
  const resultId = Number(route.params.resultId)
  if (!resultId) {
    ElMessage.error('结果ID无效')
    router.push('/seeker/assessments')
    return
  }
  
  loading.value = true
  try {
    const res = await getResultDetail(resultId)
    if (res.code === 200 && res.data) {
      result.value = res.data
    } else {
      ElMessage.error('加载结果失败')
    }
  } catch (error) {
    console.error('加载测评结果失败', error)
    ElMessage.error('加载结果失败')
  } finally {
    loading.value = false
  }
}

// 跳转到测评列表
const goToAssessments = () => {
  router.push('/seeker/assessments')
}

// 跳转到职位搜索
const goToJobs = () => {
  router.push('/seeker/jobs')
}

// 获取类型名称
const getTypeName = (type: number | undefined) => {
  const map: Record<number, string> = {
    1: '职业兴趣',
    2: '性格测试',
    3: '能力评估'
  }
  return type ? map[type] || '未知' : '未知'
}

// 获取类型图标
const getTypeIcon = (type: number | undefined) => {
  const map: Record<number, string> = {
    1: '🎯',
    2: '🧠',
    3: '💪'
  }
  return type ? map[type] || '📝' : '📝'
}

// 获取类型样式类
const getTypeClass = (type: number | undefined) => {
  const map: Record<number, string> = {
    1: 'type-interest',
    2: 'type-personality',
    3: 'type-ability'
  }
  return type ? map[type] || '' : ''
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return '-'
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

// 格式化时长
const formatDuration = (seconds: number) => {
  if (!seconds) return '-'
  const minutes = Math.floor(seconds / 60)
  const secs = seconds % 60
  if (minutes > 0) {
    return `${minutes}分${secs}秒`
  }
  return `${secs}秒`
}

onMounted(() => {
  loadResult()
})
</script>


<style scoped lang="scss">
.result-page {
  min-height: calc(100vh - 200px);
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.loading-state,
.empty-state {
  padding: 80px 20px;
  text-align: center;
  color: #909399;
  
  .spinner {
    width: 40px;
    height: 40px;
    border: 3px solid #f0f0f0;
    border-top-color: #67c23a;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
    margin: 0 auto 16px;
  }
  
  .empty-icon {
    font-size: 64px;
    margin-bottom: 16px;
    opacity: 0.5;
  }
  
  p {
    margin: 0 0 20px 0;
    font-size: 16px;
  }
  
  .primary-btn {
    padding: 12px 32px;
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    color: #fff;
    border: none;
    border-radius: 8px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
    }
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.result-content {
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.result-header {
  text-align: center;
  margin-bottom: 32px;
  
  .result-icon {
    width: 80px;
    height: 80px;
    border-radius: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 40px;
    margin: 0 auto 20px;
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    
    &.type-interest {
      background: linear-gradient(135deg, #409eff, #337ecc);
    }
    
    &.type-personality {
      background: linear-gradient(135deg, #e6a23c, #cf9236);
    }
    
    &.type-ability {
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
    }
  }
  
  .result-title {
    margin: 0 0 12px 0;
    font-size: 24px;
    font-weight: 600;
    color: #1a1a2e;
  }
  
  .type-tag {
    display: inline-block;
    padding: 6px 16px;
    border-radius: 16px;
    font-size: 14px;
    font-weight: 500;
    background: #f0f9eb;
    color: #67c23a;
    margin-bottom: 12px;
    
    &.type-interest {
      background: #ecf5ff;
      color: #409eff;
    }
    
    &.type-personality {
      background: #fdf6ec;
      color: #e6a23c;
    }
    
    &.type-ability {
      background: #f0f9eb;
      color: #67c23a;
    }
  }
  
  .result-time {
    margin: 0;
    font-size: 14px;
    color: #909399;
  }
}

.score-card {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  gap: 40px;
  
  .score-main {
    .result-type-display {
      text-align: center;
      padding: 24px 32px;
      background: linear-gradient(135deg, #f0f9eb, #e8f5e0);
      border-radius: 16px;
      
      .type-value {
        display: block;
        font-size: 32px;
        font-weight: 700;
        color: #67c23a;
        line-height: 1.2;
        margin-bottom: 8px;
      }
      
      .type-label {
        display: block;
        font-size: 14px;
        color: #909399;
      }
    }
  }
  
  .score-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 20px;
    
    .info-item {
      .label {
        display: block;
        font-size: 13px;
        color: #909399;
        margin-bottom: 6px;
      }
      
      .value {
        display: block;
        font-size: 20px;
        font-weight: 600;
        color: #1a1a2e;
      }
    }
  }
}

.section-title {
  margin: 0 0 20px 0;
  font-size: 18px;
  font-weight: 600;
  color: #1a1a2e;
}

.dimension-section {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  
  .dimension-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  
  .dimension-item {
    .dimension-header {
      display: flex;
      justify-content: space-between;
      margin-bottom: 8px;
      
      .dimension-name {
        font-size: 14px;
        color: #606266;
      }
      
      .dimension-score {
        font-size: 14px;
        font-weight: 600;
        color: #67c23a;
      }
    }
    
    .dimension-bar {
      height: 8px;
      background: #f0f0f0;
      border-radius: 4px;
      overflow: hidden;
      
      .dimension-fill {
        height: 100%;
        background: linear-gradient(90deg, #67c23a, #85ce61);
        border-radius: 4px;
        transition: width 0.5s ease-out;
      }
    }
  }
}

.interpret-section,
.suggestion-section {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  
  .interpret-content,
  .suggestion-content {
    p {
      margin: 0;
      font-size: 15px;
      color: #606266;
      line-height: 1.8;
      white-space: pre-wrap;
    }
  }
}

.suggestion-section {
  .suggestion-content {
    background: #f0f9eb;
    border-radius: 12px;
    padding: 20px;
    
    p {
      color: #4a9c2d;
    }
  }
}

.action-buttons {
  display: flex;
  gap: 16px;
  margin-top: 32px;
  
  .action-btn {
    flex: 1;
    padding: 16px;
    border-radius: 12px;
    font-size: 15px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s;
    
    &.primary {
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
      border: none;
      color: #fff;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 16px rgba(103, 194, 58, 0.4);
      }
    }
    
    &.secondary {
      background: #fff;
      border: 1px solid #67c23a;
      color: #67c23a;
      
      &:hover {
        background: #f0f9eb;
      }
    }
  }
}

@media (max-width: 768px) {
  .score-card {
    flex-direction: column;
    text-align: center;
    
    .score-info {
      align-items: center;
    }
  }
  
  .action-buttons {
    flex-direction: column;
  }
}
</style>
