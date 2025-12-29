<template>
  <div class="job-detail-page">
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>
    
    <template v-else-if="job">
      <!-- 职位头部 -->
      <div class="job-header-card">
        <div class="job-main-info">
          <h1 class="job-title">{{ job.positionName }}</h1>
          <div class="job-salary">{{ job.salaryRange }}</div>
        </div>
        <div class="job-tags">
          <span class="tag" v-if="job.city">{{ job.city }}</span>
          <span class="tag" v-if="job.education">{{ job.education }}</span>
          <span class="tag" v-if="job.workYears">{{ job.workYears }}</span>
          <span class="tag" v-if="job.positionType">{{ getJobTypeName(job.positionType) }}</span>
        </div>
        <div class="job-actions">
          <button class="btn-primary" @click="applyJob">立即投递</button>
          <button class="btn-secondary" @click="startChat">在线沟通</button>
          <CollectButton 
            v-if="job.id" 
            :job-id="job.id" 
            :collected="isCollected"
            @change="onCollectChange"
          />
        </div>
      </div>

      <!-- 公司信息 -->
      <div class="company-card">
        <div class="company-header">
          <div class="company-logo">
            <img v-if="job.companyLogo" :src="getLogoUrl(job.companyLogo)" alt="logo" />
            <div v-else class="logo-placeholder">{{ job.companyName?.charAt(0) }}</div>
          </div>
          <div class="company-info">
            <div class="company-name">{{ job.companyName }}</div>
            <div class="company-meta">
              <span v-if="job.industry">{{ job.industry }}</span>
              <span v-if="job.companyScale">{{ job.companyScale }}</span>
            </div>
          </div>
        </div>
        <div class="company-address" v-if="job.workAddress">
          <span class="label">工作地址:</span> {{ job.city }} {{ job.workAddress }}
        </div>
      </div>

      <!-- 职位详情 -->
      <div class="detail-card">
        <h3>职位要求</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="label">学历要求:</span> {{ job.education || '不限' }}
          </div>
          <div class="info-item">
            <span class="label">经验要求:</span> {{ job.workYears || '不限' }}
          </div>
          <div class="info-item">
            <span class="label">招聘人数:</span> {{ job.recruiterCount || '若干' }}人
          </div>
        </div>
      </div>

      <div class="detail-card">
        <h3>职位描述</h3>
        <div class="content-text">{{ job.jobDescription || '暂无描述' }}</div>
      </div>

      <div class="detail-card" v-if="job.jobRequirements">
        <h3>任职要求</h3>
        <div class="content-text">{{ job.jobRequirements }}</div>
      </div>

      <div class="detail-card" v-if="job.welfare">
        <h3>福利待遇</h3>
        <div class="content-text">{{ job.welfare }}</div>
      </div>
    </template>

    <div v-else class="empty-state">
      <p>职位不存在或已下架</p>
      <button class="btn-secondary" @click="goBack">返回列表</button>
    </div>

    <!-- Toast -->
    <div v-if="toastVisible" class="toast" :class="'toast-' + toastType">
      <span>{{ toastMessage }}</span>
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
              <option :value="0">请选择简历</option>
              <option 
                v-for="resume in resumeList" 
                :key="resume.id" 
                :value="resume.id"
              >
                {{ resume.resumeName }}{{ resume.isDefault === 1 ? ' (默认)' : '' }}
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
import { ref, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'
import { seekerChatApi } from '@/api/chat'
import CollectButton from '@/components/business/CollectButton.vue'
import { checkCollected } from '@/api/seeker/collection'

const route = useRoute()
const router = useRouter()

const job = ref<any>(null)
const loading = ref(true)
const isCollected = ref(false)

const toastVisible = ref(false)
const toastMessage = ref('')
const toastType = ref<'success' | 'error' | 'warning'>('success')

// 投递相关
const applyVisible = ref(false)
const resumeList = ref<any[]>([])
const applyForm = reactive({
  jobId: 0,
  resumeId: 0
})

const showToast = (message: string, type: 'success' | 'error' | 'warning' = 'success') => {
  toastMessage.value = message
  toastType.value = type
  toastVisible.value = true
  setTimeout(() => { toastVisible.value = false }, 2500)
}

const getJobTypeName = (type: number) => {
  const types: Record<number, string> = { 1: '全职', 2: '兼职', 3: '实习' }
  return types[type] || ''
}

const getLogoUrl = (logo: string) => {
  if (!logo) return ''
  if (logo.startsWith('http')) return logo
  return `http://localhost:8080${logo}`
}

const loadJobDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await request.get(`/seeker/jobs/${id}`)
    if (res.code === 200) {
      job.value = res.data
      // 加载收藏状态
      loadCollectStatus(Number(id))
    }
  } catch (error) {
    console.error('加载职位详情失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载收藏状态
const loadCollectStatus = async (jobId: number) => {
  try {
    const res = await checkCollected(jobId)
    if (res.code === 200) {
      isCollected.value = res.data
    }
  } catch (error) {
    console.error('加载收藏状态失败:', error)
  }
}

// 收藏状态变化回调
const onCollectChange = (collected: boolean) => {
  isCollected.value = collected
  showToast(collected ? '收藏成功' : '已取消收藏', 'success')
}

const applyJob = async () => {
  if (!job.value) return
  
  applyForm.jobId = job.value.id
  
  try {
    const res = await request.get('/seeker/resumes', {
      params: { page: 1, size: 100 }
    })
    
    if (res.code === 200) {
      resumeList.value = res.data.records || []
      
      if (resumeList.value.length === 0) {
        if (confirm('您还没有简历，是否前往创建?')) {
          router.push('/seeker/resume')
        }
        return
      }
      
      const defaultResume = resumeList.value.find((r: any) => r.isDefault === 1)
      if (defaultResume) {
        applyForm.resumeId = defaultResume.id
      }
      
      applyVisible.value = true
    }
  } catch (error) {
    console.error('加载简历失败:', error)
    showToast('加载简历失败', 'error')
  }
}

// 提交投递
const submitApply = async () => {
  if (!applyForm.resumeId) {
    showToast('请选择简历', 'warning')
    return
  }
  
  try {
    const res = await request.post('/seeker/applications', applyForm)
    if (res.code === 200) {
      showToast('投递成功', 'success')
      applyVisible.value = false
    } else {
      showToast(res.message || '投递失败', 'error')
    }
  } catch (error) {
    console.error('投递失败:', error)
    showToast('投递失败', 'error')
  }
}

const startChat = async () => {
  if (!job.value || !job.value.publisherId) {
    showToast('无法获取企业信息', 'error')
    return
  }
  
  try {
    const res = await seekerChatApi.createOrGetSession(job.value.publisherId, job.value.id)
    if (res.code === 200) {
      // 跳转时带上职位信息
      router.push({
        path: `/seeker/chat/${res.data.id}`,
        query: {
          jobId: job.value.id,
          jobName: job.value.positionName,
          salary: job.value.salaryRange
        }
      })
    } else {
      showToast(res.message || '创建会话失败', 'error')
    }
  } catch (error) {
    console.error('创建会话失败:', error)
    showToast('创建会话失败', 'error')
  }
}

const goBack = () => {
  router.push('/seeker/jobs')
}

onMounted(() => {
  loadJobDetail()
})
</script>


<style scoped lang="scss">
.job-detail-page {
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

.job-header-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  .job-main-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    .job-title {
      font-size: 24px;
      font-weight: 600;
      color: #1a1a2e;
      margin: 0;
    }
    
    .job-salary {
      font-size: 24px;
      color: #f56c6c;
      font-weight: bold;
    }
  }
  
  .job-tags {
    display: flex;
    gap: 8px;
    margin-bottom: 20px;
    
    .tag {
      padding: 4px 12px;
      background: #f5f7fa;
      border-radius: 4px;
      font-size: 13px;
      color: #606266;
    }
  }
  
  .job-actions {
    display: flex;
    gap: 12px;
  }
}

.company-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  .company-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 12px;
    
    .company-logo {
      width: 60px;
      height: 60px;
      border-radius: 8px;
      overflow: hidden;
      background: #f5f7fa;
      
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
        font-size: 24px;
        color: #67c23a;
        background: #f0f9eb;
      }
    }
    
    .company-info {
      .company-name {
        font-size: 18px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 4px;
      }
      
      .company-meta {
        font-size: 14px;
        color: #909399;
        
        span + span::before {
          content: ' · ';
        }
      }
    }
  }
  
  .company-address {
    font-size: 14px;
    color: #606266;
    padding-top: 12px;
    border-top: 1px solid #f0f0f0;
    
    .label {
      color: #909399;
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
  
  .info-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    
    .info-item {
      font-size: 14px;
      color: #606266;
      
      .label {
        color: #909399;
      }
    }
  }
  
  .content-text {
    font-size: 14px;
    color: #606266;
    line-height: 1.8;
    white-space: pre-wrap;
  }
}

.btn-primary {
  padding: 12px 32px;
  background: linear-gradient(135deg, #67c23a, #4a9c2d);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s;
  
  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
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
  z-index: 9998;
}

.modal-content {
  background: #fff;
  border-radius: 12px;
  width: 90%;
  max-width: 400px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  
  .modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    border-bottom: 1px solid #f0f0f0;
    
    h2 {
      margin: 0;
      font-size: 18px;
      color: #303133;
    }
    
    .close-btn {
      background: none;
      border: none;
      font-size: 18px;
      color: #909399;
      cursor: pointer;
      
      &:hover {
        color: #303133;
      }
    }
  }
  
  .modal-body {
    padding: 20px;
    
    .form-group {
      margin-bottom: 16px;
      
      label {
        display: block;
        margin-bottom: 8px;
        font-size: 14px;
        color: #606266;
      }
      
      .form-select {
        width: 100%;
        padding: 10px 12px;
        border: 1px solid #dcdfe6;
        border-radius: 6px;
        font-size: 14px;
        color: #303133;
        background: #fff;
        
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
    padding: 16px 20px;
    border-top: 1px solid #f0f0f0;
  }
}
</style>
