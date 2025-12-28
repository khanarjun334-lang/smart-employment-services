<template>
  <div class="companies-page">
    <!-- 筛选区域 -->
    <div class="filter-section">
      <div class="filter-group">
        <span class="filter-label">行业领域:</span>
        <div class="filter-options">
          <button 
            v-for="item in industryOptions" 
            :key="item.value"
            class="filter-btn"
            :class="{ active: filters.industry === item.value }"
            @click="setFilter('industry', item.value)"
          >
            {{ item.label }}
          </button>
        </div>
      </div>
      
      <div class="filter-group">
        <span class="filter-label">公司规模:</span>
        <div class="filter-options">
          <button 
            v-for="item in scaleOptions" 
            :key="item.value"
            class="filter-btn"
            :class="{ active: filters.scale === item.value }"
            @click="setFilter('scale', item.value)"
          >
            {{ item.label }}
          </button>
        </div>
      </div>
      
      <div class="filter-group">
        <span class="filter-label">所在城市:</span>
        <div class="filter-options">
          <select v-model="filters.city" class="city-select" @change="handleSearch">
            <option value="">全部城市</option>
            <option v-for="city in cityOptions" :key="city" :value="city">{{ city }}</option>
          </select>
        </div>
      </div>
    </div>

    <!-- 公司列表 -->
    <div class="companies-list">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="companiesList.length === 0" class="empty-state">
        <div class="empty-icon">🏢</div>
        <p>暂无公司信息</p>
      </div>

      <template v-else>
        <div 
          v-for="company in companiesList" 
          :key="company.id"
          class="company-card"
          @click="viewCompanyDetail(company.id)"
        >
          <div class="card-left">
            <div class="company-logo">
              <img v-if="company.companyLogo" :src="getLogoUrl(company.companyLogo)" alt="logo" />
              <span v-else>{{ company.companyName?.charAt(0) }}</span>
            </div>
          </div>
          
          <div class="card-main">
            <div class="card-top">
              <h3 class="company-name">{{ company.companyName }}</h3>
              <span v-if="company.verifyStatus === 2" class="verified-badge">
                ✓ 已认证
              </span>
            </div>
            
            <div class="company-tags">
              <span class="tag industry">{{ company.industry || '未知行业' }}</span>
              <span class="tag scale">{{ company.scale || '规模未知' }}</span>
              <span class="tag city">{{ company.city || '未知城市' }}</span>
            </div>
            
            <p class="company-intro">
              {{ company.description || '暂无公司简介' }}
            </p>
            
            <div v-if="company.welfare" class="company-welfare">
              <span class="welfare-label">福利:</span>
              <span class="welfare-text">{{ company.welfare }}</span>
            </div>
          </div>
          
          <div class="card-right">
            <div class="job-count">
              <span class="count-num">{{ company.jobCount || 0 }}</span>
              <span class="count-label">在招职位</span>
            </div>
            <button class="view-jobs-btn" @click.stop="viewJobs(company.id)">
              查看职位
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
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()

const filters = reactive({
  industry: '',
  scale: '',
  city: ''
})

const industryOptions = [
  { label: '全部', value: '' },
  { label: '互联网', value: '互联网' },
  { label: '金融', value: '金融' },
  { label: '教育', value: '教育' },
  { label: '制造业', value: '制造业' },
  { label: '医疗健康', value: '医疗健康' }
]

const scaleOptions = [
  { label: '全部', value: '' },
  { label: '0-20人', value: '0-20人' },
  { label: '20-99人', value: '20-99人' },
  { label: '100-499人', value: '100-499人' },
  { label: '500-999人', value: '500-999人' },
  { label: '1000人以上', value: '1000人以上' }
]

const cityOptions = ['北京', '上海', '广州', '深圳', '杭州', '成都', '武汉', '南京', '西安', '苏州', '天津', '重庆', '长沙', '郑州', '青岛', '大连', '厦门', '宁波', '东莞', '佛山', '合肥', '福州', '济南', '沈阳', '哈尔滨', '长春', '昆明', '南宁', '贵阳', '海口', '珠海', '无锡', '常州', '温州']

