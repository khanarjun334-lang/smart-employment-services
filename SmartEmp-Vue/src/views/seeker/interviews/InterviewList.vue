<template>
  <div class="interview-page">
    <div class="page-card">
      <div class="card-header">
        <h3>面试邀约</h3>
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

      <!-- 面试列表 -->
      <div class="interview-list">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="interviewList.length === 0" class="empty-state">
          <div class="empty-icon">📅</div>
          <p>暂无面试邀约</p>
        </div>

        <div v-else class="interview-cards">
          <div 
            v-for="item in interviewList" 
            :key="item.id" 
            class="interview-card"
            :class="getCardClass(item.interviewStatus)"
          >
            <div class="card-left">
              <div class="company-logo">
                <img v-if="item.companyLogo" :src="getLogoUrl(item.companyLogo)" alt="logo" />
                <span v-else>{{ item.companyName?.charAt(0) }}</span>
              </div>
            </div>
            
            <div class="card-main">
              <div class="card-top">
                <h4 class="job-title">{{ item.jobTitle }}</h4>
                <span class="status-tag" :class="getStatusClass(item.interviewStatus)">
                  {{ getStatusName(item.interviewStatus) }}
                </span>
              </div>
              
              <div class="company-name">{{ item.companyName }}</div>
              
              <div class="interview-info">
                <div class="info-item">
                  <span class="icon">📅</span>
                  <span>{{ formatDateTime(item.interviewTime) }}</span>
                </div>
                <div class="info-item">
                  <span class="icon">📍</span>
                  <span>{{ item.interviewAddress || '待定' }}</span>
                </div>
              </div>
              
              <div v-if="item.interviewRemark" class="remark">
                <span class="label">备注：</span>{{ item.interviewRemark }}
              </div>
            </div>
            
            <div class="card-actions">
              <!-- 待确认状态显示接受/拒绝按钮 -->
              <template v-if="item.interviewStatus === 1">
                <button class="btn-accept" @click="handleAccept(item)">接受邀请</button>
                <button class="btn-reject" @click="handleReject(item)">婉拒</button>
              </template>
              
              <!-- 已接受状态显示沟通和取消按钮 -->
              <template v-else-if="item.interviewStatus === 2">
                <button class="btn-chat" @click="handleChat(item)">💬 联系HR</button>
                <button class="btn-cancel" @click="openCancelModal(item)">取消面试</button>
              </template>
              
              <!-- 其他状态显示查看详情 -->
              <template v-else>
                <button class="btn-detail" @click="viewDetail(item)">查看详情</button>
              </template>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div v-if="total > size" class="pagination">
        <button class="page-btn" :disabled="page === 1" @click="changePage(page - 1)">上一页</button>
        <span class="page-info">{{ page }} / {{ totalPages }}</span>
        <button class="page-btn" :disabled="page >= totalPages" @click="changePage(page + 1)">下一页</button>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <div v-if="detailVisible" class="modal-overlay" @click.self="detailVisible = false">
      <div class="modal-content">
        <div class="modal-header">
          <h2>面试详情</h2>
          <button class="close-btn" @click="detailVisible = false">✕</button>
        </div>
        
        <div v-if="currentInterview" class="modal-body">
          <div class="detail-section">
            <h4>职位信息</h4>
            <div class="detail-row">
              <span class="label">应聘职位：</span>
              <span class="value">{{ currentInterview.jobTitle }}</span>
            </div>
            <div class="detail-row">
              <span class="label">公司名称：</span>
              <span class="value">{{ currentInterview.companyName }}</span>
            </div>
          </div>
          
          <div class="detail-section">
            <h4>面试安排</h4>
            <div class="detail-row">
              <span class="label">面试时间：</span>
              <span class="value">{{ formatDateTime(currentInterview.interviewTime) }}</span>
            </div>
            <div class="detail-row">
              <span class="label">面试地点：</span>
              <span class="value">{{ currentInterview.interviewAddress || '待定' }}</span>
            </div>
            <div v-if="currentInterview.interviewRemark" class="detail-row">
              <span class="label">备注说明：</span>
              <span class="value">{{ currentInterview.interviewRemark }}</span>
            </div>
          </div>
          
          <div class="detail-section">
            <h4>状态信息</h4>
            <div class="detail-row">
              <span class="label">当前状态：</span>
              <span class="status-tag" :class="getStatusClass(currentInterview.interviewStatus)">
                {{ getStatusName(currentInterview.interviewStatus) }}
              </span>
            </div>
            <div class="detail-row">
              <span class="label">投递时间：</span>
              <span class="value">{{ formatDateTime(currentInterview.applyTime) }}</span>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn-secondary" @click="detailVisible = false">关闭</button>
          <button class="btn-primary" @click="handleChatFromDetail">💬 联系HR</button>
        </div>
      </div>
    </div>

    <!-- Toast -->
    <div v-if="toastVisible" class="toast" :class="'toast-' + toastType">
      {{ toastMessage }}
    </div>

    <!-- 取消面试弹窗 -->
    <div v-if="cancelVisible" class="modal-overlay" @click.self="cancelVisible = false">
      <div class="modal-content cancel-modal">
        <div class="modal-header cancel-header">
          <h2>❌ 取消面试</h2>
          <button class="close-btn" @click="cancelVisible = false">✕</button>
        </div>
        
        <div v-if="currentInterview" class="modal-body">
          <div class="interview-info-banner warning">
            <span class="job-name">{{ currentInterview.jobTitle }}</span>
            <span class="company-name-tag">{{ currentInterview.companyName }}</span>
          </div>
          
          <div class="form-group">
            <label><span class="required">*</span> 取消原因</label>
            <textarea v-model="cancelReason" class="form-textarea" rows="4" placeholder="请填写取消面试的原因，将通知企业HR"></textarea>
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { seekerChatApi } from '@/api/chat'

