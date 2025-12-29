<template>
  <div class="talent-page">
    <!-- 搜索筛选 -->
    <div class="search-section">
      <div class="search-row">
        <div class="search-input-wrap">
          <input 
            v-model="filters.keyword"
            type="text"
            class="search-input"
            placeholder="搜索姓名、职位、技能..."
            @keyup.enter="handleSearch"
          />
        </div>
        
        <div class="filter-item">
          <span class="filter-label">学历</span>
          <select v-model="filters.education" class="filter-select" @change="handleSearch">
            <option value="">不限</option>
            <option v-for="edu in educationOptions" :key="edu" :value="edu">{{ edu }}</option>
          </select>
        </div>
        
        <div class="filter-item">
          <span class="filter-label">工作年限</span>
          <select v-model="filters.workYears" class="filter-select" @change="handleSearch">
            <option value="">不限</option>
            <option v-for="year in workYearsOptions" :key="year" :value="year">{{ year }}</option>
          </select>
        </div>
        
        <div class="filter-item">
          <span class="filter-label">求职状态</span>
          <select v-model="filters.jobStatus" class="filter-select" @change="handleSearch">
            <option value="">全部</option>
            <option :value="1">在职看机会</option>
            <option :value="2">离职找工作</option>
            <option :value="3">应届生</option>
          </select>
        </div>
        
        <div class="search-btns">
          <button class="btn-search" @click="handleSearch">🔍 搜索</button>
          <button class="btn-reset" @click="handleReset">重置</button>
        </div>
      </div>
    </div>

    <!-- 人才列表 -->
    <div class="talent-list">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="talentList.length === 0" class="empty-state">
        <div class="empty-icon">👥</div>
        <p>暂无符合条件的人才</p>
      </div>

      <template v-else>
        <div 
          v-for="talent in talentList" 
          :key="talent.id"
          class="talent-card"
        >
          <div class="card-left">
            <div class="avatar">
              <img v-if="talent.avatar" :src="getAvatarUrl(talent.avatar)" alt="avatar" />
              <span v-else>{{ (talent.realName || '用').charAt(0) }}</span>
            </div>
          </div>
          
          <div class="card-main">
            <div class="card-top">
              <h3 class="talent-name">{{ talent.realName || '匿名用户' }}</h3>
              <span class="job-status" :class="getJobStatusClass(talent.jobStatus)">
                {{ getJobStatusName(talent.jobStatus) }}
              </span>
            </div>
            
            <div class="talent-info">
              <span v-if="talent.education">🎓 {{ talent.education }}</span>
              <span v-if="talent.graduateSchool">{{ talent.graduateSchool }}</span>
              <span v-if="talent.workYears">💼 {{ talent.workYears }}</span>
              <span v-if="talent.currentCity">📍 {{ talent.currentCity }}</span>
            </div>
            
            <div class="talent-expect">
              <span v-if="talent.expectedPosition" class="expect-item">
                <span class="label">期望职位:</span> {{ talent.expectedPosition }}
              </span>
              <span v-if="talent.expectedSalaryMin || talent.expectedSalaryMax" class="expect-item salary">
                <span class="label">期望薪资:</span> {{ formatSalary(talent) }}
              </span>
              <span v-if="talent.expectedCity" class="expect-item">
                <span class="label">期望城市:</span> {{ talent.expectedCity }}
              </span>
            </div>
            
            <p v-if="talent.selfIntroduction" class="talent-intro">
              {{ talent.selfIntroduction }}
            </p>
          </div>
          
          <div class="card-right">
            <button class="btn-view" @click="viewResume(talent)">查看简历</button>
            <button class="btn-chat" @click="handleChat(talent)">💬 沟通</button>
          </div>
        </div>
      </template>
    </div>

    <!-- 分页 -->
    <div v-if="total > filters.size" class="pagination">
      <button class="page-btn" :disabled="filters.page === 1" @click="changePage(filters.page - 1)">上一页</button>
      <div class="page-numbers">
        <button 
          v-for="p in displayPages" 
          :key="p"
          class="page-num"
          :class="{ active: p === filters.page }"
          @click="changePage(p)"
        >{{ p }}</button>
      </div>
      <button class="page-btn" :disabled="filters.page >= totalPages" @click="changePage(filters.page + 1)">下一页</button>
      <span class="page-info">共 {{ total }} 人</span>
    </div>

    <!-- 简历详情弹窗 -->
    <div v-if="resumeVisible" class="modal-overlay" @click.self="resumeVisible = false">
      <div class="modal-content modal-large">
        <div class="modal-header">
          <h2>简历详情</h2>
          <button class="close-btn" @click="resumeVisible = false">✕</button>
        </div>
        
        <div v-if="currentResume" class="modal-body">
          <div class="resume-header">
            <div class="resume-avatar">
              <img v-if="currentResume.avatar" :src="getAvatarUrl(currentResume.avatar)" alt="avatar" />
              <span v-else>{{ (currentResume.realName || '用').charAt(0) }}</span>
            </div>
            <div class="resume-basic">
              <h3>{{ currentResume.realName || '匿名用户' }}</h3>
              <div class="basic-info">
                <span v-if="currentResume.phone">📱 {{ currentResume.phone }}</span>
                <span v-if="currentResume.email">📧 {{ currentResume.email }}</span>
              </div>
            </div>
          </div>
          
          <div class="resume-section">
            <h4>📋 求职意向</h4>
            <div class="info-grid">
              <div class="info-item"><span class="label">期望职位:</span> {{ currentResume.expectedPosition || '-' }}</div>
              <div class="info-item"><span class="label">期望薪资:</span> {{ formatResumeSalary(currentResume) }}</div>
              <div class="info-item"><span class="label">期望城市:</span> {{ currentResume.expectedCity || '-' }}</div>
              <div class="info-item"><span class="label">到岗时间:</span> 随时</div>
            </div>
          </div>
          
          <div v-if="currentResume.summary" class="resume-section">
            <h4>✨ 自我评价</h4>
            <p class="summary-text">{{ currentResume.summary }}</p>
          </div>
          
          <div v-if="currentResume.workExperiences?.length" class="resume-section">
            <h4>💼 工作经历</h4>
            <div v-for="(item, index) in currentResume.workExperiences" :key="index" class="exp-item">
              <div class="exp-header">
                <span class="exp-title">{{ item.position }} - {{ item.companyName }}</span>
                <span class="exp-time">{{ item.startDate }} 至 {{ item.isCurrent ? '至今' : item.endDate }}</span>
              </div>
              <p class="exp-desc">{{ item.description }}</p>
            </div>
          </div>
          
          <div v-if="currentResume.educations?.length" class="resume-section">
            <h4>🎓 教育经历</h4>
            <div v-for="(item, index) in currentResume.educations" :key="index" class="exp-item">
              <div class="exp-header">
                <span class="exp-title">{{ item.schoolName }} - {{ item.major }}</span>
                <span class="exp-time">{{ item.degree }} | {{ item.startDate }} 至 {{ item.endDate }}</span>
              </div>
            </div>
          </div>
          
          <div v-if="currentResume.skills?.length" class="resume-section">
            <h4>🛠 技能特长</h4>
            <div class="skills-list">
              <div 
                v-for="skill in currentResume.skills" 
                :key="skill.id"
                class="skill-item"
              >
                <span class="skill-tag">{{ skill.skillName }}</span>
                <span v-if="skill.level" class="skill-level">{{ skill.level }}</span>
                <p v-if="skill.description" class="skill-desc">{{ skill.description }}</p>
              </div>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn-secondary" @click="resumeVisible = false">关闭</button>
          <button class="btn-primary" @click="handleChatFromModal">💬 立即沟通</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { companyChatApi } from '@/api/chat'

