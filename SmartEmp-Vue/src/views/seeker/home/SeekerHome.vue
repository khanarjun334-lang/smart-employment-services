<template>
  <div class="seeker-home">
    <!-- 搜索区域 -->
    <div class="search-section">
      <div class="search-container">
        <h2 class="search-title">找到心仪的工作</h2>
        <div class="search-box">
          <el-select v-model="searchType" placeholder="职位类型" class="search-type">
            <el-option label="职位名称" value="position" />
            <el-option label="公司名称" value="company" />
          </el-select>
          <el-input 
            v-model="searchKeyword" 
            placeholder="搜索职位、公司" 
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" size="large" class="search-btn" @click="handleSearch">
            搜索
          </el-button>
        </div>
        
        <!-- 热门搜索标签 -->
        <div class="hot-tags">
          <span class="tag-label">热门:</span>
          <el-tag 
            v-for="tag in hotTags" 
            :key="tag" 
            class="hot-tag"
            @click="searchByTag(tag)"
          >
            {{ tag }}
          </el-tag>
        </div>
      </div>
    </div>

    <!-- 招聘活动轮播 -->
    <div class="announcement-carousel">
      <el-carousel height="300px" :interval="5000">
        <el-carousel-item v-for="item in announcements" :key="item.id">
          <div class="carousel-item" :style="{ background: item.background }">
            <div class="carousel-content">
              <h3>{{ item.title }}</h3>
              <p>{{ item.description }}</p>
              <el-button type="primary" size="large" @click="viewAnnouncement(item.id)">
                查看详情
              </el-button>
            </div>
            <div class="carousel-image">
              <img :src="item.image" :alt="item.title" />
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 职位分类导航 -->
    <div class="category-section">
      <h3 class="section-title">热门职位分类</h3>
      <div class="category-grid">
        <div 
          v-for="category in categories" 
          :key="category.id"
          class="category-card"
          @click="searchByCategory(category)"
        >
          <el-icon :size="32" :color="getCategoryColor(category.name)">
            <component :is="getCategoryIcon(category.name)" />
          </el-icon>
          <div class="category-name">{{ category.name }}</div>
          <div class="category-count">{{ category.count }} 个职位</div>
        </div>
      </div>
    </div>

    <!-- 热门职位推荐 -->
    <div class="job-section">
      <div class="section-header">
        <h3 class="section-title">热门职位</h3>
        <el-button text type="primary" @click="viewMore">
          查看更多 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      
      <div class="job-grid">
        <div 
          v-for="job in hotJobs" 
          :key="job.id"
          class="job-card"
          @click="viewJobDetail(job.id)"
        >
          <div class="job-header">
            <div class="job-title">{{ job.positionName }}</div>
            <div class="job-salary">{{ job.salaryRange }}</div>
          </div>
          
          <div class="job-tags">
            <el-tag size="small" v-if="job.education">{{ job.education }}</el-tag>
            <el-tag size="small" v-if="job.workYears">{{ job.workYears }}</el-tag>
            <el-tag size="small" type="info">{{ job.city }}</el-tag>
          </div>
          
          <div class="company-info">
            <el-avatar :size="40" :src="getLogoUrl(job.companyLogo)" />
            <div class="company-details">
              <div class="company-name">{{ job.companyName }}</div>
              <div class="company-industry">{{ job.industry }}</div>
            </div>
          </div>
          
          <div class="job-footer">
            <span class="publish-time">
              <el-icon><Clock /></el-icon>
              {{ formatTime(job.publishTime) }}
            </span>
            <el-button size="small" type="primary">投递简历</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 推荐公司 -->
    <div class="company-section">
      <div class="section-header">
        <h3 class="section-title">推荐企业</h3>
        <el-button text type="primary" @click="viewAllCompanies">
          查看更多 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      
      <div class="company-grid">
        <div 
          v-for="company in recommendCompanies" 
          :key="company.id"
          class="company-card"
          @click="viewCompany(company.id)"
        >
          <el-avatar :size="80" :src="getLogoUrl(company.companyLogo)" class="company-logo" />
          <div class="company-name">{{ company.companyName }}</div>
          <div class="company-info-text">
            <span>{{ company.industry }}</span> · <span>{{ company.scale }}</span>
          </div>
          <div class="company-jobs">在招 {{ company.jobCount }} 个职位</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Search, ArrowRight, Clock, 
  Monitor, ShoppingCart, TrendCharts, 
  Service, DataAnalysis, Management 
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

