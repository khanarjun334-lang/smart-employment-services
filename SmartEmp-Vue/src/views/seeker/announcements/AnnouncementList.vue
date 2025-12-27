<template>
  <div class="announcements-page">
    <!-- 分类标签 -->
    <div class="filter-section">
      <div class="filter-group">
        <span class="filter-label">公告类型:</span>
        <div class="filter-options">
          <button 
            v-for="item in categoryOptions" 
            :key="item.value"
            class="filter-btn"
            :class="{ active: activeCategory === item.value }"
            @click="handleCategoryChange(item.value)"
          >
            {{ item.label }}
          </button>
        </div>
      </div>
    </div>

    <!-- 公告列表 -->
    <div class="announcements-list">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="announcementList.length === 0" class="empty-state">
        <div class="empty-icon">📢</div>
        <p>暂无招聘公告</p>
      </div>

      <template v-else>
        <div 
          v-for="item in announcementList" 
          :key="item.id"
          class="announcement-card"
          @click="viewDetail(item.id)"
        >
          <div class="card-header">
            <span class="type-tag" :class="getTypeClass(item.type)">
              {{ getTypeName(item.type) }}
            </span>
            <span class="publish-time">
              🕐 {{ formatTime(item.publishTime) }}
            </span>
          </div>
          
          <h3 class="announcement-title">{{ item.title }}</h3>
          
          <p class="announcement-summary">
            {{ item.content }}
          </p>
          
          <div class="announcement-info">
            <div class="info-item" v-if="item.source">
              <span class="info-icon">📍</span>
              <span>来源: {{ item.source }}</span>
            </div>
            <div class="info-item" v-if="item.author">
              <span class="info-icon">✍️</span>
              <span>作者: {{ item.author }}</span>
            </div>
          </div>
          
          <div class="card-footer">
            <div class="view-count">
              👁 {{ item.viewCount || 0 }} 次浏览
            </div>
            <button class="detail-btn" @click.stop="viewDetail(item.id)">
              查看详情
            </button>
          </div>
        </div>
      </template>
    </div>

    <!-- 分页 -->
    <div v-if="total > pageSize" class="pagination">
      <button 
        class="page-btn" 
        :disabled="page === 1"
        @click="changePage(page - 1)"
      >
        上一页
      </button>
      <div class="page-numbers">
        <button 
          v-for="p in displayPages" 
          :key="p"
          class="page-num"
          :class="{ active: p === page }"
          @click="changePage(p)"
        >
          {{ p }}
        </button>
      </div>
      <button 
        class="page-btn" 
        :disabled="page >= totalPages"
        @click="changePage(page + 1)"
      >
        下一页
      </button>
      <span class="page-info">共 {{ total }} 条</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()

// 类型: 1-就业政策, 2-行业动态, 3-招聘会, 4-就业指导
const categoryOptions = [
  { label: '全部公告', value: '' },
  { label: '就业政策', value: 1 },
  { label: '行业动态', value: 2 },
  { label: '招聘会', value: 3 },
  { label: '就业指导', value: 4 }
]

// 类型映射（用于显示）
const typeMap: Record<number, string> = {
  1: '就业政策',
  2: '行业动态',
  3: '招聘会',
  4: '就业指导'
}

const activeCategory = ref<number | ''>(``)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const announcementList = ref<any[]>([])

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const displayPages = computed(() => {
  const pages: number[] = []
  const start = Math.max(1, page.value - 2)
  const end = Math.min(totalPages.value, page.value + 2)
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  return pages
})

// 获取类型名称
const getTypeName = (type: number) => {
  return typeMap[type] || '其他'
}

