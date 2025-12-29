<template>
  <div class="jobs-page">
    <!-- 搜索栏 -->
    <div class="search-section">
      <div class="search-row">
        <div class="search-input-wrap">
          <span class="search-label">关键词</span>
          <input 
            v-model="searchForm.keyword"
            type="text"
            class="search-input"
            placeholder="请输入职位名称或公司名称"
          />
        </div>
        
        <div class="filter-item">
          <span class="filter-label">城市</span>
          <select v-model="searchForm.city" class="filter-select">
            <option value="">全部城市</option>
            <option v-for="city in cityOptions" :key="city" :value="city">{{ city }}</option>
          </select>
        </div>
        
        <div class="filter-item">
          <span class="filter-label">分类</span>
          <select v-model="searchForm.categoryId" class="filter-select">
            <option :value="null">全部分类</option>
            <option v-for="cat in categoryOptions" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
          </select>
        </div>
        
        <div class="filter-item">
          <span class="filter-label">学历</span>
          <select v-model="searchForm.education" class="filter-select">
            <option value="">不限学历</option>
            <option v-for="edu in educationOptions" :key="edu" :value="edu">{{ edu }}</option>
          </select>
        </div>
        
        <div class="filter-item">
          <span class="filter-label">排序</span>
          <select v-model="searchForm.sortField" class="filter-select">
            <option value="publishTime">最新发布</option>
            <option value="viewCount">浏览最多</option>
            <option value="applyCount">投递最多</option>
          </select>
        </div>
        
        <div class="search-btns">
          <button class="btn-search" @click="handleSearch">🔍 搜索</button>
          <button class="btn-reset" @click="handleReset">重置</button>
        </div>
      </div>
    </div>

    <!-- 职位列表 -->
    <div class="jobs-list">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="jobList.length === 0" class="empty-state">
        <div class="empty-icon">💼</div>
        <p>暂无职位</p>
      </div>

      <template v-else>
        <div 
          v-for="job in jobList" 
          :key="job.id"
          class="job-card"
          @click="viewJobDetail(job.id)"
        >
          <div class="card-main">
            <div class="card-top">
              <h3 class="job-title">{{ job.title || job.positionName }}</h3>
              <span class="job-salary">{{ formatSalary(job) }}</span>
            </div>
            
            <div class="company-info">
              <span class="company-name">{{ job.companyName }}</span>
              <span v-if="job.verifyStatus === 2" class="verified">✓ 已认证</span>
            </div>
            
            <div class="job-tags">
              <span class="tag city" v-if="job.city">{{ job.city }}</span>
              <span class="tag edu" v-if="job.education">{{ job.education }}</span>
              <span class="tag exp" v-if="job.experience">{{ job.experience }}</span>
              <span class="tag type" v-if="job.jobType">{{ getJobType(job.jobType) }}</span>
            </div>
            
            <p class="job-desc">{{ job.description || job.jobDescription }}</p>
            
            <div class="job-welfare" v-if="job.welfare">
              <span class="welfare-label">福利:</span>
              <span class="welfare-text">{{ job.welfare }}</span>
            </div>
          </div>
          
          <div class="card-right">
            <div class="company-logo">
              <img v-if="job.companyLogo" :src="getLogoUrl(job.companyLogo)" alt="logo" />
              <span v-else>{{ (job.companyName || '企').charAt(0) }}</span>
            </div>
            <div class="job-stats">
              <span>👁 {{ job.viewCount || 0 }}</span>
              <span>📤 {{ job.applyCount || job.applicationCount || 0 }}</span>
            </div>
            <button class="apply-btn" @click.stop="handleApply(job)">
              立即投递
            </button>
          </div>
        </div>
      </template>
    </div>

    <!-- 分页 -->
    <div v-if="total > searchForm.size" class="pagination">
      <button 
        class="page-btn" 
        :disabled="searchForm.page === 1"
        @click="changePage(searchForm.page - 1)"
      >
        上一页
      </button>
      <div class="page-numbers">
        <button 
          v-for="p in displayPages" 
          :key="p"
          class="page-num"
          :class="{ active: p === searchForm.page }"
          @click="changePage(p)"
        >
          {{ p }}
        </button>
      </div>
      <button 
        class="page-btn" 
        :disabled="searchForm.page >= totalPages"
        @click="changePage(searchForm.page + 1)"
      >
        下一页
      </button>
      <span class="page-info">共 {{ total }} 条</span>
    </div>

    <!-- 职位详情弹窗 -->
    <div v-if="detailVisible" class="modal-overlay" @click.self="detailVisible = false">
      <div class="modal-content">
        <div class="modal-header">
          <h2>职位详情</h2>
          <button class="close-btn" @click="detailVisible = false">✕</button>
        </div>
        
        <div v-if="currentJob" class="modal-body">
          <div class="detail-top">
            <h3 class="detail-title">{{ currentJob.title || currentJob.positionName }}</h3>
            <span class="detail-salary">{{ formatSalary(currentJob) }}</span>
          </div>
          
          <div class="detail-section">
            <h4>公司信息</h4>
            <p><span class="label">公司名称:</span> {{ currentJob.companyName }}</p>
            <p><span class="label">工作地点:</span> {{ currentJob.city }} {{ currentJob.address || currentJob.workAddress }}</p>
          </div>
          
          <div class="detail-section">
            <h4>职位要求</h4>
            <p><span class="label">学历要求:</span> {{ currentJob.education || '不限' }}</p>
            <p><span class="label">经验要求:</span> {{ currentJob.experience || currentJob.workYears || '不限' }}</p>
            <p><span class="label">招聘人数:</span> {{ currentJob.recruitNum || currentJob.recruiterCount || '若干' }}人</p>
          </div>
          
          <div class="detail-section">
            <h4>职位描述</h4>
            <div class="detail-content" v-html="currentJob.description || currentJob.jobDescription"></div>
          </div>
          
          <div class="detail-section" v-if="currentJob.requirement || currentJob.jobRequirements">
            <h4>任职要求</h4>
            <div class="detail-content" v-html="currentJob.requirement || currentJob.jobRequirements"></div>
          </div>
          
          <div class="detail-section" v-if="currentJob.welfare">
            <h4>福利待遇</h4>
            <p>{{ currentJob.welfare }}</p>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn-secondary" @click="detailVisible = false">关闭</button>
          <button 
            class="btn-collect" 
            :class="{ collected: isCollected }"
            :disabled="collectLoading"
            @click="toggleCollect"
          >
            {{ isCollected ? '⭐ 已收藏' : '☆ 收藏' }}
          </button>
          <button class="btn-chat" @click="handleChat(currentJob)">💬 立即沟通</button>
          <button class="btn-primary" @click="handleApply(currentJob)">📤 立即投递</button>
        </div>
      </div>
    </div>

    <!-- 投递简历弹窗 -->
    <div v-if="applyVisible" class="modal-overlay" @click.self="applyVisible = false">
      <div class="modal-content modal-small">
        <div class="modal-header">
          <h2>投递简历</h2>
          <button class="close-btn" @click="applyVisible = false">✕</button>
        </div>
        
        <div class="modal-body">
          <div class="form-group">
            <label>选择简历</label>
            <select v-model="applyForm.resumeId" class="form-select">
              <option value="">请选择简历</option>
              <option 
                v-for="resume in resumeList" 
                :key="resume.id" 
                :value="resume.id"
              >
                {{ resume.resumeName }}
              </option>
            </select>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn-secondary" @click="applyVisible = false">取消</button>
          <button class="btn-primary" @click="submitApply">确认投递</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { seekerChatApi } from '@/api/chat'