// 搜索相关
const searchType = ref('position')
const searchKeyword = ref('')
const hotTags = ref(['Java工程师', '前端开发', '产品经理', 'UI设计师', '数据分析'])

// 招聘活动轮播
const announcements = ref<any[]>([])

// 职位分类
const categories = ref<any[]>([])

// 分类图标映射
const categoryIcons: Record<string, any> = {
  'IT/互联网': Monitor,
  '技术': Monitor,
  '销售/客服': Service,
  '销售': Service,
  '市场/运营': TrendCharts,
  '市场': TrendCharts,
  '产品/设计': Management,
  '设计': Management,
  '金融/财务': ShoppingCart,
  '财务': ShoppingCart,
  '数据分析': DataAnalysis,
  '行政': Service,
  '人事': Management,
  '运营': TrendCharts
}

// 分类颜色映射
const categoryColors: Record<string, string> = {
  'IT/互联网': '#409eff',
  '技术': '#409eff',
  '销售/客服': '#67c23a',
  '销售': '#67c23a',
  '市场/运营': '#e6a23c',
  '市场': '#e6a23c',
  '产品/设计': '#f56c6c',
  '设计': '#f56c6c',
  '金融/财务': '#909399',
  '财务': '#909399',
  '数据分析': '#c45656',
  '行政': '#67c23a',
  '人事': '#e6a23c',
  '运营': '#409eff'
}

// 热门职位
const hotJobs = ref<any[]>([])

// 推荐公司
const recommendCompanies = ref<any[]>([])

// 搜索处理
const handleSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  router.push({
    path: '/seeker/jobs',
    query: { keyword: searchKeyword.value, type: searchType.value }
  })
}

const searchByTag = (tag: string) => {
  searchKeyword.value = tag
  handleSearch()
}

const searchByCategory = (category: any) => {
  router.push({
    path: '/seeker/jobs',
    query: { categoryId: category.id, categoryName: category.name }
  })
}

// 查看职位详情
const viewJobDetail = (id: number) => {
  router.push(`/seeker/jobs/${id}`)
}

// 查看公告详情
const viewAnnouncement = (id: number) => {
  router.push(`/seeker/announcements/${id}`)
}

// 查看公司
const viewCompany = (id: number) => {
  router.push(`/seeker/companies/${id}`)
}

const viewMore = () => {
  router.push('/seeker/jobs')
}

const viewAllCompanies = () => {
  router.push('/seeker/companies')
}

// 获取logo URL
const getLogoUrl = (logo: string) => {
  if (!logo) return ''
  if (logo.startsWith('http')) return logo
  return `http://localhost:8080${logo}`
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString()
}

// 加载轮播公告
const loadCarouselAnnouncements = async () => {
  try {
    const response = await request.get('/public/announcements/carousel', {
      params: { limit: 5 }
    })
    if (response.code === 200 && response.data && response.data.length > 0) {
      announcements.value = response.data.map((item: any) => ({
        id: item.id,
        title: item.title,
        description: item.content ? item.content.substring(0, 50) + '...' : '',
        background: '#1a1a2e',
        image: item.coverImage ? getLogoUrl(item.coverImage) : '/images/announcement1.png'
      }))
    } else {
      // 如果没有公告数据，使用默认数据
      announcements.value = [
        {
          id: 0,
          title: '欢迎使用智慧就业平台',
          description: '海量优质岗位，助力您的职业发展',
          background: '#1a1a2e',
          image: '/images/announcement1.png'
        }
      ]
    }
  } catch (error) {
    console.error('加载轮播公告失败:', error)
    // 加载失败时使用默认数据
    announcements.value = [
      {
        id: 0,
        title: '欢迎使用智慧就业平台',
        description: '海量优质岗位，助力您的职业发展',
        background: '#1a1a2e',
        image: '/images/announcement1.png'
      }
    ]
  }
}

