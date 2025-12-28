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
          <img v-if="company.companyLogo" :src="getLogoUrl(company.companyLogo)" alt="logo" />
          <div v-else class="logo-placeholder">{{ company.companyName?.charAt(0) }}</div>
        </div>
        <div class="company-info">
          <h1 class="company-name">{{ company.companyName }}</h1>
          <div class="company-meta">
            <span v-if="company.industry">{{ company.industry }}</span>
            <span v-if="company.scale">{{ company.scale }}</span>
            <span v-if="company.city">{{ company.city }}</span>
          </div>
          <div class="company-tags">
            <span class="tag" v-if="company.companyType">{{ company.companyType }}</span>
            <span class="tag verified" v-if="company.verifyStatus === 2">已认证</span>
          </div>
        </div>
      </div>

      <!-- 公司简介 -->
      <div class="detail-card">
        <h3>公司简介</h3>
        <div class="content-text">{{ company.description || '暂无简介' }}</div>
      </div>

      <!-- 公司信息 -->
      <div class="detail-card">
        <h3>公司信息</h3>
        <div class="info-grid">
          <div class="info-item" v-if="company.address">
            <span class="label">公司地址:</span> {{ company.city }} {{ company.address }}
          </div>
          <div class="info-item" v-if="company.website">
            <span class="label">公司官网:</span> 
            <a :href="company.website" target="_blank">{{ company.website }}</a>
          </div>
          <div class="info-item" v-if="company.registeredCapital">
            <span class="label">注册资本:</span> {{ company.registeredCapital }}
          </div>
          <div class="info-item" v-if="company.establishDate">
            <span class="label">成立时间:</span> {{ company.establishDate }}
          </div>
        </div>
      </div>

      <!-- 福利待遇 -->
      <div class="detail-card" v-if="company.welfare">
        <h3>福利待遇</h3>
        <div class="welfare-tags">
          <span class="welfare-tag" v-for="(w, i) in company.welfare.split(/[,，、]/).filter(Boolean)" :key="i">
            {{ w.trim() }}
          </span>
        </div>
      </div>

      <!-- 在招职位 -->
      <div class="detail-card">
        <h3>在招职位 ({{ jobs.length }})</h3>
        <div v-if="jobs.length === 0" class="empty-jobs">暂无在招职位</div>
        <div v-else class="job-list">
          <div class="job-item" v-for="job in jobs" :key="job.id" @click="viewJob(job.id)">
            <div class="job-main">
              <div class="job-title">{{ job.positionName }}</div>
              <div class="job-salary">{{ job.salaryRange }}</div>
            </div>
            <div class="job-tags">
              <span v-if="job.city">{{ job.city }}</span>
              <span v-if="job.education">{{ job.education }}</span>
              <span v-if="job.workYears">{{ job.workYears }}</span>
            </div>
          </div>
        </div>
      </div>
    </template>

    <div v-else class="empty-state">
      <p>公司不存在</p>
      <button class="btn-secondary" @click="goBack">返回列表</button>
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
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.loading-state, .empty-state {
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

.company-header-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  display: flex;
  gap: 20px;
  
  .company-logo {
    width: 80px;
    height: 80px;
    border-radius: 12px;
    overflow: hidden;
    background: #f5f7fa;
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
      font-size: 32px;
      color: #67c23a;
      background: #f0f9eb;
    }
  }
  
  .company-info {
    flex: 1;
    
    .company-name {
      font-size: 24px;
      font-weight: 600;
      color: #1a1a2e;
      margin: 0 0 8px;
    }
    
    .company-meta {
      font-size: 14px;
      color: #909399;
      margin-bottom: 12px;
      
      span + span::before {
        content: ' · ';
      }
    }
    
    .company-tags {
      display: flex;
      gap: 8px;
      
      .tag {
        padding: 4px 12px;
        background: #f5f7fa;
        border-radius: 4px;
        font-size: 13px;
        color: #606266;
        
        &.verified {
          background: #f0f9eb;
          color: #67c23a;
        }
      }
    }
  }
}

.detail-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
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
  
  .info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    
    .info-item {
      font-size: 14px;
      color: #606266;
      
      .label {
        color: #909399;
      }
      
      a {
        color: #67c23a;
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
    gap: 8px;
    
    .welfare-tag {
      padding: 6px 14px;
      background: #f0f9eb;
      border-radius: 16px;
      font-size: 13px;
      color: #67c23a;
    }
  }
  
  .empty-jobs {
    text-align: center;
    color: #909399;
    padding: 20px;
  }
  
  .job-list {
    .job-item {
      padding: 16px;
      border: 1px solid #f0f0f0;
      border-radius: 8px;
      margin-bottom: 12px;
      cursor: pointer;
      transition: all 0.2s;
      
      &:hover {
        border-color: #67c23a;
        box-shadow: 0 2px 8px rgba(103, 194, 58, 0.15);
      }
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .job-main {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;
        
        .job-title {
          font-size: 16px;
          font-weight: 500;
          color: #303133;
        }
        
        .job-salary {
          font-size: 16px;
          color: #f56c6c;
          font-weight: bold;
        }
      }
      
      .job-tags {
        display: flex;
        gap: 8px;
        font-size: 13px;
        color: #909399;
        
        span + span::before {
          content: ' · ';
        }
      }
    }
  }
}

.btn-secondary {
  padding: 12px 32px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  color: #606266;
  font-size: 15px;
  cursor: pointer;
  
  &:hover {
    border-color: #67c23a;
    color: #67c23a;
  }
}
</style>
