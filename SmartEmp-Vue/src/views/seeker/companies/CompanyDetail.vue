<template>
  <div class="company-detail-page">
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>
    
    <template v-else-if="company">
      <!-- 公司头部 -->
      <div class="company-header-card">
        <div class="company-logo">
          <img v-if="company.companyLogo" :src="getLogoUrl(company.companyLogo)" alt="logo" @error="handleLogoError" />
          <div v-else class="logo-placeholder">{{ company.companyName?.charAt(0) }}</div>
        </div>
        <div class="company-info">
          <div class="name-row">
            <h1 class="company-name">{{ company.companyName }}</h1>
            <span class="verified-badge" v-if="company.verifyStatus === 2">✓ 已认证</span>
          </div>
          <div class="company-meta">
            <span class="meta-tag" v-if="company.industry">{{ company.industry }}</span>
            <span class="meta-tag" v-if="company.scale">{{ company.scale }}</span>
            <span class="meta-tag" v-if="company.city">{{ company.city }}</span>
          </div>
        </div>
        <button class="back-btn" @click="goBack">← 返回列表</button>
      </div>

      <!-- 主内容区：左右布局 -->
      <div class="main-content">
        <!-- 左侧：公司信息 -->
        <div class="left-panel">
          <!-- 公司简介 -->
          <div class="info-card">
            <h3>📝 公司简介</h3>
            <div class="content-text">{{ company.description || '暂无简介' }}</div>
          </div>

          <!-- 公司信息 -->
          <div class="info-card">
            <h3>🏢 公司信息</h3>
            <div class="info-list">
              <div class="info-row" v-if="company.address">
                <span class="info-label">公司地址</span>
                <span class="info-value">{{ company.city }} {{ company.address }}</span>
              </div>
              <div class="info-row" v-if="company.website">
                <span class="info-label">公司官网</span>
                <a class="info-link" :href="company.website" target="_blank">{{ company.website }}</a>
              </div>
              <div class="info-row" v-if="company.registeredCapital">
                <span class="info-label">注册资本</span>
                <span class="info-value">{{ company.registeredCapital }}</span>
              </div>
              <div class="info-row" v-if="company.establishDate">
                <span class="info-label">成立时间</span>
                <span class="info-value">{{ company.establishDate }}</span>
              </div>
            </div>
          </div>

          <!-- 福利待遇 -->
          <div class="info-card" v-if="company.welfare">
            <h3>🎁 福利待遇</h3>
            <div class="welfare-tags">
              <span class="welfare-tag" v-for="(w, i) in company.welfare.split(/[,，、]/).filter(Boolean)" :key="i">
                {{ w.trim() }}
              </span>
            </div>
          </div>
        </div>

        <!-- 右侧：在招职位 -->
        <div class="right-panel">
          <div class="jobs-card">
            <div class="jobs-header">
              <h3>💼 在招职位</h3>
              <span class="jobs-count">{{ jobs.length }} 个职位</span>
            </div>
            
            <div v-if="jobs.length === 0" class="empty-jobs">
              <div class="empty-icon">📭</div>
              <p>暂无在招职位</p>
            </div>
            
            <div v-else class="jobs-list">
              <div class="job-card" v-for="job in jobs" :key="job.id" @click="viewJob(job.id)">
                <div class="job-header">
                  <span class="job-title">{{ job.title || job.positionName }}</span>
                  <span class="job-salary">{{ job.salaryRange || '面议' }}</span>
                </div>
                <div class="job-tags">
                  <span class="job-tag" v-if="job.city">📍 {{ job.city }}</span>
                  <span class="job-tag" v-if="job.education">🎓 {{ job.education }}</span>
                  <span class="job-tag" v-if="job.workYears">⏰ {{ job.workYears }}</span>
                </div>
                <div class="job-desc" v-if="job.description">
                  {{ job.description.substring(0, 80) }}{{ job.description.length > 80 ? '...' : '' }}
                </div>
                <div class="job-footer">
                  <span class="view-detail">查看详情 →</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>

    <div v-else class="empty-state">
      <div class="empty-icon">🏢</div>
      <p>公司不存在</p>
      <button class="back-btn-large" @click="goBack">返回列表</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const company = ref<any>(null)
const jobs = ref<any[]>([])
const loading = ref(true)

const getLogoUrl = (logo: string) => {
  if (!logo) return ''
  if (logo.startsWith('http')) return logo
  return `http://localhost:8080${logo}`
}

const handleLogoError = (e: Event) => {
  const img = e.target as HTMLImageElement
  img.style.display = 'none'
}

const loadCompanyDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await request.get(`/seeker/companies/${id}`)
    if (res.code === 200) {
      company.value = res.data
    }
  } catch (error) {
    console.error('加载公司详情失败:', error)
  } finally {
    loading.value = false
  }
}

const loadCompanyJobs = async () => {
  try {
    const id = route.params.id
    const res = await request.get(`/seeker/companies/${id}/jobs`)
    if (res.code === 200) {
      jobs.value = res.data || []
    }
  } catch (error) {
    console.error('加载公司职位失败:', error)
    jobs.value = []
  }
}

const viewJob = (id: number) => {
  router.push(`/seeker/jobs/${id}`)
}