const router = useRouter()

const statusTabs = [
  { label: '全部', value: undefined },
  { label: '待确认', value: 1 },
  { label: '已接受', value: 2 },
  { label: '已拒绝', value: 3 },
  { label: '已完成', value: 4 },
  { label: '已取消', value: 5 }
]

const interviewList = ref<any[]>([])
const statusFilter = ref<number | undefined>(undefined)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)

const detailVisible = ref(false)
const currentInterview = ref<any>(null)

// 取消面试弹窗
const cancelVisible = ref(false)
const cancelReason = ref('')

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

const getStatusName = (status: number) => {
  const names: Record<number, string> = {
    1: '待确认',
    2: '已接受',
    3: '已拒绝',
    4: '已完成',
    5: '已取消'
  }
  return names[status] || '未知'
}

const getStatusClass = (status: number) => {
  const classes: Record<number, string> = {
    1: 'status-warning',
    2: 'status-success',
    3: 'status-danger',
    4: 'status-info',
    5: 'status-default'
  }
  return classes[status] || ''
}

const getCardClass = (status: number) => {
  if (status === 1) return 'card-pending'
  if (status === 2) return 'card-accepted'
  return ''
}

const getLogoUrl = (logo: string) => {
  if (!logo) return ''
  if (logo.startsWith('http')) return logo
  return `http://localhost:8080${logo}`
}