import { collectJob, uncollectJob, checkCollected } from '@/api/seeker/collection'
import { cityOptions, educationOptions } from '@/utils/dict'

const router = useRouter()

const searchForm = reactive({
  page: 1,
  size: 10,
  keyword: '',
  city: '',
  education: '',
  categoryId: null as number | null,
  sortField: 'publishTime',
  sortOrder: 'desc'
})

const jobList = ref<any[]>([])
const total = ref(0)
const loading = ref(false)

// 分类选项
const categoryOptions = ref<any[]>([])

const detailVisible = ref(false)
const currentJob = ref<any>(null)
const isCollected = ref(false)
const collectLoading = ref(false)

const applyVisible = ref(false)
const applyForm = reactive({
  jobId: 0,
  resumeId: 0
})
const resumeList = ref<any[]>([])

const totalPages = computed(() => Math.ceil(total.value / searchForm.size))

const displayPages = computed(() => {
  const pages: number[] = []
  const start = Math.max(1, searchForm.page - 2)
  const end = Math.min(totalPages.value, searchForm.page + 2)
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  return pages
})

// 格式化薪资
const formatSalary = (job: any) => {
  // 优先使用 salaryMin/salaryMax 格式化为 k 格式
  if (job.salaryMin && job.salaryMax) {
    const min = job.salaryMin >= 1000 ? `${Math.round(job.salaryMin / 1000)}k` : job.salaryMin
    const max = job.salaryMax >= 1000 ? `${Math.round(job.salaryMax / 1000)}k` : job.salaryMax
    return `${min}-${max}`
  }
  if (job.salaryRange && job.salaryRange !== '面议') return job.salaryRange
  return '面议'
}