// 加载热门职位
const loadHotJobs = async () => {
  try {
    const response = await request.get('/seeker/jobs', {
      params: { page: 1, size: 8, sortField: 'viewCount', sortOrder: 'desc' }
    })
    if (response.code === 200) {
      hotJobs.value = response.data.records
    }
  } catch (error) {
    console.error('加载热门职位失败:', error)
  }
}

// 加载推荐公司
const loadRecommendCompanies = async () => {
  try {
    const response = await request.get('/seeker/companies', {
      params: { page: 1, size: 8 }
    })
    if (response.code === 200) {
      recommendCompanies.value = response.data.records
    }
  } catch (error) {
    console.error('加载推荐公司失败:', error)
  }
}

// 加载职位分类统计
const loadCategoryStats = async () => {
  try {
    const response = await request.get('/public/job-categories/stats')
    if (response.code === 200) {
      categories.value = response.data || []
    }
  } catch (error) {
    console.error('加载分类统计失败:', error)
  }
}

// 获取分类图标
const getCategoryIcon = (name: string) => {
  // 尝试精确匹配
  if (categoryIcons[name]) return categoryIcons[name]
  // 尝试模糊匹配
  for (const key of Object.keys(categoryIcons)) {
    if (name.includes(key) || key.includes(name)) {
      return categoryIcons[key]
    }
  }
  return Monitor // 默认图标
}

// 获取分类颜色
const getCategoryColor = (name: string) => {
  // 尝试精确匹配
  if (categoryColors[name]) return categoryColors[name]
  // 尝试模糊匹配
  for (const key of Object.keys(categoryColors)) {
    if (name.includes(key) || key.includes(name)) {
      return categoryColors[key]
    }
  }
  return '#67c23a' // 默认颜色
}

onMounted(() => {
  loadCarouselAnnouncements()
  loadHotJobs()
  loadRecommendCompanies()
  loadCategoryStats()
})
</script>