const formatDateTime = (time: string) => {
  if (!time) return '-'
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const handleSearch = async () => {
  loading.value = true
  try {
    const res = await request.get('/seeker/applications/interviews', {
      params: { page: page.value, size: size.value, status: statusFilter.value }
    })
    if (res.code === 200) {
      interviewList.value = res.data.records || []
      total.value = res.data.total || 0
      // 调试：打印数据检查companyUserId
      console.log('面试邀约数据:', interviewList.value)
    }
  } catch (error) {
    console.error('加载失败', error)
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

const handleAccept = async (item: any) => {
  try {
    const res = await request.put(`/seeker/applications/interviews/${item.id}/accept`)
    if (res.code === 200) {
      showToast('已接受面试邀请', 'success')
      handleSearch()
    } else {
      showToast(res.message || '操作失败', 'error')
    }
  } catch (error) {
    showToast('操作失败', 'error')
  }
}

const handleReject = async (item: any) => {
  if (!confirm('确定要婉拒这个面试邀请吗？')) return
  
  try {
    const res = await request.put(`/seeker/applications/interviews/${item.id}/reject`)
    if (res.code === 200) {
      showToast('已婉拒面试邀请', 'success')
      handleSearch()
    } else {
      showToast(res.message || '操作失败', 'error')
    }
  } catch (error) {
    showToast('操作失败', 'error')
  }
}

const handleChat = async (item: any) => {
  console.log('handleChat item:', item)
  
  // 检查是否有企业用户ID
  if (!item.companyUserId) {
    // 尝试通过companyId获取企业用户ID（使用正确的API路径）
    if (item.companyId) {
      try {
        const companyRes = await request.get(`/seeker/companies/${item.companyId}`)
        if (companyRes.code === 200 && companyRes.data?.userId) {
          item.companyUserId = companyRes.data.userId
        }
      } catch (e) {
        console.error('获取企业信息失败:', e)
      }
    }
    
    if (!item.companyUserId) {
      showToast('无法获取企业联系方式，请稍后重试', 'error')
      console.error('缺少companyUserId:', item)
      return
    }
  }
  
  try {
    // 获取企业的userId来创建会话
    const res = await seekerChatApi.createOrGetSession(item.companyUserId, item.jobId)
    if (res.code === 200) {
      router.push(`/seeker/chat/${res.data.id}`)
    } else {
      showToast(res.message || '创建会话失败', 'error')
    }
  } catch (error) {
    console.error('创建会话失败:', error)
    showToast('创建会话失败', 'error')
  }
}

const viewDetail = (item: any) => {
  currentInterview.value = item
  detailVisible.value = true
}

const handleChatFromDetail = () => {
  if (currentInterview.value) {
    detailVisible.value = false
    handleChat(currentInterview.value)
  }
}

// 打开取消面试弹窗
const openCancelModal = (item: any) => {
  currentInterview.value = item
  cancelReason.value = ''
  cancelVisible.value = true
}

// 提交取消面试
const submitCancelInterview = async () => {
  if (!cancelReason.value.trim()) {
    showToast('请填写取消原因', 'warning')
    return
  }
  
  try {
    const res = await request.put(`/seeker/applications/interviews/${currentInterview.value.id}/cancel`, null, {
      params: { reason: cancelReason.value }
    })
    if (res.code === 200) {
      showToast('面试已取消，已通知企业', 'success')
      cancelVisible.value = false
      handleSearch()
    } else {
      showToast(res.message || '操作失败', 'error')
    }
  } catch (error) {
    showToast('操作失败', 'error')
  }
}

onMounted(() => handleSearch())
</script>


<style scoped lang="scss">
.interview-page {
  max-width: 900px;
  margin: 0 auto;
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
  padding: 6px 14px;
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
  font-size: 13px;
  border-radius: 16px;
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

.interview-cards {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.interview-card {
  display: flex;
  gap: 16px;
  padding: 20px;
  background: #fafafa;
  border-radius: 12px;
  border: 1px solid #f0f0f0;
  transition: all 0.2s;
  
  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }
  
  &.card-pending {
    border-color: #e6a23c;
    background: #fffbf0;
  }
  
  &.card-accepted {
    border-color: #67c23a;
    background: #f0f9eb;
  }
}

.card-left {
  .company-logo {
    width: 56px;
    height: 56px;
    border-radius: 8px;
    background: #f0f9eb;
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
      font-size: 24px;
      color: #67c23a;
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
    margin-bottom: 6px;
    
    .job-title {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      color: #1a1a2e;
    }
  }
  
  .company-name {
    font-size: 14px;
    color: #606266;
    margin-bottom: 12px;
  }
  
  .interview-info {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    margin-bottom: 8px;
    
    .info-item {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 14px;
      color: #606266;
      
      .icon {
        font-size: 16px;
      }
    }
  }
  
  .remark {
    font-size: 13px;
    color: #909399;
    
    .label {
      color: #606266;
    }
  }
}

.card-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  justify-content: center;
}

.btn-accept {
  padding: 8px 20px;
  background: linear-gradient(135deg, #67c23a, #4a9c2d);
  border: none;
  border-radius: 6px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  
  &:hover {
    box-shadow: 0 2px 8px rgba(103, 194, 58, 0.4);
  }
}

.btn-reject {
  padding: 8px 20px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  color: #606266;
  font-size: 14px;
  cursor: pointer;
  
  &:hover {
    border-color: #f56c6c;
    color: #f56c6c;
  }
}

.btn-chat, .btn-detail {
  padding: 8px 20px;
  background: #fff;
  border: 1px solid #67c23a;
  border-radius: 6px;
  color: #67c23a;
  font-size: 14px;
  cursor: pointer;
  
  &:hover {
    background: #f0f9eb;
  }
}

.btn-cancel {
  padding: 8px 20px;
  background: #fff;
  border: 1px solid #f56c6c;
  border-radius: 6px;
  color: #f56c6c;
  font-size: 14px;
  cursor: pointer;
  
  &:hover {
    background: #fef0f0;
  }
}

.status-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  
  &.status-warning { background: #fdf6ec; color: #e6a23c; }
  &.status-success { background: #f0f9eb; color: #67c23a; }
  &.status-danger { background: #fef0f0; color: #f56c6c; }
  &.status-info { background: #ecf5ff; color: #409eff; }
  &.status-default { background: #f4f4f5; color: #909399; }
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 24px;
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
  
  .page-info {
    font-size: 14px;
    color: #606266;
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
  max-width: 500px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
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

.detail-section {
  margin-bottom: 24px;
  
  h4 {
    margin: 0 0 12px 0;
    font-size: 15px;
    color: #1a1a2e;
    padding-bottom: 8px;
    border-bottom: 1px solid #f0f0f0;
  }
}

.detail-row {
  display: flex;
  margin-bottom: 10px;
  font-size: 14px;
  
  .label {
    color: #909399;
    width: 80px;
    flex-shrink: 0;
  }
  
  .value {
    color: #303133;
  }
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

/* 取消面试弹窗样式 */
.cancel-modal {
  max-width: 480px;
}

.cancel-header {
  background: #f56c6c !important;
  border-radius: 12px 12px 0 0;
  
  h2 {
    color: #fff !important;
  }
  
  .close-btn {
    background: rgba(255, 255, 255, 0.2) !important;
    color: #fff !important;
    
    &:hover {
      background: rgba(255, 255, 255, 0.3) !important;
    }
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
  
  .company-name-tag {
    font-size: 14px;
    color: #f56c6c;
    font-weight: 500;
  }
}

.form-group {
  margin-bottom: 20px;
  
  label {
    display: block;
    margin-bottom: 8px;
    font-size: 14px;
    color: #606266;
    
    .required {
      color: #f56c6c;
      margin-right: 4px;
    }
  }
}

.form-textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  color: #303133;
  box-sizing: border-box;
  resize: vertical;
  min-height: 80px;
  transition: all 0.2s;
  
  &:hover {
    border-color: #c0c4cc;
  }
  
  &:focus {
    outline: none;
    border-color: #67c23a;
    box-shadow: 0 0 0 3px rgba(103, 194, 58, 0.1);
  }
  
  &::placeholder {
    color: #c0c4cc;
  }
}

.btn-danger {
  padding: 10px 24px;
  background: #f56c6c;
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  
  &:hover {
    background: #f78989;
  }
}
</style>