const router = useRouter()

const educationOptions = ['大专', '本科', '硕士', '博士']
const workYearsOptions = ['应届生', '1年以下', '1-3年', '3-5年', '5-10年', '10年以上']

const filters = reactive({
  page: 1,
  size: 10,
  keyword: '',
  education: '',
  workYears: '',
  jobStatus: '' as number | ''
})

const talentList = ref<any[]>([])
const total = ref(0)
const loading = ref(false)

const resumeVisible = ref(false)
const currentResume = ref<any>(null)
const currentTalent = ref<any>(null)

const totalPages = computed(() => Math.ceil(total.value / filters.size))
const displayPages = computed(() => {
  const pages: number[] = []
  const start = Math.max(1, filters.page - 2)
  const end = Math.min(totalPages.value, filters.page + 2)
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

const getJobStatusName = (status: number) => {
  const names: Record<number, string> = { 1: '在职看机会', 2: '离职找工作', 3: '应届生' }
  return names[status] || '求职中'
}

const getJobStatusClass = (status: number) => {
  const classes: Record<number, string> = { 1: 'status-info', 2: 'status-success', 3: 'status-warning' }
  return classes[status] || ''
}

const formatSalary = (talent: any) => {
  if (talent.expectedSalaryMin && talent.expectedSalaryMax) {
    // 数据库存储的是元为单位，需要转换为k（千）
    const minK = Math.round(talent.expectedSalaryMin / 1000)
    const maxK = Math.round(talent.expectedSalaryMax / 1000)
    return `${minK}k-${maxK}k`
  }
  if (talent.expectedSalaryMin) {
    const minK = Math.round(talent.expectedSalaryMin / 1000)
    return `${minK}k`
  }
  return '面议'
}

const formatResumeSalary = (resume: any) => {
  // 简历可能有 expectedSalary 字符串字段，或者 expectedSalaryMin/Max 数字字段
  if (resume.expectedSalary) {
    return resume.expectedSalary
  }
  if (resume.expectedSalaryMin && resume.expectedSalaryMax) {
    // 数据库存储的是元为单位，需要转换为k（千）
    const minK = Math.round(resume.expectedSalaryMin / 1000)
    const maxK = Math.round(resume.expectedSalaryMax / 1000)
    return `${minK}k-${maxK}k`
  }
  if (resume.expectedSalaryMin) {
    const minK = Math.round(resume.expectedSalaryMin / 1000)
    return `${minK}k`
  }
  return '-'
}

const getAvatarUrl = (avatar: string) => {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return `http://localhost:8080${avatar}`
}

const handleSearch = async () => {
  loading.value = true
  try {
    const res = await request.get('/company/talents', {
      params: {
        page: filters.page,
        size: filters.size,
        keyword: filters.keyword || undefined,
        education: filters.education || undefined,
        workYears: filters.workYears || undefined,
        jobStatus: filters.jobStatus || undefined
      }
    })
    if (res.code === 200) {
      talentList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('搜索失败:', error)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  Object.assign(filters, {
    page: 1,
    keyword: '',
    education: '',
    workYears: '',
    jobStatus: ''
  })
  handleSearch()
}

const changePage = (newPage: number) => {
  filters.page = newPage
  handleSearch()
}

const viewResume = async (talent: any) => {
  currentTalent.value = talent
  try {
    // 获取该用户的默认简历
    const res = await request.get(`/company/talents/${talent.userId}/resume`)
    if (res.code === 200) {
      currentResume.value = res.data
      resumeVisible.value = true
    } else {
      alert('该用户暂无公开简历')
    }
  } catch (error) {
    alert('获取简历失败')
  }
}

const handleChat = async (talent: any) => {
  try {
    const res = await companyChatApi.createOrGetSession(talent.userId)
    if (res.code === 200) {
      router.push(`/company/chat/${res.data.id}`)
    } else {
      alert(res.msg || '创建会话失败')
    }
  } catch (error) {
    alert('创建会话失败')
  }
}

const handleChatFromModal = () => {
  if (currentTalent.value) {
    resumeVisible.value = false
    handleChat(currentTalent.value)
  }
}

onMounted(() => handleSearch())
</script>


<style scoped lang="scss">
.talent-page {
  padding: 20px;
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
  .search-input {
    width: 260px;
    padding: 10px 16px;
    border: 1px solid #dcdfe6;
    border-radius: 8px;
    font-size: 14px;
    
    &:focus {
      outline: none;
      border-color: #67c23a;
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
  padding: 10px 32px 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  font-size: 14px;
  background: #fff url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23909399' d='M2 4l4 4 4-4z'/%3E%3C/svg%3E") no-repeat right 10px center;
  appearance: none;
  cursor: pointer;
  min-width: 110px;
  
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
  
  &:hover {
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
  
  &:hover {
    border-color: #67c23a;
    color: #67c23a;
  }
}

.talent-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.loading-state, .empty-state {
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
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.talent-card {
  display: flex;
  gap: 20px;
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: all 0.2s;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }
}

.card-left {
  .avatar {
    width: 72px;
    height: 72px;
    border-radius: 50%;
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
      font-size: 28px;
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
    
    .talent-name {
      margin: 0;
      font-size: 18px;
      font-weight: 600;
      color: #1a1a2e;
    }
    
    .job-status {
      padding: 4px 10px;
      border-radius: 12px;
      font-size: 12px;
      
      &.status-info { background: #ecf5ff; color: #409eff; }
      &.status-success { background: #f0f9eb; color: #67c23a; }
      &.status-warning { background: #fdf6ec; color: #e6a23c; }
    }
  }
  
  .talent-info {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    margin-bottom: 12px;
    font-size: 14px;
    color: #606266;
  }
  
  .talent-expect {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
    margin-bottom: 12px;
    
    .expect-item {
      font-size: 14px;
      color: #606266;
      
      .label {
        color: #909399;
      }
      
      &.salary {
        color: #f56c6c;
        font-weight: 500;
      }
    }
  }
  
  .talent-intro {
    margin: 0;
    font-size: 14px;
    color: #909399;
    line-height: 1.6;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}

.card-right {
  display: flex;
  flex-direction: column;
  gap: 12px;
  justify-content: center;
  
  .btn-view, .btn-chat {
    padding: 10px 20px;
    border-radius: 8px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;
    white-space: nowrap;
  }
  
  .btn-view {
    background: #fff;
    border: 1px solid #67c23a;
    color: #67c23a;
    
    &:hover {
      background: #f0f9eb;
    }
  }
  
  .btn-chat {
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    border: none;
    color: #fff;
    
    &:hover {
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
    
    &:hover:not(:disabled) { border-color: #67c23a; color: #67c23a; }
    &:disabled { opacity: 0.5; cursor: not-allowed; }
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
      
      &:hover { border-color: #67c23a; color: #67c23a; }
      &.active { background: #67c23a; border-color: #67c23a; color: #fff; }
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
  border-radius: 12px;
  width: 90%;
  max-width: 800px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  
  &.modal-large {
    max-width: 800px;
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
    
    &:hover { background: #e0e0e0; }
  }
}

.modal-body {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #f0f0f0;
}

.btn-primary {
  padding: 10px 24px;
  background: linear-gradient(135deg, #67c23a, #4a9c2d);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  
  &:hover {
    box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
  }
}

.btn-secondary {
  padding: 10px 24px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  color: #606266;
  font-size: 14px;
  cursor: pointer;
}

/* 简历详情样式 */
.resume-header {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  
  .resume-avatar {
    width: 80px;
    height: 80px;
    border-radius: 50%;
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
  
  .resume-basic {
    h3 {
      margin: 0 0 12px 0;
      font-size: 22px;
      color: #1a1a2e;
    }
    
    .basic-info {
      display: flex;
      gap: 20px;
      font-size: 14px;
      color: #606266;
    }
  }
}

.resume-section {
  margin-bottom: 24px;
  
  h4 {
    margin: 0 0 16px 0;
    font-size: 16px;
    color: #1a1a2e;
  }
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  
  .info-item {
    font-size: 14px;
    color: #606266;
    
    .label {
      color: #909399;
      margin-right: 8px;
    }
  }
}

.summary-text {
  margin: 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  background: #fafafa;
  padding: 16px;
  border-radius: 8px;
}

.exp-item {
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 12px;
  
  .exp-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
    
    .exp-title {
      font-weight: 500;
      color: #1a1a2e;
    }
    
    .exp-time {
      font-size: 13px;
      color: #909399;
    }
  }
  
  .exp-desc {
    margin: 0;
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
  }
}

.skills-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skill-item {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.skill-tag {
  padding: 6px 14px;
  background: #f0f9eb;
  color: #67c23a;
  border-radius: 16px;
  font-size: 13px;
}

.skill-level {
  padding: 4px 10px;
  background: #e6f7ff;
  color: #1890ff;
  border-radius: 12px;
  font-size: 12px;
}

.skill-desc {
  width: 100%;
  margin: 4px 0 0 0;
  padding-left: 14px;
  color: #666;
  font-size: 13px;
  line-height: 1.5;
}

@media (max-width: 768px) {
  .search-row {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-btns {
    margin-left: 0;
  }
  
  .talent-card {
    flex-direction: column;
  }
  
  .card-right {
    flex-direction: row;
    justify-content: flex-end;
  }
}
</style>
