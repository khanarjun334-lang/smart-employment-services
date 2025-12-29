<template>
  <div class="assessment-detail-page">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <!-- 测评介绍页 -->
    <div v-else-if="!started && questionnaire" class="intro-section">
      <div class="intro-card">
        <div class="intro-icon" :class="getTypeClass(questionnaire.type)">
          {{ getTypeIcon(questionnaire.type) }}
        </div>
        
        <h1 class="intro-title">{{ questionnaire.title }}</h1>
        <span class="type-tag" :class="getTypeClass(questionnaire.type)">
          {{ getTypeName(questionnaire.type) }}
        </span>
        
        <p class="intro-desc">{{ questionnaire.description }}</p>
        
        <div class="intro-info">
          <div class="info-item">
            <span class="info-icon">📋</span>
            <span class="info-label">题目数量</span>
            <span class="info-value">{{ questionnaire.questionCount }} 道</span>
          </div>
          <div class="info-item">
            <span class="info-icon">⏱️</span>
            <span class="info-label">预计时间</span>
            <span class="info-value">约 {{ questionnaire.timeLimit }} 分钟</span>
          </div>
        </div>
        
        <div class="intro-tips">
          <h4>📌 测评须知</h4>
          <ul>
            <li>请在安静的环境下完成测评</li>
            <li>根据第一直觉作答，不要过度思考</li>
            <li>答案没有对错之分，请如实作答</li>
            <li>测评过程中请勿刷新页面</li>
          </ul>
        </div>
        
        <button class="start-btn" @click="startAssessment">
          开始测评
        </button>
        
        <button class="back-btn" @click="goBack">
          返回列表
        </button>
      </div>
    </div>

    <!-- 答题页面 -->
    <div v-else-if="started && questionnaire" class="quiz-section">
      <!-- 进度条 -->
      <div class="progress-bar">
        <div class="progress-info">
          <span class="progress-text">
            第 {{ currentIndex + 1 }} / {{ questions.length }} 题
          </span>
          <span class="time-text">
            ⏱️ {{ formatElapsedTime }}
          </span>
        </div>
        <div class="progress-track">
          <div 
            class="progress-fill" 
            :style="{ width: progressPercent + '%' }"
          ></div>
        </div>
      </div>

      <!-- 题目卡片 -->
      <div class="question-card">
        <div class="question-header">
          <span class="question-type-tag" :class="getQuestionTypeClass(currentQuestion?.questionType)">
            {{ getQuestionTypeName(currentQuestion?.questionType) }}
          </span>
        </div>
        
        <h3 class="question-content">{{ currentQuestion?.questionContent }}</h3>
        
        <!-- 单选题 -->
        <div v-if="currentQuestion?.questionType === 1" class="options-list">
          <div 
            v-for="option in currentQuestion.optionList" 
            :key="option.key"
            class="option-item"
            :class="{ selected: answers[currentQuestion.id] === option.key }"
            @click="selectOption(currentQuestion.id, option.key)"
          >
            <span class="option-key">{{ option.key }}</span>
            <span class="option-value">{{ option.value }}</span>
          </div>
        </div>
        
        <!-- 多选题 -->
        <div v-else-if="currentQuestion?.questionType === 2" class="options-list">
          <div 
            v-for="option in currentQuestion.optionList" 
            :key="option.key"
            class="option-item checkbox"
            :class="{ selected: isMultiSelected(currentQuestion.id, option.key) }"
            @click="toggleMultiOption(currentQuestion.id, option.key)"
          >
            <span class="option-checkbox">
              <span v-if="isMultiSelected(currentQuestion.id, option.key)" class="check-icon">✓</span>
            </span>
            <span class="option-key">{{ option.key }}</span>
            <span class="option-value">{{ option.value }}</span>
          </div>
        </div>
        
        <!-- 量表题 -->
        <div v-else-if="currentQuestion?.questionType === 3" class="scale-options">
          <div class="scale-labels">
            <span>非常不同意</span>
            <span>非常同意</span>
          </div>
          <div class="scale-items">
            <div 
              v-for="n in 5" 
              :key="n"
              class="scale-item"
              :class="{ selected: answers[currentQuestion.id] === String(n) }"
              @click="selectOption(currentQuestion.id, String(n))"
            >
              {{ n }}
            </div>
          </div>
        </div>
      </div>

      <!-- 导航按钮 -->
      <div class="nav-buttons">
        <button 
          class="nav-btn prev"
          :disabled="currentIndex === 0"
          @click="prevQuestion"
        >
          上一题
        </button>
        
        <div class="question-dots">
          <span 
            v-for="(q, index) in questions" 
            :key="q.id"
            class="dot"
            :class="{ 
              active: index === currentIndex,
              answered: answers[q.id] 
            }"
            @click="goToQuestion(index)"
          ></span>
        </div>
        
        <button 
          v-if="currentIndex < questions.length - 1"
          class="nav-btn next"
          @click="nextQuestion"
        >
          下一题
        </button>
        <button 
          v-else
          class="nav-btn submit"
          :disabled="!canSubmit"
          @click="confirmSubmit"
        >
          提交测评
        </button>
      </div>
    </div>

    <!-- 提交确认弹窗 -->
    <div v-if="showConfirm" class="modal-overlay" @click="showConfirm = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>确认提交</h3>
          <button class="close-btn" @click="showConfirm = false">×</button>
        </div>
        <div class="modal-body">
          <p>您已完成 {{ answeredCount }} / {{ questions.length }} 道题目</p>
          <p v-if="answeredCount < questions.length" class="warning-text">
            ⚠️ 还有 {{ questions.length - answeredCount }} 道题未作答
          </p>
          <p>确定要提交测评吗？</p>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showConfirm = false">继续答题</button>
          <button class="confirm-btn" @click="submitAssessment" :disabled="submitting">
            {{ submitting ? '提交中...' : '确认提交' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAssessmentDetail, submitAssessment as submitApi } from '@/api/seeker/assessment'
import type { AssessmentQuestionnaire, AssessmentQuestion, AnswerItem } from '@/api/seeker/assessment'

const router = useRouter()
const route = useRoute()

// 状态
const loading = ref(true)
const started = ref(false)
const submitting = ref(false)
const showConfirm = ref(false)

const questionnaire = ref<AssessmentQuestionnaire | null>(null)
const questions = ref<AssessmentQuestion[]>([])
const currentIndex = ref(0)
const answers = ref<Record<number, string>>({})

// 计时器
const startTime = ref(0)
const elapsedTime = ref(0)
let timer: number | null = null

// 计算属性
const currentQuestion = computed(() => questions.value[currentIndex.value])

const progressPercent = computed(() => {
  if (questions.value.length === 0) return 0
  return ((currentIndex.value + 1) / questions.value.length) * 100
})

const answeredCount = computed(() => {
  return Object.keys(answers.value).filter(key => answers.value[Number(key)]).length
})

const canSubmit = computed(() => {
  return answeredCount.value > 0
})

const formatElapsedTime = computed(() => {
  const minutes = Math.floor(elapsedTime.value / 60)
  const seconds = elapsedTime.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

// 加载测评详情
const loadDetail = async () => {
  const id = Number(route.params.id)
  if (!id) {
    ElMessage.error('测评ID无效')
    router.push('/seeker/assessments')
    return
  }
  
  loading.value = true
  try {
    const res = await getAssessmentDetail(id)
    if (res.code === 200 && res.data) {
      questionnaire.value = res.data
      // 解析题目选项
      if (res.data.questions) {
        questions.value = res.data.questions.map(q => ({
          ...q,
          optionList: parseOptions(q.options)
        })).sort((a, b) => a.sortOrder - b.sortOrder)
      }
    } else {
      ElMessage.error('加载测评失败')
      router.push('/seeker/assessments')
    }
  } catch (error) {
    console.error('加载测评详情失败', error)
    ElMessage.error('加载测评失败')
    router.push('/seeker/assessments')
  } finally {
    loading.value = false
  }
}

// 解析选项JSON
const parseOptions = (optionsStr: string): { key: string; value: string; score?: number }[] => {
  if (!optionsStr) return []
  try {
    return JSON.parse(optionsStr)
  } catch {
    return []
  }
}

// 开始测评
const startAssessment = () => {
  started.value = true
  startTime.value = Date.now()
  // 启动计时器
  timer = window.setInterval(() => {
    elapsedTime.value = Math.floor((Date.now() - startTime.value) / 1000)
  }, 1000)
}

// 选择选项（单选/量表）
const selectOption = (questionId: number, optionKey: string) => {
  answers.value[questionId] = optionKey
}

// 检查多选是否选中
const isMultiSelected = (questionId: number, optionKey: string) => {
  const answer = answers.value[questionId] || ''
  return answer.split(',').includes(optionKey)
}

// 切换多选选项
const toggleMultiOption = (questionId: number, optionKey: string) => {
  const current = answers.value[questionId] || ''
  const selected = current ? current.split(',') : []
  
  const index = selected.indexOf(optionKey)
  if (index > -1) {
    selected.splice(index, 1)
  } else {
    selected.push(optionKey)
  }
  
  answers.value[questionId] = selected.sort().join(',')
}

// 上一题
const prevQuestion = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
  }
}

// 下一题
const nextQuestion = () => {
  if (currentIndex.value < questions.value.length - 1) {
    currentIndex.value++
  }
}

// 跳转到指定题目
const goToQuestion = (index: number) => {
  currentIndex.value = index
}

// 确认提交
const confirmSubmit = () => {
  showConfirm.value = true
}

// 提交测评
const submitAssessment = async () => {
  if (!questionnaire.value) return
  
  submitting.value = true
  try {
    const answerList: AnswerItem[] = Object.entries(answers.value)
      .filter(([_, value]) => value)
      .map(([questionId, answer]) => ({
        questionId: Number(questionId),
        answer
      }))
    
    const res = await submitApi(questionnaire.value.id, {
      questionnaireId: questionnaire.value.id,
      answers: answerList,
      completeTime: elapsedTime.value
    })
    
    if (res.code === 200 && res.data) {
      ElMessage.success('测评提交成功')
      // 跳转到结果页
      router.push(`/seeker/assessments/result/${res.data.id}`)
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  } catch (error) {
    console.error('提交测评失败', error)
    ElMessage.error('提交失败，请重试')
  } finally {
    submitting.value = false
    showConfirm.value = false
  }
}

// 返回列表
const goBack = () => {
  router.push('/seeker/assessments')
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

// 获取题目类型名称
const getQuestionTypeName = (type: number | undefined) => {
  const map: Record<number, string> = {
    1: '单选题',
    2: '多选题',
    3: '量表题'
  }
  return type ? map[type] || '未知' : '未知'
}

// 获取题目类型样式类
const getQuestionTypeClass = (type: number | undefined) => {
  const map: Record<number, string> = {
    1: 'single',
    2: 'multi',
    3: 'scale'
  }
  return type ? map[type] || '' : ''
}

onMounted(() => {
  loadDetail()
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>


<style scoped lang="scss">
.assessment-detail-page {
  min-height: calc(100vh - 200px);
}

.loading-state {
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
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 介绍页样式 */
.intro-section {
  display: flex;
  justify-content: center;
  padding: 40px 20px;
}

.intro-card {
  background: #fff;
  border-radius: 16px;
  padding: 48px;
  max-width: 600px;
  width: 100%;
  text-align: center;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.08);
  
  .intro-icon {
    width: 80px;
    height: 80px;
    border-radius: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 40px;
    margin: 0 auto 24px;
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
  
  .intro-title {
    margin: 0 0 12px 0;
    font-size: 28px;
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
    margin-bottom: 24px;
    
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
  
  .intro-desc {
    margin: 0 0 32px 0;
    font-size: 15px;
    color: #606266;
    line-height: 1.8;
  }
  
  .intro-info {
    display: flex;
    justify-content: center;
    gap: 48px;
    margin-bottom: 32px;
    
    .info-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      
      .info-icon {
        font-size: 24px;
      }
      
      .info-label {
        font-size: 13px;
        color: #909399;
      }
      
      .info-value {
        font-size: 18px;
        font-weight: 600;
        color: #1a1a2e;
      }
    }
  }
  
  .intro-tips {
    background: #fafafa;
    border-radius: 12px;
    padding: 20px 24px;
    margin-bottom: 32px;
    text-align: left;
    
    h4 {
      margin: 0 0 12px 0;
      font-size: 15px;
      color: #1a1a2e;
    }
    
    ul {
      margin: 0;
      padding-left: 20px;
      
      li {
        font-size: 14px;
        color: #606266;
        line-height: 2;
      }
    }
  }
  
  .start-btn {
    width: 100%;
    padding: 16px;
    border: none;
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    color: #fff;
    font-size: 16px;
    font-weight: 500;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.2s;
    margin-bottom: 12px;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 16px rgba(103, 194, 58, 0.4);
    }
  }
  
  .back-btn {
    width: 100%;
    padding: 14px;
    border: 1px solid #dcdfe6;
    background: #fff;
    color: #606266;
    font-size: 14px;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      border-color: #67c23a;
      color: #67c23a;
    }
  }
}

/* 答题页样式 */
.quiz-section {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.progress-bar {
  background: #fff;
  border-radius: 12px;
  padding: 16px 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  .progress-info {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    
    .progress-text {
      font-size: 14px;
      font-weight: 500;
      color: #1a1a2e;
    }
    
    .time-text {
      font-size: 14px;
      color: #909399;
    }
  }
  
  .progress-track {
    height: 8px;
    background: #f0f0f0;
    border-radius: 4px;
    overflow: hidden;
    
    .progress-fill {
      height: 100%;
      background: linear-gradient(90deg, #67c23a, #85ce61);
      border-radius: 4px;
      transition: width 0.3s;
    }
  }
}

.question-card {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  margin-bottom: 20px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  
  .question-header {
    margin-bottom: 20px;
    
    .question-type-tag {
      display: inline-block;
      padding: 4px 12px;
      border-radius: 12px;
      font-size: 12px;
      font-weight: 500;
      
      &.single {
        background: #ecf5ff;
        color: #409eff;
      }
      
      &.multi {
        background: #fdf6ec;
        color: #e6a23c;
      }
      
      &.scale {
        background: #f0f9eb;
        color: #67c23a;
      }
    }
  }
  
  .question-content {
    margin: 0 0 24px 0;
    font-size: 18px;
    font-weight: 500;
    color: #1a1a2e;
    line-height: 1.6;
  }
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  .option-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px 20px;
    background: #fafafa;
    border: 2px solid transparent;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      background: #f0f9eb;
      border-color: #c2e7b0;
    }
    
    &.selected {
      background: #f0f9eb;
      border-color: #67c23a;
      
      .option-key {
        background: #67c23a;
        color: #fff;
      }
    }
    
    &.checkbox {
      .option-checkbox {
        width: 20px;
        height: 20px;
        border: 2px solid #dcdfe6;
        border-radius: 4px;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.2s;
        
        .check-icon {
          color: #fff;
          font-size: 12px;
          font-weight: bold;
        }
      }
      
      &.selected .option-checkbox {
        background: #67c23a;
        border-color: #67c23a;
      }
    }
    
    .option-key {
      width: 28px;
      height: 28px;
      background: #e0e0e0;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 14px;
      font-weight: 600;
      color: #606266;
      transition: all 0.2s;
    }
    
    .option-value {
      flex: 1;
      font-size: 15px;
      color: #303133;
    }
  }
}

.scale-options {
  .scale-labels {
    display: flex;
    justify-content: space-between;
    margin-bottom: 16px;
    font-size: 13px;
    color: #909399;
  }
  
  .scale-items {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    
    .scale-item {
      flex: 1;
      height: 60px;
      background: #fafafa;
      border: 2px solid transparent;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 18px;
      font-weight: 600;
      color: #606266;
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover {
        background: #f0f9eb;
        border-color: #c2e7b0;
      }
      
      &.selected {
        background: #67c23a;
        border-color: #67c23a;
        color: #fff;
      }
    }
  }
}

.nav-buttons {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  
  .nav-btn {
    padding: 12px 32px;
    border: 1px solid #dcdfe6;
    background: #fff;
    color: #606266;
    font-size: 14px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover:not(:disabled) {
      border-color: #67c23a;
      color: #67c23a;
    }
    
    &:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }
    
    &.next,
    &.submit {
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
      border-color: transparent;
      color: #fff;
      
      &:hover:not(:disabled) {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
      }
    }
  }
  
  .question-dots {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
    justify-content: center;
    
    .dot {
      width: 10px;
      height: 10px;
      border-radius: 50%;
      background: #e0e0e0;
      cursor: pointer;
      transition: all 0.2s;
      
      &.answered {
        background: #c2e7b0;
      }
      
      &.active {
        background: #67c23a;
        transform: scale(1.3);
      }
    }
  }
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
  padding: 20px;
}

.modal-content {
  background: #fff;
  border-radius: 16px;
  width: 100%;
  max-width: 400px;
  overflow: hidden;
  animation: modalIn 0.2s ease-out;
}

@keyframes modalIn {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  
  h3 {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
    color: #1a1a2e;
  }
  
  .close-btn {
    width: 32px;
    height: 32px;
    border: none;
    background: #f5f5f5;
    color: #909399;
    font-size: 20px;
    border-radius: 50%;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      background: #e0e0e0;
      color: #606266;
    }
  }
}

.modal-body {
  padding: 24px;
  text-align: center;
  
  p {
    margin: 0 0 12px 0;
    font-size: 15px;
    color: #606266;
    
    &:last-child {
      margin-bottom: 0;
    }
  }
  
  .warning-text {
    color: #e6a23c;
  }
}

.modal-footer {
  display: flex;
  gap: 12px;
  padding: 16px 24px 24px;
  
  .cancel-btn,
  .confirm-btn {
    flex: 1;
    padding: 12px;
    border-radius: 8px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;
  }
  
  .cancel-btn {
    border: 1px solid #dcdfe6;
    background: #fff;
    color: #606266;
    
    &:hover {
      border-color: #67c23a;
      color: #67c23a;
    }
  }
  
  .confirm-btn {
    border: none;
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    color: #fff;
    
    &:hover:not(:disabled) {
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
    }
    
    &:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }
  }
}

@media (max-width: 768px) {
  .intro-card {
    padding: 32px 24px;
  }
  
  .intro-info {
    flex-direction: column;
    gap: 24px;
  }
  
  .question-card {
    padding: 24px;
  }
  
  .nav-buttons {
    flex-wrap: wrap;
    
    .question-dots {
      order: -1;
      width: 100%;
      margin-bottom: 16px;
    }
  }
  
  .scale-options .scale-items {
    flex-wrap: wrap;
    
    .scale-item {
      min-width: 50px;
    }
  }
}
</style>
