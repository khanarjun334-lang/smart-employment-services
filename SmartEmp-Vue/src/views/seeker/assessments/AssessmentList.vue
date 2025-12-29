<template>
  <div class="assessment-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>人才测评</h2>
      <p class="subtitle">发现你的职业优势，找到最适合的发展方向</p>
    </div>

    <!-- Tab切换 -->
    <div class="filter-tabs">
      <button 
        class="tab-btn"
        :class="{ active: activeTab === 'list' }"
        @click="switchTab('list')"
      >
        测评列表
      </button>
      <button 
        class="tab-btn"
        :class="{ active: activeTab === 'history' }"
        @click="switchTab('history')"
      >
        我的测评
        <span v-if="historyCount > 0" class="tab-count">{{ historyCount }}</span>
      </button>
    </div>

    <!-- 类型筛选 -->
    <div v-if="activeTab === 'list'" class="type-filter">
      <span class="filter-label">测评类型：</span>
      <button 
        v-for="type in typeOptions" 
        :key="type.value"
        class="type-btn"
        :class="{ active: typeFilter === type.value }"
        @click="changeType(type.value)"
      >
        {{ type.label }}
      </button>
    </div>

    <!-- 测评列表 -->
    <div class="assessment-list">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <!-- 测评问卷列表 -->
      <template v-else-if="activeTab === 'list'">
        <div v-if="assessmentList.length === 0" class="empty-state">
          <div class="empty-icon">📝</div>
          <p>暂无可用测评</p>
        </div>

        <div v-else class="list-content">
          <div 
            v-for="item in assessmentList" 
            :key="item.id" 
            class="assessment-card"
            @click="goToDetail(item.id)"
          >
            <div class="card-icon" :class="getTypeClass(item.type)">
              {{ getTypeIcon(item.type) }}
            </div>
            
            <div class="card-main">
              <div class="card-top">
                <h3 class="assessment-title">{{ item.title }}</h3>
                <span class="type-tag" :class="getTypeClass(item.type)">
                  {{ getTypeName(item.type) }}
                </span>
              </div>
              <p class="assessment-desc">{{ item.description }}</p>
              <div class="card-info">
                <span class="info-item">
                  <span class="info-icon">📋</span>
                  {{ item.questionCount }} 道题
                </span>
                <span class="info-item">
                  <span class="info-icon">⏱️</span>
                  约 {{ item.timeLimit }} 分钟
                </span>
              </div>
            </div>

            <div class="card-right">
              <button class="start-btn" @click.stop="goToDetail(item.id)">
                开始测评
              </button>
            </div>
          </div>
        </div>
      </template>

      <!-- 我的测评历史 -->
      <template v-else>
        <div v-if="historyList.length === 0" class="empty-state">
          <div class="empty-icon">📊</div>
          <p>暂无测评记录</p>
          <button class="primary-btn" @click="switchTab('list')">去做测评</button>
        </div>

        <div v-else class="list-content">
          <div 
            v-for="item in historyList" 
            :key="item.id" 
            class="history-card"
            @click="goToResult(item.id)"
          >
            <div class="card-icon" :class="getTypeClass(item.questionnaireType)">
              {{ getTypeIcon(item.questionnaireType) }}
            </div>
            
            <div class="card-main">
              <div class="card-top">
                <h3 class="assessment-title">{{ item.questionnaireTitle }}</h3>
                <span class="type-tag" :class="getTypeClass(item.questionnaireType)">
                  {{ getTypeName(item.questionnaireType) }}
                </span>
              </div>
              <div class="result-preview">
                <span class="result-type">{{ item.resultType }}</span>
                <span class="result-score">得分: {{ item.totalScore }}</span>
              </div>
              <div class="card-info">
                <span class="info-item">
                  <span class="info-icon">📅</span>
                  {{ formatTime(item.createTime) }}
                </span>
                <span v-if="item.completeTime" class="info-item">
                  <span class="info-icon">⏱️</span>
                  用时 {{ formatDuration(item.completeTime) }}
                </span>
              </div>
            </div>

            <div class="card-right">
              <button class="view-btn" @click.stop="goToResult(item.id)">
                查看结果
              </button>
            </div>
          </div>
        </div>
      </template>

      <!-- 分页 -->
      <div v-if="total > size" class="pagination">
        <button 
          class="page-btn" 
          :disabled="page === 1"
          @click="changePage(page - 1)"
        >
          上一页
        </button>
        <span class="page-info">{{ page }} / {{ totalPages }}</span>
        <button 
          class="page-btn" 
          :disabled="page >= totalPages"
          @click="changePage(page + 1)"
        >
          下一页
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getAssessmentList, getMyResults } from '@/api/seeker/assessment'
import type { AssessmentQuestionnaire, AssessmentResult } from '@/api/seeker/assessment'

const router = useRouter()

// 状态
const activeTab = ref<'list' | 'history'>('list')
const typeFilter = ref<number | undefined>(undefined)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)

const assessmentList = ref<AssessmentQuestionnaire[]>([])
const historyList = ref<AssessmentResult[]>([])
const historyCount = ref(0)

// 类型选项
const typeOptions = [
  { label: '全部', value: undefined },
  { label: '职业兴趣', value: 1 },
  { label: '性格测试', value: 2 },
  { label: '能力评估', value: 3 }
]

const totalPages = computed(() => Math.ceil(total.value / size.value))