const goBack = () => {
  router.push('/seeker/companies')
}

onMounted(() => {
  loadCompanyDetail()
  loadCompanyJobs()
})
</script>

<style scoped lang="scss">
.company-detail-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  min-height: calc(100vh - 120px);
}

.loading-state, .empty-state {
  padding: 100px 20px;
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
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

// 公司头部
.company-header-card {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  border-radius: 16px;
  padding: 24px 32px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 20px;
  
  .company-logo {
    width: 80px;
    height: 80px;
    border-radius: 12px;
    overflow: hidden;
    background: rgba(255,255,255,0.1);
    flex-shrink: 0;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .logo-placeholder {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 36px;
      color: #67c23a;
      background: rgba(103, 194, 58, 0.2);
    }
  }
  
  .company-info {
    flex: 1;
    
    .name-row {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 10px;
    }
    
    .company-name {
      font-size: 26px;
      font-weight: 600;
      color: #fff;
      margin: 0;
    }
    
    .verified-badge {
      padding: 4px 10px;
      background: rgba(103, 194, 58, 0.2);
      border: 1px solid #67c23a;
      border-radius: 20px;
      font-size: 12px;
      color: #67c23a;
    }
    
    .company-meta {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
      
      .meta-tag {
        padding: 4px 12px;
        background: rgba(255,255,255,0.1);
        border-radius: 4px;
        font-size: 13px;
        color: rgba(255,255,255,0.85);
      }
    }
  }
  
  .back-btn {
    padding: 10px 20px;
    background: rgba(255,255,255,0.1);
    border: 1px solid rgba(255,255,255,0.2);
    border-radius: 8px;
    color: #fff;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      background: rgba(255,255,255,0.2);
    }
  }
}

// 主内容区
.main-content {
  display: flex;
  gap: 20px;
  
  @media (max-width: 900px) {
    flex-direction: column;
  }
}

// 左侧面板
.left-panel {
  flex: 1;
  min-width: 0;
}

// 右侧面板
.right-panel {
  width: 420px;
  flex-shrink: 0;
  
  @media (max-width: 900px) {
    width: 100%;
  }
}

// 信息卡片
.info-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  
  h3 {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid #f0f0f0;
  }
  
  .content-text {
    font-size: 14px;
    color: #606266;
    line-height: 1.8;
    white-space: pre-wrap;
  }
  
  .info-list {
    .info-row {
      display: flex;
      padding: 10px 0;
      border-bottom: 1px dashed #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .info-label {
        width: 80px;
        color: #909399;
        font-size: 14px;
        flex-shrink: 0;
      }
      
      .info-value {
        flex: 1;
        color: #303133;
        font-size: 14px;
      }
      
      .info-link {
        flex: 1;
        color: #67c23a;
        font-size: 14px;
        text-decoration: none;
        
        &:hover {
          text-decoration: underline;
        }
      }
    }
  }
  
  .welfare-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    
    .welfare-tag {
      padding: 6px 14px;
      background: linear-gradient(135deg, #f0f9eb 0%, #e8f5e1 100%);
      border-radius: 20px;
      font-size: 13px;
      color: #67c23a;
    }
  }
}

// 职位卡片区
.jobs-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 20px;
  
  .jobs-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid #f0f0f0;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin: 0;
    }
    
    .jobs-count {
      font-size: 13px;
      color: #67c23a;
      background: #f0f9eb;
      padding: 4px 10px;
      border-radius: 12px;
    }
  }
  
  .empty-jobs {
    text-align: center;
    padding: 40px 20px;
    color: #909399;
    
    .empty-icon {
      font-size: 48px;
      margin-bottom: 12px;
    }
  }
  
  .jobs-list {
    max-height: 600px;
    overflow-y: auto;
    
    &::-webkit-scrollbar {
      width: 4px;
    }
    
    &::-webkit-scrollbar-thumb {
      background: #ddd;
      border-radius: 2px;
    }
  }
  
  .job-card {
    padding: 16px;
    border: 1px solid #ebeef5;
    border-radius: 10px;
    margin-bottom: 12px;
    cursor: pointer;
    transition: all 0.25s;
    
    &:hover {
      border-color: #67c23a;
      box-shadow: 0 4px 12px rgba(103, 194, 58, 0.15);
      transform: translateY(-2px);
    }
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .job-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;
      
      .job-title {
        font-size: 15px;
        font-weight: 600;
        color: #303133;
      }
      
      .job-salary {
        font-size: 15px;
        color: #f56c6c;
        font-weight: bold;
      }
    }
    
    .job-tags {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-bottom: 10px;
      
      .job-tag {
        font-size: 12px;
        color: #909399;
        background: #f5f7fa;
        padding: 3px 8px;
        border-radius: 4px;
      }
    }
    
    .job-desc {
      font-size: 13px;
      color: #909399;
      line-height: 1.5;
      margin-bottom: 10px;
    }
    
    .job-footer {
      text-align: right;
      
      .view-detail {
        font-size: 13px;
        color: #67c23a;
      }
    }
  }
}

.back-btn-large {
  padding: 12px 32px;
  background: #67c23a;
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 15px;
  cursor: pointer;
  
  &:hover {
    background: #5daf34;
  }
}
</style>
