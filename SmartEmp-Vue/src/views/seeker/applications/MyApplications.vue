<template>
  <div class="applications-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>我的投递</h2>
      <p class="subtitle">查看您的求职申请记录和状态</p>
    </div>

    <!-- 状态筛选 -->
    <div class="filter-tabs">
      <button 
        v-for="tab in statusTabs" 
        :key="tab.value"
        class="tab-btn"
        :class="{ active: statusFilter === tab.value }"
        @click="changeStatus(tab.value)"
      >
        {{ tab.label }}
        <span v-if="tab.count > 0" class="tab-count">{{ tab.count }}</span>
      </button>
    </div>

    <!-- 投递列表 -->
    <div class="applications-list">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="applicationList.length === 0" class="empty-state">
        <div class="empty-icon">📋</div>
        <p>暂无投递记录</p>
        <button class="primary-btn" @click="goToJobs">去看看职位</button>
      </div>

      <div v-else class="list-content">
        <div 
          v-for="item in applicationList" 
          :key="item.id" 
          class="application-card"
          @click="viewDetail(item)"
        >
          <div class="card-left">
            <div class="company-logo">
              <img v-if="item.companyLogo" :src="getLogoUrl(item.companyLogo)" alt="logo" />
              <span v-else>{{ item.companyName?.charAt(0) }}</span>
            </div>
          </div>
          
          <div class="card-main">
            <div class="card-top">
              <h3 class="job-title">{{ item.jobTitle }}</h3>
              <span class="status-tag" :class="getStatusClass(item.status)">
                {{ getStatusText(item.status) }}
              </span>
            </div>
            <div class="card-info">
              <span class="company-name">{{ item.companyName }}</span>
              <span class="divider">|</span>
              <span class="resume-name">{{ item.resumeName }}</span>
            </div>
            <div class="card-bottom">
              <span class="apply-time">投递时间: {{ formatTime(item.applyTime) }}</span>
              <span v-if="item.viewTime" class="view-time">已查看: {{ formatTime(item.viewTime) }}</span>
            </div>
            <div v-if="item.feedback" class="feedback-preview">
              <span class="feedback-label">反馈:</span>
              <span class="feedback-text">{{ item.feedback }}</span>
            </div>
          </div>

          <div class="card-right">
            <button class="action-btn" @click.stop="viewDetail(item)">
              查看详情
            </button>
            <button 
              v-if="item.status === 3" 
              class="action-btn interview"
              @click.stop="showInterview(item)"
            >
              面试信息
            </button>
          </div>
        </div>
      </div>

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

    <!-- 详情弹窗 -->
    <div v-if="detailVisible" class="modal-overlay" @click="closeDetail">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>投递详情</h3>
          <button class="close-btn" @click="closeDetail">×</button>
        </div>
        
        <div v-if="currentApplication" class="modal-body">
          <!-- 基本信息 -->
          <div class="detail-section">
            <div class="detail-row">
              <div class="detail-item">
                <label>职位名称</label>
                <span>{{ currentApplication.jobTitle }}</span>
              </div>
              <div class="detail-item">
                <label>公司名称</label>
                <span>{{ currentApplication.companyName }}</span>
              </div>
            </div>
            <div class="detail-row">
              <div class="detail-item">
                <label>投递简历</label>
                <span>{{ currentApplication.resumeName }}</span>
              </div>
              <div class="detail-item">
                <label>当前状态</label>
                <span class="status-tag" :class="getStatusClass(currentApplication.status)">
                  {{ getStatusText(currentApplication.status) }}
                </span>
              </div>
            </div>
            <div class="detail-row">
              <div class="detail-item">
                <label>投递时间</label>
                <span>{{ formatTime(currentApplication.applyTime) }}</span>
              </div>
              <div class="detail-item">
                <label>查看时间</label>
                <span>{{ currentApplication.viewTime ? formatTime(currentApplication.viewTime) : '未查看' }}</span>
              </div>
            </div>
          </div>

          <!-- 面试信息 -->
          <div v-if="currentApplication.status === 3" class="detail-section interview-section">
            <h4>🎯 面试信息</h4>
            <div class="detail-row">
              <div class="detail-item full">
                <label>面试时间</label>
                <span class="highlight">{{ formatTime(currentApplication.interviewTime) }}</span>
              </div>
            </div>
            <div class="detail-row">
              <div class="detail-item full">
                <label>面试地点</label>
                <span>{{ currentApplication.interviewAddress || '待定' }}</span>
              </div>
            </div>
            <div v-if="currentApplication.interviewRemark" class="detail-row">
              <div class="detail-item full">
                <label>面试备注</label>
                <span>{{ currentApplication.interviewRemark }}</span>
              </div>
            </div>
          </div>

          <!-- 企业反馈 -->
          <div v-if="currentApplication.feedback" class="detail-section feedback-section">
            <h4>💬 企业反馈</h4>
            <p class="feedback-content">{{ currentApplication.feedback }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()

const applicationList = ref<any[]>([])
const statusFilter = ref<number | undefined>(undefined)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)

const detailVisible = ref(false)
const currentApplication = ref<any>(null)

const statusTabs = [
  { label: '全部', value: undefined, count: 0 },
  { label: '已投递', value: 1, count: 0 },
  { label: '已查看', value: 2, count: 0 },
  { label: '邀请面试', value: 3, count: 0 },
  { label: '不合适', value: 4, count: 0 },
  { label: '已录用', value: 5, count: 0 }
]