// 加载测评列表
const loadAssessmentList = async () => {
  loading.value = true
  try {
    const res = await getAssessmentList({
      page: page.value,
      size: size.value,
      type: typeFilter.value
    })
    
    if (res.code === 200) {
      assessmentList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载测评列表失败', error)
  } finally {
    loading.value = false
  }
}

// 加载测评历史
const loadHistoryList = async () => {
  loading.value = true
  try {
    const res = await getMyResults({
      page: page.value,
      size: size.value
    })
    
    if (res.code === 200) {
      historyList.value = res.data.records || []
      total.value = res.data.total || 0
      historyCount.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载测评历史失败', error)
  } finally {
    loading.value = false
  }
}

// 切换Tab
const switchTab = (tab: 'list' | 'history') => {
  activeTab.value = tab
  page.value = 1
  if (tab === 'list') {
    loadAssessmentList()
  } else {
    loadHistoryList()
  }
}

// 切换类型筛选
const changeType = (type: number | undefined) => {
  typeFilter.value = type
  page.value = 1
  loadAssessmentList()
}

// 切换页码
const changePage = (newPage: number) => {
  page.value = newPage
  if (activeTab.value === 'list') {
    loadAssessmentList()
  } else {
    loadHistoryList()
  }
}

// 跳转到测评详情
const goToDetail = (id: number) => {
  router.push(`/seeker/assessments/${id}`)
}

// 跳转到测评结果
const goToResult = (resultId: number) => {
  router.push(`/seeker/assessments/result/${resultId}`)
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
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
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
  loadAssessmentList()
  // 预加载历史数量
  getMyResults({ page: 1, size: 1 }).then(res => {
    if (res.code === 200) {
      historyCount.value = res.data.total || 0
    }
  })
})
</script>


<style scoped lang="scss">
.assessment-page {
  min-height: calc(100vh - 200px);
}

.page-header {
  margin-bottom: 24px;
  
  h2 {
    margin: 0 0 8px 0;
    font-size: 24px;
    font-weight: 600;
    color: #1a1a2e;
  }
  
  .subtitle {
    margin: 0;
    font-size: 14px;
    color: #7f8c8d;
  }
}

.filter-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  
  .tab-btn {
    padding: 10px 24px;
    border: none;
    background: #fff;
    color: #606266;
    font-size: 14px;
    border-radius: 20px;
    cursor: pointer;
    transition: all 0.2s;
    display: flex;
    align-items: center;
    gap: 6px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    
    &:hover {
      background: #f0f9eb;
      color: #67c23a;
    }
    
    &.active {
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
      color: #fff;
      
      .tab-count {
        background: rgba(255, 255, 255, 0.3);
        color: #fff;
      }
    }
    
    .tab-count {
      background: #f0f0f0;
      color: #909399;
      padding: 2px 8px;
      border-radius: 10px;
      font-size: 12px;
    }
  }
}

.type-filter {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  
  .filter-label {
    font-size: 14px;
    color: #606266;
  }
  
  .type-btn {
    padding: 6px 16px;
    border: 1px solid #dcdfe6;
    background: #fff;
    color: #606266;
    font-size: 13px;
    border-radius: 16px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      border-color: #67c23a;
      color: #67c23a;
    }
    
    &.active {
      background: #67c23a;
      border-color: #67c23a;
      color: #fff;
    }
  }
}

.assessment-list {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  overflow: hidden;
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

.list-content {
  padding: 16px;
}

.assessment-card,
.history-card {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px;
  background: #fafafa;
  border-radius: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.2s;
  
  &:hover {
    background: #f0f9eb;
    transform: translateX(4px);
  }
  
  &:last-child {
    margin-bottom: 0;
  }
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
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

.card-main {
  flex: 1;
  min-width: 0;
  
  .card-top {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 8px;
    
    .assessment-title {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      color: #1a1a2e;
    }
  }
  
  .assessment-desc {
    margin: 0 0 12px 0;
    font-size: 14px;
    color: #606266;
    line-height: 1.5;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  
  .result-preview {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 12px;
    
    .result-type {
      font-size: 15px;
      font-weight: 600;
      color: #67c23a;
    }
    
    .result-score {
      font-size: 14px;
      color: #909399;
    }
  }
  
  .card-info {
    display: flex;
    gap: 20px;
    
    .info-item {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 13px;
      color: #909399;
      
      .info-icon {
        font-size: 14px;
      }
    }
  }
}

.type-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  background: #f0f9eb;
  color: #67c23a;
  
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

.card-right {
  display: flex;
  flex-direction: column;
  gap: 8px;
  
  .start-btn,
  .view-btn {
    padding: 10px 24px;
    border: none;
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    color: #fff;
    font-size: 14px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.2s;
    white-space: nowrap;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
    }
  }
  
  .view-btn {
    background: #fff;
    border: 1px solid #67c23a;
    color: #67c23a;
    
    &:hover {
      background: #67c23a;
      color: #fff;
    }
  }
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border-top: 1px solid #f0f0f0;
  
  .page-btn {
    padding: 8px 20px;
    border: 1px solid #dcdfe6;
    background: #fff;
    color: #606266;
    font-size: 14px;
    border-radius: 6px;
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
  }
  
  .page-info {
    font-size: 14px;
    color: #909399;
  }
}

@media (max-width: 768px) {
  .assessment-card,
  .history-card {
    flex-direction: column;
  }
  
  .card-right {
    width: 100%;
    
    .start-btn,
    .view-btn {
      width: 100%;
    }
  }
  
  .type-filter {
    flex-wrap: wrap;
  }
}
</style>
