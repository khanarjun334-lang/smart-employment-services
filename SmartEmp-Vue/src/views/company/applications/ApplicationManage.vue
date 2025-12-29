<template>
  <div class="application-page">
    <!-- 企业未认证提示 -->
    <div v-if="!isVerified" class="unverified-notice">
      <div class="notice-icon">🏢</div>
      <div class="notice-content">
        <h3>企业未认证</h3>
        <p>您的企业信息尚未完成认证，请先完成企业认证后再查看收到的简历。</p>
        <button class="verify-btn" @click="goToVerify">去认证</button>
      </div>
    </div>

    <div v-else class="page-card">
      <div class="card-header">
        <h3>收到的简历</h3>
        <div class="status-tabs">
          <button 
            v-for="tab in statusTabs" 
            :key="tab.value"
            class="tab-btn"
            :class="{ active: statusFilter === tab.value }"
            @click="changeStatus(tab.value)"
          >
            {{ tab.label }}
          </button>
        </div>
      </div>

      <!-- 简历列表 -->
      <div class="table-container">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="applicationList.length === 0" class="empty-state">
          <div class="empty-icon">📄</div>
          <p>暂无简历</p>
        </div>

        <table v-else class="data-table">
          <thead>
            <tr>
              <th>应聘职位</th>
              <th>求职者</th>
              <th>简历</th>
              <th>状态</th>
              <th>投递时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in applicationList" :key="row.id">
              <td class="job-title">{{ row.jobTitle }}</td>
              <td>{{ row.seekerName }}</td>
              <td>{{ row.resumeName }}</td>
              <td>
                <span class="status-tag" :class="getStatusClass(row.status, row.interviewStatus)">
                  {{ getStatusName(row.status, row.interviewStatus) }}
                </span>
              </td>
              <td>{{ formatTime(row.applyTime) }}</td>
              <td class="actions">
                <button class="action-btn primary" @click="viewResume(row)">查看简历</button>
                <button class="action-btn success" @click="handleChat(row)">沟通</button>
                <button 
                  v-if="row.status < 3"
                  class="action-btn warning" 
                  @click="inviteInterview(row)"
                >邀请面试</button>
                <!-- 面试状态为已接受时，显示完成面试按钮 -->
                <button 
                  v-if="row.status === 3 && row.interviewStatus === 2"
                  class="action-btn info" 
                  @click="handleCompleteInterview(row)"
                >✓ 完成面试</button>
                <div class="dropdown">
                  <button class="action-btn more">更多 ▾</button>
                  <div class="dropdown-menu">
                    <button @click="handleStatusChange(row, 'suitable')">标记为合适</button>
                    <button @click="handleStatusChange(row, 'unsuitable')">不合适</button>
                    <button @click="handleStatusChange(row, 'hired')">标记为已录用</button>
                    <!-- 面试状态为待确认或已接受时，可以取消面试 -->
                    <button 
                      v-if="row.status === 3 && (row.interviewStatus === 1 || row.interviewStatus === 2)"
                      @click="handleCancelInterview(row)"
                    >取消面试</button>
                  </div>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div v-if="total > size" class="pagination">
        <button class="page-btn" :disabled="page === 1" @click="changePage(page - 1)">上一页</button>
        <div class="page-numbers">
          <button 
            v-for="p in displayPages" 
            :key="p"
            class="page-num"
            :class="{ active: p === page }"
            @click="changePage(p)"
          >{{ p }}</button>
        </div>
        <button class="page-btn" :disabled="page >= totalPages" @click="changePage(page + 1)">下一页</button>
        <span class="page-info">共 {{ total }} 条</span>
      </div>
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
            <h3>{{ currentResume.resumeName }}</h3>
            <span class="completeness">完整度: {{ currentResume.completeness }}%</span>
          </div>
          
          <div class="resume-section">
            <h4>📋 基本信息</h4>
            <div class="info-grid">
              <div class="info-item"><span class="label">姓名:</span> {{ currentResume.seekerName || currentResume.realName }}</div>
              <div class="info-item"><span class="label">期望职位:</span> {{ currentResume.expectedPosition || '-' }}</div>
              <div class="info-item"><span class="label">期望薪资:</span> {{ currentResume.expectedSalary || '-' }}</div>
              <div class="info-item"><span class="label">期望城市:</span> {{ currentResume.expectedCity || '-' }}</div>
            </div>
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
                <span class="skill-tag" :class="getSkillClass(skill.proficiency)">{{ skill.skillName }}</span>
                <span v-if="skill.level" class="skill-level">{{ skill.level }}</span>
                <p v-if="skill.description" class="skill-desc">{{ skill.description }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 面试邀请弹窗 -->
    <div v-if="interviewVisible" class="modal-overlay" @click.self="interviewVisible = false">
      <div class="modal-content interview-modal">
        <div class="modal-header">
          <h2>📅 邀请面试</h2>
          <button class="close-btn" @click="interviewVisible = false">✕</button>
        </div>
        
        <div class="modal-body">
          <div class="interview-info-banner">
            <span class="job-name">{{ currentApplication?.jobTitle }}</span>
            <span class="seeker-name">求职者：{{ currentApplication?.seekerName }}</span>
          </div>
          
          <div class="form-group">
            <label><span class="required">*</span> 面试时间</label>
            <input v-model="interviewForm.interviewTime" type="datetime-local" class="form-input" />
          </div>
          <div class="form-group">
            <label><span class="required">*</span> 面试地点</label>
            <input v-model="interviewForm.interviewAddress" type="text" class="form-input" placeholder="请输入面试地点，如：公司会议室/线上面试" />
          </div>
          <div class="form-group">
            <label>备注说明</label>
            <textarea v-model="interviewForm.interviewRemark" class="form-textarea" rows="4" placeholder="请填写面试相关要求或提示，如：需携带材料、着装要求等"></textarea>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn-secondary" @click="interviewVisible = false">取消</button>
          <button class="btn-primary" @click="submitInterview">
            <span>📨</span> 发送邀请
          </button>
        </div>
      </div>
    </div>

    <!-- 取消面试弹窗 -->
    <div v-if="cancelVisible" class="modal-overlay" @click.self="cancelVisible = false">
      <div class="modal-content cancel-modal">
        <div class="modal-header">
          <h2>❌ 取消面试</h2>
          <button class="close-btn" @click="cancelVisible = false">✕</button>
        </div>
        
        <div class="modal-body">
          <div class="interview-info-banner warning">
            <span class="job-name">{{ currentApplication?.jobTitle }}</span>
            <span class="seeker-name">求职者：{{ currentApplication?.seekerName }}</span>
          </div>
          
          <div class="form-group">
            <label><span class="required">*</span> 取消原因</label>
            <textarea v-model="cancelReason" class="form-textarea" rows="4" placeholder="请填写取消面试的原因，将通知求职者"></textarea>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn-secondary" @click="cancelVisible = false">返回</button>
          <button class="btn-danger" @click="submitCancelInterview">确认取消</button>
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

// 企业认证状态
const isVerified = ref(true)

// 跳转到企业信息页面进行认证
const goToVerify = () => {
  router.push('/company/profile')
}

const statusTabs = [
  { label: '全部', value: undefined },
  { label: '待处理', value: 1 },
  { label: '已查看', value: 2 },
  { label: '已邀请', value: 3 },
  { label: '不合适', value: 4 },
  { label: '已录用', value: 5 }
]

const applicationList = ref<any[]>([])
const statusFilter = ref<number | undefined>(undefined)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)

