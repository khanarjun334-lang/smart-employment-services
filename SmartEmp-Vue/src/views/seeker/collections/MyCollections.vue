<template>
  <div class="collections-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>我的收藏</h2>
      <p class="subtitle">管理您收藏的职位，快速找到心仪工作</p>
    </div>

    <!-- 收藏列表 -->
    <div class="collections-list">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="collectionList.length === 0" class="empty-state">
        <div class="empty-icon">⭐</div>
        <p>暂无收藏的职位</p>
        <button class="primary-btn" @click="goToJobs">去看看职位</button>
      </div>

      <div v-else class="list-content">
        <div 
          v-for="item in collectionList" 
          :key="item.id" 
          class="collection-card"
          :class="{ 'expired': isExpired(item) }"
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
              <h3 class="job-title">{{ item.positionName }}</h3>
              <span class="salary">{{ item.salaryRange || '面议' }}</span>
            </div>
            <div class="card-info">
              <span class="company-name">{{ item.companyName }}</span>
              <span class="divider">|</span>
              <span class="location">{{ item.city || '不限' }}</span>
              <span class="divider">|</span>
              <span class="education">{{ item.education || '不限' }}</span>
            </div>
            <div class="card-tags">
              <span class="tag" v-if="item.workYears">{{ item.workYears }}</span>
              <span class="tag" v-if="item.positionType">{{ getJobTypeName(item.positionType) }}</span>
            </div>
            <div class="card-bottom">
              <span v-if="isExpired(item)" class="expired-tag">
                <span class="icon">⚠</span> 该职位已下架或过期
              </span>
              <span v-else class="collect-time">收藏于 {{ formatTime(item.collectTime) }}</span>
            </div>
          </div>

          <div class="card-right">
            <button 
              class="action-btn uncollect" 
              @click.stop="handleUncollect(item)"
              :disabled="uncollectingId === item.id"
            >
              {{ uncollectingId === item.id ? '取消中...' : '取消收藏' }}
            </button>
            <button 
              v-if="!isExpired(item)"
              class="action-btn detail" 
              @click.stop="viewDetail(item)"
            >
              查看详情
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

    <!-- Toast -->
    <div v-if="toastVisible" class="toast" :class="'toast-' + toastType">
      <span>{{ toastMessage }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyCollections, uncollectJob } from '@/api/seeker/collection'
import type { JobPosition } from '@/types/business'

interface CollectedJob extends JobPosition {
  collectTime?: string
}

const router = useRouter()

const collectionList = ref<CollectedJob[]>([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)
const uncollectingId = ref<number | null>(null)

// Toast相关
const toastVisible = ref(false)
const toastMessage = ref('')
const toastType = ref<'success' | 'error' | 'warning'>('success')

const totalPages = computed(() => Math.ceil(total.value / size.value))

const showToast = (message: string, type: 'success' | 'error' | 'warning' = 'success') => {
  toastMessage.value = message
  toastType.value = type
  toastVisible.value = true
  setTimeout(() => { toastVisible.value = false }, 2500)
}

// 加载收藏列表
const loadCollections = async () => {
  loading.value = true
  try {
    const res = await getMyCollections({
      page: page.value,
      size: size.value
    })
    
    if (res.code === 200) {
      collectionList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载收藏列表失败:', error)
    showToast('加载失败，请重试', 'error')
  } finally {
    loading.value = false
  }
}

// 取消收藏
const handleUncollect = async (item: CollectedJob) => {
  if (!item.id || uncollectingId.value) return
  
  uncollectingId.value = item.id
  try {
    const res = await uncollectJob(item.id)
    if (res.code === 200) {
      showToast('已取消收藏', 'success')
      // 从列表中移除
      collectionList.value = collectionList.value.filter(c => c.id !== item.id)
      total.value = Math.max(0, total.value - 1)
      
      // 如果当前页没有数据了，且不是第一页，则回到上一页
      if (collectionList.value.length === 0 && page.value > 1) {
        page.value--
        loadCollections()
      }
    } else {
      showToast(res.message || '取消收藏失败', 'error')
    }
  } catch (error) {
    console.error('取消收藏失败:', error)
    showToast('取消收藏失败', 'error')
  } finally {
    uncollectingId.value = null
  }
}

// 查看职位详情
const viewDetail = (item: CollectedJob) => {
  if (isExpired(item)) {
    showToast('该职位已下架或过期', 'warning')
    return
  }
  router.push(`/seeker/jobs/${item.id}`)
}

// 跳转到职位列表
const goToJobs = () => {
  router.push('/seeker/jobs')
}

// 切换页码
const changePage = (newPage: number) => {
  page.value = newPage
  loadCollections()
}

// 判断职位是否已过期/下架
const isExpired = (item: CollectedJob): boolean => {
  // status: 1-招聘中, 2-已暂停, 3-已结束
  return item.status !== 1
}

// 获取职位类型名称
const getJobTypeName = (type: number) => {
  const types: Record<number, string> = { 1: '全职', 2: '兼职', 3: '实习' }
  return types[type] || ''
}

// 获取logo URL
const getLogoUrl = (logo: string) => {
  if (!logo) return ''
  if (logo.startsWith('http')) return logo
  return `http://localhost:8080${logo}`
}

// 格式化时间
const formatTime = (time?: string) => {
  if (!time) return '-'
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `今天 ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
  if (diff < 172800000) return `昨天 ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
  
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

onMounted(() => {
  loadCollections()
})
</script>


<style scoped lang="scss">
.collections-page {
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

.collections-list {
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

.collection-card {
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
  
  &.expired {
    opacity: 0.7;
    background: #f5f5f5;
    
    &:hover {
      background: #f0f0f0;
      transform: none;
    }
    
    .job-title {
      color: #909399 !important;
    }
    
    .salary {
      color: #c0c4cc !important;
    }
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
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 8px;
    
    .job-title {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      color: #1a1a2e;
    }
    
    .salary {
      font-size: 16px;
      font-weight: 600;
      color: #f56c6c;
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
  }
  
  .card-tags {
    display: flex;
    gap: 8px;
    margin-bottom: 8px;
    
    .tag {
      padding: 2px 8px;
      background: #f0f0f0;
      border-radius: 4px;
      font-size: 12px;
      color: #909399;
    }
  }
  
  .card-bottom {
    font-size: 13px;
    color: #909399;
    
    .expired-tag {
      color: #e6a23c;
      display: flex;
      align-items: center;
      gap: 4px;
      
      .icon {
        font-size: 14px;
      }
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
    
    &:hover:not(:disabled) {
      border-color: #67c23a;
      color: #67c23a;
    }
    
    &:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }
    
    &.uncollect {
      &:hover:not(:disabled) {
        border-color: #f56c6c;
        color: #f56c6c;
      }
    }
    
    &.detail {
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

.toast {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  border-radius: 8px;
  font-size: 14px;
  z-index: 9999;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  
  &.toast-success { background: #f0f9eb; color: #67c23a; border: 1px solid #e1f3d8; }
  &.toast-error { background: #fef0f0; color: #f56c6c; border: 1px solid #fde2e2; }
  &.toast-warning { background: #fdf6ec; color: #e6a23c; border: 1px solid #faecd8; }
}

@media (max-width: 768px) {
  .collection-card {
    flex-direction: column;
  }
  
  .card-right {
    flex-direction: row;
    width: 100%;
  }
  
  .card-top {
    flex-direction: column;
    align-items: flex-start !important;
  }
}
</style>