const totalPages = computed(() => Math.ceil(total.value / size.value))

// 加载投递记录
const handleSearch = async () => {
  loading.value = true
  try {
    const res = await request.get('/seeker/applications', {
      params: {
        page: page.value,
        size: size.value,
        status: statusFilter.value
      }
    })
    
    if (res.code === 200) {
      applicationList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error: any) {
    console.error('加载失败', error)
  } finally {
    loading.value = false
  }
}

// 切换状态筛选
const changeStatus = (status: number | undefined) => {
  statusFilter.value = status
  page.value = 1
  handleSearch()
}

// 切换页码
const changePage = (newPage: number) => {
  page.value = newPage
  handleSearch()
}

// 查看详情
const viewDetail = (application: any) => {
  currentApplication.value = application
  detailVisible.value = true
}

// 关闭详情
const closeDetail = () => {
  detailVisible.value = false
  currentApplication.value = null
}

// 显示面试信息
const showInterview = (application: any) => {
  currentApplication.value = application
  detailVisible.value = true
}

// 跳转到职位页面
const goToJobs = () => {
  router.push('/seeker/jobs')
}

// 获取logo URL
const getLogoUrl = (logo: string) => {
  if (!logo) return ''
  if (logo.startsWith('http')) return logo
  return `http://localhost:8080${logo}`
}

// 获取状态文本
const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '已投递',
    2: '已查看',
    3: '邀请面试',
    4: '不合适',
    5: '已录用'
  }
  return map[status] || '未知'
}

// 获取状态样式类
const getStatusClass = (status: number) => {
  const map: Record<number, string> = {
    1: 'status-pending',
    2: 'status-viewed',
    3: 'status-interview',
    4: 'status-rejected',
    5: 'status-hired'
  }
  return map[status] || ''
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return '-'
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `今天 ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
  if (diff < 172800000) return `昨天 ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
  
  return `${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  handleSearch()
})
</script>

<style scoped lang="scss">
.applications-page {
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
  flex-wrap: wrap;
  
  .tab-btn {
    padding: 10px 20px;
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

.applications-list {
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

.application-card {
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

.card-left {
  .company-logo {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    span {
      color: #fff;
      font-size: 24px;
      font-weight: 600;
    }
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
    
    .job-title {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      color: #1a1a2e;
    }
  }
  
  .card-info {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    font-size: 14px;
    color: #606266;
    
    .divider {
      color: #dcdfe6;
    }
    
    .resume-name {
      color: #909399;
    }
  }
  
  .card-bottom {
    display: flex;
    gap: 20px;
    font-size: 13px;
    color: #909399;
  }
  
  .feedback-preview {
    margin-top: 10px;
    padding: 10px 12px;
    background: #fff;
    border-radius: 8px;
    font-size: 13px;
    
    .feedback-label {
      color: #67c23a;
      margin-right: 8px;
    }
    
    .feedback-text {
      color: #606266;
    }
  }
}

.card-right {
  display: flex;
  flex-direction: column;
  gap: 8px;
  
  .action-btn {
    padding: 8px 16px;
    border: 1px solid #dcdfe6;
    background: #fff;
    color: #606266;
    font-size: 13px;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s;
    white-space: nowrap;
    
    &:hover {
      border-color: #67c23a;
      color: #67c23a;
    }
    
    &.interview {
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
      border-color: transparent;
      color: #fff;
      
      &:hover {
        transform: translateY(-1px);
        box-shadow: 0 2px 8px rgba(103, 194, 58, 0.4);
      }
    }
  }
}

.status-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  
  &.status-pending {
    background: #f4f4f5;
    color: #909399;
  }
  
  &.status-viewed {
    background: #ecf5ff;
    color: #409eff;
  }
  
  &.status-interview {
    background: #f0f9eb;
    color: #67c23a;
  }
  
  &.status-rejected {
    background: #fef0f0;
    color: #f56c6c;
  }
  
  &.status-hired {
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    color: #fff;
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
  max-width: 600px;
  max-height: 80vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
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
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 24px;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  h4 {
    margin: 0 0 16px 0;
    font-size: 15px;
    font-weight: 600;
    color: #1a1a2e;
  }
}

.detail-row {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.detail-item {
  flex: 1;
  
  &.full {
    flex: none;
    width: 100%;
  }
  
  label {
    display: block;
    font-size: 13px;
    color: #909399;
    margin-bottom: 6px;
  }
  
  span {
    display: block;
    font-size: 14px;
    color: #303133;
    
    &.highlight {
      color: #67c23a;
      font-weight: 600;
    }
  }
}

.interview-section {
  background: #f0f9eb;
  padding: 20px;
  border-radius: 12px;
  
  h4 {
    color: #67c23a;
  }
}

.feedback-section {
  background: #fafafa;
  padding: 20px;
  border-radius: 12px;
  
  .feedback-content {
    margin: 0;
    font-size: 14px;
    color: #606266;
    line-height: 1.8;
  }
}

@media (max-width: 768px) {
  .application-card {
    flex-direction: column;
  }
  
  .card-right {
    flex-direction: row;
    width: 100%;
  }
  
  .detail-row {
    flex-direction: column;
    gap: 16px;
  }
}
</style>