const resumeVisible = ref(false)
const currentResume = ref<any>(null)

const interviewVisible = ref(false)
const currentApplication = ref<any>(null)
const interviewForm = reactive({
  interviewTime: '',
  interviewAddress: '',
  interviewRemark: ''
})

// 取消面试弹窗
const cancelVisible = ref(false)
const cancelReason = ref('')

const totalPages = computed(() => Math.ceil(total.value / size.value))
const displayPages = computed(() => {
  const pages: number[] = []
  const start = Math.max(1, page.value - 2)
  const end = Math.min(totalPages.value, page.value + 2)
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

const getStatusName = (status: number, interviewStatus?: number) => {
  // 如果是已邀请状态，显示面试状态详情
  if (status === 3 && interviewStatus !== undefined && interviewStatus !== null) {
    const interviewNames: Record<number, string> = { 
      1: '待确认', 
      2: '已接受', 
      3: '已拒绝', 
      4: '已完成', 
      5: '已取消' 
    }
    return interviewNames[interviewStatus] || '已邀请'
  }
  const names: Record<number, string> = { 1: '待处理', 2: '已查看', 3: '已邀请', 4: '不合适', 5: '已录用' }
  return names[status] || '-'
}

const getStatusClass = (status: number, interviewStatus?: number) => {
  // 如果是已邀请状态，根据面试状态显示不同颜色
  if (status === 3 && interviewStatus !== undefined && interviewStatus !== null) {
    const interviewClasses: Record<number, string> = { 
      1: 'status-warning',   // 待确认 - 黄色
      2: 'status-success',   // 已接受 - 绿色
      3: 'status-danger',    // 已拒绝 - 红色
      4: 'status-info',      // 已完成 - 蓝色
      5: 'status-default'    // 已取消 - 灰色
    }
    return interviewClasses[interviewStatus] || 'status-success'
  }
  const classes: Record<number, string> = { 1: 'status-warning', 2: 'status-primary', 3: 'status-success', 4: 'status-info', 5: 'status-success' }
  return classes[status] || ''
}

const getSkillClass = (proficiency: number) => {
  const classes: Record<number, string> = { 1: 'skill-basic', 2: 'skill-medium', 3: 'skill-expert' }
  return classes[proficiency] || ''
}

const formatTime = (time: string) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

const handleSearch = async () => {
  loading.value = true
  try {
    const res = await request.get('/company/applications', {
      params: { page: page.value, size: size.value, status: statusFilter.value }
    })
    if (res.code === 200) {
      applicationList.value = res.data.records || []
      total.value = res.data.total || 0
      isVerified.value = true
    } else if (res.message && res.message.includes('企业信息不存在')) {
      isVerified.value = false
    }
  } catch (error: any) {
    const errorMsg = error?.response?.data?.message || error?.message || ''
    if (errorMsg.includes('企业信息不存在') || errorMsg.includes('未认证')) {
      isVerified.value = false
    } else {
      console.error('加载失败', error)
    }
  } finally {
    loading.value = false
  }
}

const changeStatus = (status: number | undefined) => {
  statusFilter.value = status
  page.value = 1
  handleSearch()
}

const changePage = (newPage: number) => {
  page.value = newPage
  handleSearch()
}

const viewResume = async (application: any) => {
  try {
    // 使用企业端专用的API查看简历
    const res = await request.get(`/company/applications/${application.id}/resume`)
    if (res.code === 200) {
      currentResume.value = res.data
      currentResume.value.seekerName = application.seekerName
      resumeVisible.value = true
      if (application.status === 1) {
        await handleStatusChange(application, 'viewed')
      }
    } else {
      alert(res.message || '加载失败')
    }
  } catch (error) {
    alert('加载失败')
  }
}

const inviteInterview = (application: any) => {
  currentApplication.value = application
  interviewForm.interviewTime = ''
  interviewForm.interviewAddress = ''
  interviewForm.interviewRemark = ''
  interviewVisible.value = true
}

const submitInterview = async () => {
  if (!interviewForm.interviewTime || !interviewForm.interviewAddress) {
    alert('请填写面试时间和地点')
    return
  }
  try {
    const res = await request.post(`/company/applications/${currentApplication.value.id}/interview`, interviewForm)
    if (res.code === 200) {
      alert('面试邀请已发送')
      interviewVisible.value = false
      handleSearch()
    }
  } catch (error) {
    alert('发送失败')
  }
}

const handleStatusChange = async (application: any, command: string) => {
  let status = application.status
  let feedback = ''
  
  switch (command) {
    case 'viewed': status = 2; break
    case 'suitable': status = 2; feedback = '您的简历很符合我们的要求'; break
    case 'unsuitable': status = 4; feedback = '感谢您的投递,但暂时不太符合我们的要求'; break
    case 'hired': status = 5; feedback = '恭喜您,我们决定录用您!'; break
  }
  
  try {
    const res = await request.put(`/company/applications/${application.id}/status`, null, {
      params: { status, feedback }
    })
    if (res.code === 200) {
      if (command !== 'viewed') alert('操作成功')
      handleSearch()
    }
  } catch (error) {
    alert('操作失败')
  }
}

const handleChat = async (application: any) => {
  if (!application.userId) {
    alert('无法获取求职者信息')
    return
  }
  try {
    const res = await companyChatApi.createOrGetSession(application.userId, application.jobId)
    if (res.code === 200) {
      router.push(`/company/chat/${res.data.id}`)
    } else {
      alert(res.msg || '创建会话失败')
    }
  } catch (error) {
    alert('创建会话失败')
  }
}

// 完成面试
const handleCompleteInterview = async (application: any) => {
  if (!confirm('确定要将此面试标记为已完成吗？')) return
  
  try {
    const res = await request.put(`/company/applications/${application.id}/interview/complete`)
    if (res.code === 200) {
      alert('面试已标记为完成')
      handleSearch()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('操作失败')
  }
}

// 取消面试
const handleCancelInterview = async (application: any) => {
  currentApplication.value = application
  cancelReason.value = ''
  cancelVisible.value = true
}

// 提交取消面试
const submitCancelInterview = async () => {
  if (!cancelReason.value.trim()) {
    alert('请填写取消原因')
    return
  }
  
  try {
    const res = await request.put(`/company/applications/${currentApplication.value.id}/interview/cancel`, null, {
      params: { reason: cancelReason.value }
    })
    if (res.code === 200) {
      alert('面试已取消，已通知求职者')
      cancelVisible.value = false
      handleSearch()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('操作失败')
  }
}

onMounted(() => handleSearch())
</script>


<style scoped lang="scss">
.application-page {
  padding: 20px;
}

// 企业未认证提示样式
.unverified-notice {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  background: #fff;
  border-radius: 16px;
  padding: 60px 40px;
  text-align: center;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  
  .notice-icon {
    font-size: 80px;
    margin-bottom: 24px;
    opacity: 0.8;
  }
  
  .notice-content {
    h3 {
      margin: 0 0 12px 0;
      font-size: 24px;
      font-weight: 600;
      color: #1a1a2e;
    }
    
    p {
      margin: 0 0 24px 0;
      font-size: 15px;
      color: #909399;
      line-height: 1.6;
      max-width: 400px;
    }
    
    .verify-btn {
      padding: 12px 40px;
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
      color: #fff;
      border: none;
      border-radius: 8px;
      font-size: 15px;
      font-weight: 500;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 6px 20px rgba(103, 194, 58, 0.4);
      }
    }
  }
}

.page-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
  
  h3 {
    margin: 0;
    font-size: 18px;
    color: #1a1a2e;
  }
}

.status-tabs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tab-btn {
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

.table-container {
  min-height: 300px;
}

.loading-state, .empty-state {
  padding: 60px 20px;
  text-align: center;
  color: #909399;
  
  .spinner {
    width: 36px;
    height: 36px;
    border: 3px solid #f0f0f0;
    border-top-color: #67c23a;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
    margin: 0 auto 12px;
  }
  
  .empty-icon {
    font-size: 48px;
    margin-bottom: 12px;
    opacity: 0.5;
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  
  th, td {
    padding: 14px 12px;
    text-align: left;
    border-bottom: 1px solid #f0f0f0;
    font-size: 14px;
  }
  
  th {
    background: #fafafa;
    color: #606266;
    font-weight: 500;
  }
  
  td {
    color: #303133;
  }
  
  .job-title {
    font-weight: 500;
    color: #1a1a2e;
  }
}

.status-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  
  &.status-warning { background: #fdf6ec; color: #e6a23c; }
  &.status-primary { background: #ecf5ff; color: #409eff; }
  &.status-success { background: #f0f9eb; color: #67c23a; }
  &.status-info { background: #f4f4f5; color: #909399; }
  &.status-danger { background: #fef0f0; color: #f56c6c; }
  &.status-default { background: #f4f4f5; color: #909399; }
}

.actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.action-btn {
  padding: 4px 10px;
  border: none;
  background: transparent;
  font-size: 13px;
  cursor: pointer;
  border-radius: 4px;
  
  &.primary { color: #409eff; &:hover { background: #ecf5ff; } }
  &.success { color: #67c23a; &:hover { background: #f0f9eb; } }
  &.warning { color: #e6a23c; &:hover { background: #fdf6ec; } }
  &.info { color: #409eff; &:hover { background: #ecf5ff; } }
  &.more { color: #909399; &:hover { background: #f5f5f5; } }
}

.dropdown {
  position: relative;
  
  .dropdown-menu {
    display: none;
    position: absolute;
    top: 100%;
    right: 0;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
    padding: 8px 0;
    min-width: 120px;
    z-index: 100;
    
    button {
      display: block;
      width: 100%;
      padding: 8px 16px;
      border: none;
      background: transparent;
      text-align: left;
      font-size: 13px;
      color: #606266;
      cursor: pointer;
      
      &:hover {
        background: #f5f7fa;
        color: #67c23a;
      }
    }
  }
  
  &:hover .dropdown-menu {
    display: block;
  }
}

.pagination {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
  
  .page-btn {
    padding: 6px 14px;
    border: 1px solid #dcdfe6;
    background: #fff;
    color: #606266;
    font-size: 13px;
    border-radius: 4px;
    cursor: pointer;
    
    &:hover:not(:disabled) { border-color: #67c23a; color: #67c23a; }
    &:disabled { opacity: 0.5; cursor: not-allowed; }
  }
  
  .page-numbers {
    display: flex;
    gap: 6px;
    
    .page-num {
      width: 32px;
      height: 32px;
      border: 1px solid #dcdfe6;
      background: #fff;
      color: #606266;
      font-size: 13px;
      border-radius: 4px;
      cursor: pointer;
      
      &:hover { border-color: #67c23a; color: #67c23a; }
      &.active { background: #67c23a; border-color: #67c23a; color: #fff; }
    }
  }
  
  .page-info {
    font-size: 13px;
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
  z-index: 1000;
}

.modal-content {
  background: #fff;
  border-radius: 12px;
  width: 90%;
  max-width: 600px;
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
    transform: translateY(-1px);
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
  
  &:hover { border-color: #c0c4cc; }
}

/* 简历详情样式 */
.resume-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
  
  h3 {
    margin: 0;
    font-size: 20px;
    color: #1a1a2e;
  }
  
  .completeness {
    padding: 4px 12px;
    background: #f0f9eb;
    color: #67c23a;
    border-radius: 12px;
    font-size: 13px;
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
  border-radius: 16px;
  font-size: 13px;
  
  &.skill-basic { background: #f4f4f5; color: #909399; }
  &.skill-medium { background: #ecf5ff; color: #409eff; }
  &.skill-expert { background: #f0f9eb; color: #67c23a; }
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

/* 表单样式 */
.form-group {
  margin-bottom: 20px;
  
  label {
    display: block;
    margin-bottom: 8px;
    font-size: 14px;
    color: #606266;
  }
}

.form-input, .form-textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  color: #303133;
  box-sizing: border-box;
  
  &:focus {
    outline: none;
    border-color: #67c23a;
  }
  
  &::placeholder {
    color: #c0c4cc;
  }
}

.form-textarea {
  resize: vertical;
  min-height: 80px;
}

/* 面试邀请弹窗样式 */
.interview-modal {
  max-width: 520px;
  
  .modal-header {
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    border-radius: 12px 12px 0 0;
    
    h2 {
      color: #fff;
    }
    
    .close-btn {
      background: rgba(255, 255, 255, 0.2);
      color: #fff;
      
      &:hover {
        background: rgba(255, 255, 255, 0.3);
      }
    }
  }
}

/* 取消面试弹窗样式 */
.cancel-modal {
  max-width: 480px;
  
  .modal-header {
    background: linear-gradient(135deg, #f56c6c, #c45656);
    border-radius: 12px 12px 0 0;
    
    h2 {
      color: #fff;
    }
    
    .close-btn {
      background: rgba(255, 255, 255, 0.2);
      color: #fff;
      
      &:hover {
        background: rgba(255, 255, 255, 0.3);
      }
    }
  }
}

.btn-danger {
  padding: 10px 24px;
  background: linear-gradient(135deg, #f56c6c, #c45656);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  
  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(245, 108, 108, 0.4);
  }
}

.interview-info-banner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  background: linear-gradient(135deg, #f0f9eb, #e8f5e0);
  border-radius: 8px;
  margin-bottom: 24px;
  border: 1px solid #e1f3d8;
  
  &.warning {
    background: linear-gradient(135deg, #fef0f0, #fde2e2);
    border: 1px solid #fbc4c4;
  }
  
  .job-name {
    font-size: 15px;
    font-weight: 600;
    color: #1a1a2e;
  }
  
  .seeker-name {
    font-size: 14px;
    color: #67c23a;
    font-weight: 500;
  }
}

.form-group {
  label {
    .required {
      color: #f56c6c;
      margin-right: 4px;
    }
  }
}

.form-input, .form-textarea {
  transition: all 0.2s;
  
  &:hover {
    border-color: #c0c4cc;
  }
  
  &:focus {
    border-color: #67c23a;
    box-shadow: 0 0 0 3px rgba(103, 194, 58, 0.1);
  }
}

.btn-primary {
  display: flex;
  align-items: center;
  gap: 6px;
  
  span {
    font-size: 16px;
  }
}
</style>