// 获取类型样式类名
const getTypeClass = (type: number) => {
  const classMap: Record<number, string> = {
    1: 'type-info',      // 就业政策
    2: 'type-warning',   // 行业动态
    3: 'type-danger',    // 招聘会
    4: 'type-success'    // 就业指导
  }
  return classMap[type] || 'type-default'
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 分类切换
const handleCategoryChange = (value: number | '') => {
  activeCategory.value = value
  page.value = 1
  loadData()
}

// 切换页码
const changePage = (newPage: number) => {
  page.value = newPage
  loadData()
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/seeker/announcements', {
      params: {
        page: page.value,
        size: pageSize.value,
        type: activeCategory.value || undefined
      }
    })
    
    if (res.code === 200) {
      announcementList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载公告列表失败:', error)
    // 如果后端接口还没准备好，使用模拟数据
    announcementList.value = [
      {
        id: 1,
        type: 3, // 招聘会
        title: '2025春季综合类人才招聘会',
        content: '百家知名企业参展，提供优质就业岗位，欢迎广大求职者参加',
        source: '市人才市场一楼大厅',
        author: '市人力资源和社会保障局',
        publishTime: '2025-01-15 10:00:00',
        viewCount: 1250
      },
      {
        id: 2,
        type: 2, // 行业动态
        title: '知名互联网公司校园宣讲会',
        content: '公司介绍、岗位需求、招聘流程详解，现场接受简历投递',
        source: '大学生活动中心',
        author: 'XX科技有限公司',
        publishTime: '2025-01-18 15:30:00',
        viewCount: 890
      },
      {
        id: 3,
        type: 1, // 就业政策
        title: '应届毕业生就业补贴政策解读',
        content: '详细介绍2025年应届毕业生就业创业补贴申请条件和流程',
        source: '线上直播',
        author: '就业指导中心',
        publishTime: '2025-01-20 09:00:00',
        viewCount: 2340
      }
    ]
    total.value = 3
  } finally {
    loading.value = false
  }
}

// 查看详情
const viewDetail = (id: number) => {
  router.push(`/seeker/announcements/${id}`)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.announcements-page {
  min-height: calc(100vh - 200px);
}

.filter-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.filter-group {
  display: flex;
  align-items: flex-start;
  
  .filter-label {
    min-width: 80px;
    font-size: 14px;
    color: #606266;
    padding-top: 8px;
  }
  
  .filter-options {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    flex: 1;
  }
}

.filter-btn {
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
  font-size: 14px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s;
  
  &:hover {
    border-color: #67c23a;
    color: #67c23a;
  }
  
  &.active {
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    border-color: transparent;
    color: #fff;
  }
}

.announcements-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.loading-state,
.empty-state {
  background: #fff;
  border-radius: 12px;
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
    margin: 0;
    font-size: 16px;
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.announcement-card {
  background: #fff;
  padding: 24px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    .type-tag {
      padding: 6px 14px;
      border-radius: 16px;
      font-size: 13px;
      font-weight: 500;
      
      &.type-danger {
        background: #fef0f0;
        color: #f56c6c;
      }
      
      &.type-warning {
        background: #fdf6ec;
        color: #e6a23c;
      }
      
      &.type-success {
        background: #f0f9eb;
        color: #67c23a;
      }
      
      &.type-info {
        background: #f4f4f5;
        color: #909399;
      }
      
      &.type-default {
        background: #ecf5ff;
        color: #409eff;
      }
    }
    
    .publish-time {
      font-size: 14px;
      color: #909399;
    }
  }
  
  .announcement-title {
    font-size: 20px;
    font-weight: 600;
    color: #1a1a2e;
    margin: 0 0 12px 0;
    line-height: 1.4;
  }
  
  .announcement-summary {
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
    margin: 0 0 16px 0;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  
  .announcement-info {
    display: flex;
    flex-wrap: wrap;
    gap: 24px;
    margin-bottom: 16px;
    padding-bottom: 16px;
    border-bottom: 1px solid #f0f0f0;
    
    .info-item {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 14px;
      color: #606266;
      
      .info-icon {
        font-size: 16px;
      }
    }
  }
  
  .card-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .view-count {
      font-size: 14px;
      color: #909399;
    }
    
    .detail-btn {
      padding: 10px 20px;
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
      border: none;
      border-radius: 8px;
      color: #fff;
      font-size: 14px;
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover {
        transform: translateY(-1px);
        box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
      }
    }
  }
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  margin-top: 24px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  
  .page-btn {
    padding: 8px 16px;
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
  
  .page-numbers {
    display: flex;
    gap: 8px;
    
    .page-num {
      width: 36px;
      height: 36px;
      border: 1px solid #dcdfe6;
      background: #fff;
      color: #606266;
      font-size: 14px;
      border-radius: 6px;
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover {
        border-color: #67c23a;
        color: #67c23a;
      }
      
      &.active {
        background: linear-gradient(135deg, #67c23a, #4a9c2d);
        border-color: transparent;
        color: #fff;
      }
    }
  }
  
  .page-info {
    font-size: 14px;
    color: #909399;
    margin-left: 12px;
  }
}

@media (max-width: 768px) {
  .announcement-info {
    flex-direction: column;
    gap: 12px !important;
  }
  
  .card-footer {
    flex-direction: column;
    gap: 12px;
    
    .detail-btn {
      width: 100%;
    }
  }
}
</style>