<style scoped lang="scss">
.seeker-home {
  max-width: 1200px;
  margin: 0 auto;
  
  // 搜索区域 - 黑绿配色，无渐变
  .search-section {
    background-color: #1a1a2e;
    padding: 60px 0;
    margin: -24px 0 32px;
    border-radius: 0 0 16px 16px;
    
    .search-container {
      max-width: 100%;
      margin: 0 auto;
      text-align: center;
      padding: 0 20px;
    }
    
    .search-title {
      color: white;
      font-size: 32px;
      margin-bottom: 32px;
      font-weight: 600;
    }
    
    .search-box {
      display: flex;
      gap: 12px;
      background: white;
      padding: 8px;
      border-radius: 8px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      
      .search-type {
        width: 140px;
      }
      
      .search-input {
        flex: 1;
      }
      
      .search-btn {
        width: 120px;
        background-color: #67C23A !important;
        border-color: #67C23A !important;
      }
    }
    
    .hot-tags {
      margin-top: 24px;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 12px;
      
      .tag-label {
        color: rgba(255, 255, 255, 0.8);
        font-size: 14px;
      }
      
      .hot-tag {
        cursor: pointer;
        background: rgba(103, 194, 58, 0.2);
        border: 1px solid rgba(103, 194, 58, 0.4);
        color: #67C23A;
        
        &:hover {
          background: rgba(103, 194, 58, 0.3);
          color: #85CE61;
        }
      }
    }
  }
  
  // 轮播区域 - 黑绿配色，无渐变
  .announcement-carousel {
    max-width: 100%;
    margin: 0 auto 48px;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    
    .carousel-item {
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 60px;
      color: white;
      background-color: #1a1a2e;
      
      .carousel-content {
        flex: 1;
        
        h3 {
          font-size: 28px;
          margin-bottom: 16px;
          color: #67C23A;
        }
        
        p {
          font-size: 16px;
          margin-bottom: 24px;
          opacity: 0.9;
          color: #B8C5D6;
        }
        
        .el-button {
          background-color: #67C23A !important;
          border-color: #67C23A !important;
        }
      }
      
      .carousel-image {
        width: 300px;
        
        img {
          width: 100%;
          height: auto;
        }
      }
    }
  }
  
  // 分类区域
  .category-section {
    max-width: 100%;
    margin: 0 auto 48px;
    
    .category-grid {
      display: grid;
      grid-template-columns: repeat(6, 1fr);
      gap: 16px;
      
      .category-card {
        background: white;
        padding: 24px;
        border-radius: 12px;
        text-align: center;
        cursor: pointer;
        transition: all 0.3s;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
        
        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 4px 16px rgba(103, 194, 58, 0.2);
          border: 1px solid #67C23A;
        }
        
        .el-icon {
          color: #67C23A !important;
        }
        
        .category-name {
          font-size: 16px;
          font-weight: 500;
          margin: 12px 0 4px;
          color: #303133;
        }
        
        .category-count {
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }
  
  // 职位区域
  .job-section {
    max-width: 100%;
    margin: 0 auto 48px;
    
    .job-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 16px;
      
      .job-card {
        background: white;
        padding: 20px;
        border-radius: 12px;
        cursor: pointer;
        transition: all 0.3s;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
        
        &:hover {
          box-shadow: 0 4px 16px rgba(103, 194, 58, 0.2);
          border: 1px solid #67C23A;
        }
        
        .job-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 12px;
          
          .job-title {
            font-size: 16px;
            font-weight: 600;
            color: #303133;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            max-width: 60%;
          }
          
          .job-salary {
            font-size: 16px;
            color: #f56c6c;
            font-weight: bold;
          }
        }
        
        .job-tags {
          display: flex;
          gap: 6px;
          margin-bottom: 12px;
          flex-wrap: wrap;
        }
        
        .company-info {
          display: flex;
          align-items: center;
          gap: 10px;
          margin-bottom: 12px;
          padding-bottom: 12px;
          border-bottom: 1px solid #ebeef5;
          
          .company-details {
            flex: 1;
            overflow: hidden;
            
            .company-name {
              font-size: 13px;
              color: #606266;
              margin-bottom: 2px;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }
            
            .company-industry {
              font-size: 12px;
              color: #909399;
            }
          }
        }
        
        .job-footer {
          display: flex;
          justify-content: space-between;
          align-items: center;
          
          .publish-time {
            font-size: 12px;
            color: #909399;
            display: flex;
            align-items: center;
            gap: 4px;
          }
        }
      }
    }
  }
  
  // 公司区域
  .company-section {
    max-width: 100%;
    margin: 0 auto;
    
    .company-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 16px;
      
      .company-card {
        background: white;
        padding: 24px;
        border-radius: 12px;
        text-align: center;
        cursor: pointer;
        transition: all 0.3s;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
        
        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 4px 16px rgba(103, 194, 58, 0.2);
          border: 1px solid #67C23A;
        }
        
        .company-logo {
          margin-bottom: 12px;
        }
        
        .company-name {
          font-size: 15px;
          font-weight: 600;
          color: #303133;
          margin-bottom: 6px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
        
        .company-info-text {
          font-size: 13px;
          color: #909399;
          margin-bottom: 10px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
        
        .company-jobs {
          font-size: 13px;
          color: #67C23A;
        }
      }
    }
  }
  
  // 通用样式
  .section-title {
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 24px;
    color: #1a1a2e;
  }
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    .el-button {
      color: #67C23A !important;
    }
  }
}

@media (max-width: 768px) {
  .category-grid {
    grid-template-columns: repeat(3, 1fr) !important;
  }
  
  .job-grid {
    grid-template-columns: repeat(2, 1fr) !important;
  }
  
  .company-grid {
    grid-template-columns: repeat(2, 1fr) !important;
  }
}
</style>