const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const companiesList = ref<any[]>([])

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

// 设置筛选条件
const setFilter = (key: string, value: string) => {
  (filters as any)[key] = value
  page.value = 1
  handleSearch()
}

// 搜索公司
const handleSearch = async () => {
  loading.value = true
  try {
    const res = await request.get('/seeker/companies', {
      params: {
        page: page.value,
        size: pageSize.value,
        industry: filters.industry || undefined,
        scale: filters.scale || undefined,
        city: filters.city || undefined
      }
    })
    
    if (res.code === 200) {
      companiesList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载公司列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 切换页码
const changePage = (newPage: number) => {
  page.value = newPage
  handleSearch()
}

// 获取logo URL
const getLogoUrl = (logo: string) => {
  if (!logo) return ''
  if (logo.startsWith('http')) return logo
  return `http://localhost:8080${logo}`
}

// 查看公司详情
const viewCompanyDetail = (id: number) => {
  router.push(`/seeker/companies/${id}`)
}

// 查看公司职位
const viewJobs = (companyId: number) => {
  router.push({
    path: '/seeker/jobs',
    query: { companyId: String(companyId) }
  })
}

onMounted(() => {
  handleSearch()
})
</script>

<style scoped lang="scss">
.companies-page {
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
  margin-bottom: 16px;
  
  &:last-child {
    margin-bottom: 0;
  }
  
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

.city-select {
  padding: 8px 32px 8px 16px;
  border: 1px solid #dcdfe6;
  border-radius: 20px;
  font-size: 14px;
  color: #606266;
  background: #fff url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23909399' d='M2 4l4 4 4-4z'/%3E%3C/svg%3E") no-repeat right 12px center;
  appearance: none;
  cursor: pointer;
  min-width: 120px;
  
  &:focus {
    outline: none;
    border-color: #67c23a;
  }
}

.companies-list {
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

.company-card {
  display: flex;
  gap: 20px;
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }
}

.card-left {
  .company-logo {
    width: 80px;
    height: 80px;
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
      font-size: 32px;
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
    margin-bottom: 12px;
    
    .company-name {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
      color: #1a1a2e;
    }
    
    .verified-badge {
      padding: 4px 10px;
      background: #f0f9eb;
      color: #67c23a;
      font-size: 12px;
      border-radius: 12px;
    }
  }
  
  .company-tags {
    display: flex;
    gap: 8px;
    margin-bottom: 12px;
    flex-wrap: wrap;
    
    .tag {
      padding: 4px 12px;
      border-radius: 12px;
      font-size: 12px;
      
      &.industry {
        background: #ecf5ff;
        color: #409eff;
      }
      
      &.scale {
        background: #f4f4f5;
        color: #909399;
      }
      
      &.city {
        background: #fdf6ec;
        color: #e6a23c;
      }
    }
  }
  
  .company-intro {
    margin: 0 0 12px 0;
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  
  .company-welfare {
    font-size: 13px;
    
    .welfare-label {
      color: #67c23a;
      margin-right: 8px;
    }
    
    .welfare-text {
      color: #909399;
    }
  }
}

.card-right {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  min-width: 100px;
  
  .job-count {
    text-align: center;
    
    .count-num {
      display: block;
      font-size: 28px;
      font-weight: 700;
      color: #67c23a;
    }
    
    .count-label {
      font-size: 12px;
      color: #909399;
    }
  }
  
  .view-jobs-btn {
    padding: 10px 20px;
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    border: none;
    border-radius: 8px;
    color: #fff;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;
    white-space: nowrap;
    
    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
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
}

@media (max-width: 768px) {
  .company-card {
    flex-direction: column;
  }
  
  .card-right {
    flex-direction: row;
    justify-content: space-between;
    width: 100%;
    padding-top: 16px;
    border-top: 1px solid #f0f0f0;
  }
}
</style>