// 获取职位类型
const getJobType = (type: number) => {
  const types: Record<number, string> = {
    1: '全职',
    2: '兼职',
    3: '实习'
  }
  return types[type] || ''
}

// 获取logo URL
const getLogoUrl = (logo: string) => {
  if (!logo) return ''
  if (logo.startsWith('http')) return logo
  return `http://localhost:8080${logo}`
}

// 搜索职位
const handleSearch = async () => {
  loading.value = true
  try {
    const res = await request.get('/seeker/jobs', {
      params: searchForm
    })
    
    if (res.code === 200) {
      jobList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('搜索失败:', error)
  } finally {
    loading.value = false
  }
}

// 重置搜索
const handleReset = () => {
  Object.assign(searchForm, {
    page: 1,
    size: 10,
    keyword: '',
    city: '',
    education: '',
    categoryId: null,
    sortField: 'publishTime',
    sortOrder: 'desc'
  })
  handleSearch()
}

// 切换页码
const changePage = (newPage: number) => {
  searchForm.page = newPage
  handleSearch()
}

// 查看职位详情
const viewJobDetail = async (id: number) => {
  try {
    const res = await request.get(`/seeker/jobs/${id}`)
    if (res.code === 200) {
      currentJob.value = res.data
      detailVisible.value = true
      // 检查是否已收藏
      checkJobCollected(id)
    }
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

// 检查职位是否已收藏
const checkJobCollected = async (jobId: number) => {
  try {
    const res = await checkCollected(jobId)
    if (res.code === 200) {
      isCollected.value = res.data
    }
  } catch (error) {
    // 如果接口不存在，默认未收藏
    isCollected.value = false
  }
}

// 切换收藏状态
const toggleCollect = async () => {
  if (!currentJob.value || collectLoading.value) return
  
  collectLoading.value = true
  try {
    if (isCollected.value) {
      const res = await uncollectJob(currentJob.value.id)
      if (res.code === 200) {
        isCollected.value = false
        ElMessage.success('已取消收藏')
      }
    } else {
      const res = await collectJob(currentJob.value.id)
      if (res.code === 200) {
        isCollected.value = true
        ElMessage.success('收藏成功')
      }
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage.error('操作失败，请重试')
  } finally {
    collectLoading.value = false
  }
}

// 准备投递
const handleApply = async (job: any) => {
  applyForm.jobId = job.id
  
  try {
    const res = await request.get('/seeker/resumes', {
      params: { page: 1, size: 100 }
    })
    
    if (res.code === 200) {
      resumeList.value = res.data.records || []
      
      if (resumeList.value.length === 0) {
        ElMessageBox.confirm('您还没有简历，是否前往创建?', '提示', {
          confirmButtonText: '去创建',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          router.push('/seeker/resume')
        }).catch(() => {})
        return
      }
      
      const defaultResume = resumeList.value.find(r => r.isDefault === 1)
      if (defaultResume) {
        applyForm.resumeId = defaultResume.id
      }
      
      applyVisible.value = true
    }
  } catch (error) {
    console.error('加载简历失败:', error)
  }
}

// 提交投递
const submitApply = async () => {
  if (!applyForm.resumeId) {
    ElMessage.warning('请选择简历')
    return
  }
  
  try {
    const res = await request.post('/seeker/applications', applyForm)
    if (res.code === 200) {
      ElMessage.success('投递成功')
      applyVisible.value = false
      detailVisible.value = false
    } else {
      ElMessage.error(res.message || '投递失败')
    }
  } catch (error) {
    console.error('投递失败:', error)
  }
}

// 发起聊天
const handleChat = async (job: any) => {
  if (!job || !job.publisherId) {
    ElMessage.warning('无法获取企业信息')
    return
  }
  
  try {
    const res = await seekerChatApi.createOrGetSession(job.publisherId, job.id)
    if (res.code === 200) {
      detailVisible.value = false
      router.push(`/seeker/chat/${res.data.id}`)
    } else {
      ElMessage.error(res.msg || '创建会话失败')
    }
  } catch (error) {
    console.error('创建会话失败:', error)
  }
}

// 加载分类列表
const loadCategories = async () => {
  try {
    const res = await request.get('/public/job-categories/list')
    if (res.code === 200) {
      categoryOptions.value = res.data || []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

// 初始化搜索参数（从路由获取）
const initSearchParams = () => {
  const route = router.currentRoute.value
  if (route.query.keyword) {
    searchForm.keyword = route.query.keyword as string
  }
  if (route.query.categoryId) {
    searchForm.categoryId = Number(route.query.categoryId)
  }
}

onMounted(() => {
  loadCategories()
  initSearchParams()
  handleSearch()
})
</script>


<style scoped lang="scss">
.jobs-page {
  min-height: calc(100vh - 200px);
}

.search-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.search-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 16px;
}

.search-input-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .search-label {
    font-size: 14px;
    color: #606266;
    white-space: nowrap;
  }
  
  .search-input {
    width: 280px;
    padding: 10px 16px;
    border: 1px solid #dcdfe6;
    border-radius: 8px;
    font-size: 14px;
    transition: all 0.2s;
    
    &:focus {
      outline: none;
      border-color: #67c23a;
      box-shadow: 0 0 0 2px rgba(103, 194, 58, 0.1);
    }
    
    &::placeholder {
      color: #c0c4cc;
    }
  }
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .filter-label {
    font-size: 14px;
    color: #606266;
    white-space: nowrap;
  }
}

.filter-select {
  padding: 10px 32px 10px 16px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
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

.search-btns {
  display: flex;
  gap: 8px;
  margin-left: auto;
}

.btn-search {
  padding: 10px 24px;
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

.btn-reset {
  padding: 10px 24px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  color: #606266;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  
  &:hover {
    border-color: #67c23a;
    color: #67c23a;
  }
}

.jobs-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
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

.job-card {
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

.card-main {
  flex: 1;
  min-width: 0;
  
  .card-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
    
    .job-title {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
      color: #1a1a2e;
    }
    
    .job-salary {
      font-size: 18px;
      font-weight: 700;
      color: #f56c6c;
    }
  }
  
  .company-info {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
    
    .company-name {
      font-size: 14px;
      color: #606266;
    }
    
    .verified {
      padding: 2px 8px;
      background: #f0f9eb;
      color: #67c23a;
      font-size: 12px;
      border-radius: 10px;
    }
  }
  
  .job-tags {
    display: flex;
    gap: 8px;
    margin-bottom: 12px;
    flex-wrap: wrap;
    
    .tag {
      padding: 4px 12px;
      border-radius: 12px;
      font-size: 12px;
      
      &.city {
        background: #fdf6ec;
        color: #e6a23c;
      }
      
      &.edu {
        background: #ecf5ff;
        color: #409eff;
      }
      
      &.exp {
        background: #f4f4f5;
        color: #909399;
      }
      
      &.type {
        background: #fef0f0;
        color: #f56c6c;
      }
    }
  }
  
  .job-desc {
    margin: 0 0 12px 0;
    font-size: 14px;
    color: #909399;
    line-height: 1.6;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  
  .job-welfare {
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
  justify-content: space-between;
  min-width: 100px;
  
  .company-logo {
    width: 64px;
    height: 64px;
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
  
  .job-stats {
    display: flex;
    gap: 12px;
    font-size: 12px;
    color: #909399;
  }
  
  .apply-btn {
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
  
  .page-info {
    font-size: 14px;
    color: #909399;
    margin-left: 12px;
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
  z-index: 1000;
}

.modal-content {
  background: #fff;
  border-radius: 16px;
  width: 90%;
  max-width: 800px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  
  &.modal-small {
    max-width: 480px;
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  
  h2 {
    margin: 0;
    font-size: 18px;
    color: #1a1a2e;
  }
  
  .close-btn {
    width: 32px;
    height: 32px;
    border: none;
    background: #f5f5f5;
    border-radius: 50%;
    font-size: 16px;
    color: #909399;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      background: #e0e0e0;
      color: #606266;
    }
  }
}

.modal-body {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  
  .detail-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #f0f0f0;
    
    .detail-title {
      margin: 0;
      font-size: 22px;
      color: #1a1a2e;
    }
    
    .detail-salary {
      font-size: 22px;
      font-weight: 700;
      color: #f56c6c;
    }
  }
  
  .detail-section {
    margin-bottom: 24px;
    
    h4 {
      margin: 0 0 12px 0;
      font-size: 16px;
      color: #1a1a2e;
      padding-left: 12px;
      border-left: 3px solid #67c23a;
    }
    
    p {
      margin: 8px 0;
      font-size: 14px;
      color: #606266;
      line-height: 1.6;
      
      .label {
        color: #909399;
        margin-right: 8px;
      }
    }
    
    .detail-content {
      font-size: 14px;
      color: #606266;
      line-height: 1.8;
      white-space: pre-wrap;
    }
  }
  
  .form-group {
    margin-bottom: 20px;
    
    label {
      display: block;
      margin-bottom: 8px;
      font-size: 14px;
      color: #606266;
    }
    
    .form-select {
      width: 100%;
      padding: 12px 16px;
      border: 1px solid #dcdfe6;
      border-radius: 8px;
      font-size: 14px;
      color: #606266;
      background: #fff;
      cursor: pointer;
      
      &:focus {
        outline: none;
        border-color: #67c23a;
      }
    }
  }
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #f0f0f0;
  
  .btn-secondary {
    padding: 10px 24px;
    background: #fff;
    border: 1px solid #dcdfe6;
    border-radius: 8px;
    color: #606266;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      border-color: #c0c4cc;
    }
  }
  
  .btn-primary {
    padding: 10px 24px;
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
  
  .btn-chat {
    padding: 10px 24px;
    background: linear-gradient(135deg, #409eff, #337ecc);
    border: none;
    border-radius: 8px;
    color: #fff;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
    }
  }
  
  .btn-collect {
    padding: 10px 24px;
    background: #fff;
    border: 1px solid #e6a23c;
    border-radius: 8px;
    color: #e6a23c;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      background: #fdf6ec;
    }
    
    &.collected {
      background: linear-gradient(135deg, #e6a23c, #cf9236);
      border-color: transparent;
      color: #fff;
      
      &:hover {
        transform: translateY(-1px);
        box-shadow: 0 4px 12px rgba(230, 162, 60, 0.4);
      }
    }
    
    &:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }
  }
}

@media (max-width: 768px) {
  .search-row {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input-wrap .search-input {
    width: 100%;
  }
  
  .filter-item {
    width: 100%;
    
    .filter-select {
      flex: 1;
    }
  }
  
  .search-btns {
    margin-left: 0;
    justify-content: stretch;
    
    button {
      flex: 1;
    }
  }
  
  .job-card {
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
