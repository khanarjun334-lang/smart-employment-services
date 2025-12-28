<template>
  <div class="position-page">
    <!-- Toast 提示 -->
    <div v-if="toastVisible" class="toast" :class="'toast-' + toastType">
      <span class="toast-icon">{{ toastType === 'success' ? '✓' : toastType === 'error' ? '✕' : '!' }}</span>
      <span>{{ toastMessage }}</span>
    </div>

    <div class="page-card">
      <div class="card-header">
        <h3>职位管理</h3>
        <button class="btn-primary" @click="handleCreate">发布职位</button>
      </div>

      <!-- 筛选栏 -->
      <div class="filter-bar">
        <div class="filter-item">
          <span class="filter-label">状态</span>
          <select v-model="statusFilter" class="filter-select" @change="handleSearch">
            <option :value="undefined">全部</option>
            <option :value="0">待审核</option>
            <option :value="1">已发布</option>
            <option :value="2">已下架</option>
          </select>
        </div>
        <div class="filter-item">
          <span class="filter-label">分类</span>
          <select v-model="categoryFilter" class="filter-select" @change="handleSearch">
            <option :value="undefined">全部</option>
            <option v-for="cat in categoryList" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
          </select>
        </div>
        <button class="btn-search" @click="handleSearch">查询</button>
      </div>

      <!-- 职位列表 -->
      <div class="table-container">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="positionList.length === 0" class="empty-state">
          <div class="empty-icon">📋</div>
          <p>暂无职位</p>
        </div>

        <table v-else class="data-table">
          <thead>
            <tr>
              <th>职位名称</th>
              <th>职位分类</th>
              <th>职位类型</th>
              <th>薪资</th>
              <th>城市</th>
              <th>状态</th>
              <th>浏览</th>
              <th>投递</th>
              <th>发布时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in positionList" :key="row.id">
              <td class="job-name">{{ row.positionName || row.title }}</td>
              <td>{{ getCategoryName(row.categoryId) }}</td>
              <td>
                <span class="tag" :class="getJobTypeClass(row.positionType || row.jobType)">
                  {{ getJobTypeName(row.positionType || row.jobType) }}
                </span>
              </td>
              <td class="salary">{{ formatSalary(row) }}</td>
              <td>{{ row.city || '-' }}</td>
              <td>
                <span class="status-tag" :class="getStatusClass(row.status)">
                  {{ getStatusName(row.status) }}
                </span>
              </td>
              <td>{{ row.viewCount || 0 }}</td>
              <td>{{ row.applyCount || row.applicationCount || 0 }}</td>
              <td>{{ formatTime(row.publishTime) }}</td>
              <td class="actions">
                <button class="action-btn edit" @click="handleEdit(row)">编辑</button>
                <button 
                  v-if="row.status === 1" 
                  class="action-btn warning"
                  @click="handleChangeStatus(row.id, 2)"
                >下架</button>
                <button 
                  v-if="row.status === 2" 
                  class="action-btn success"
                  @click="handleChangeStatus(row.id, 1)"
                >上架</button>
                <button class="action-btn danger" @click="handleDelete(row.id)">删除</button>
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

    <!-- 发布/编辑职位弹窗 -->
    <div v-if="dialogVisible" class="modal-overlay" @click.self="dialogVisible = false">
      <div class="modal-content modal-large">
        <div class="modal-header">
          <h2>{{ isEdit ? '编辑职位' : '发布职位' }}</h2>
          <button class="close-btn" @click="dialogVisible = false">✕</button>
        </div>
        
        <div class="modal-body">
          <div class="form-group">
            <label class="required">职位名称</label>
            <input v-model="form.positionName" type="text" class="form-input" placeholder="请输入职位名称" />
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label class="required">职位分类</label>
              <select v-model="form.categoryId" class="form-select">
                <option :value="undefined">请选择分类</option>
                <template v-for="cat in categoryTree" :key="cat.id">
                  <option :value="cat.id" class="category-parent">{{ cat.name }}</option>
                  <option v-for="child in cat.children" :key="child.id" :value="child.id">
                    &nbsp;&nbsp;└ {{ child.name }}
                  </option>
                </template>
              </select>
            </div>
            <div class="form-group">
              <label class="required">职位类型</label>
              <select v-model="form.positionType" class="form-select">
                <option :value="1">全职</option>
                <option :value="2">兼职</option>
                <option :value="3">实习</option>
              </select>
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label>招聘人数</label>
              <input v-model.number="form.recruiterCount" type="number" min="1" class="form-input" />
            </div>
            <div class="form-group">
              <label>学历要求</label>
              <select v-model="form.education" class="form-select">
                <option value="">不限</option>
                <option value="大专">大专</option>
                <option value="本科">本科</option>
                <option value="硕士">硕士</option>
                <option value="博士">博士</option>
              </select>
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label>经验要求</label>
              <select v-model="form.workYears" class="form-select">
                <option value="">不限</option>
                <option value="应届生">应届生</option>
                <option value="1年以下">1年以下</option>
                <option value="1-3年">1-3年</option>
                <option value="3-5年">3-5年</option>
                <option value="5年以上">5年以上</option>
              </select>
            </div>
            <div class="form-group">
              <label>薪资范围</label>
              <input v-model="form.salaryRange" type="text" class="form-input" placeholder="例如: 8k-12k" />
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label>工作城市</label>
              <select v-model="form.city" class="form-select">
                <option value="">请选择</option>
                <option v-for="city in cityOptions" :key="city" :value="city">{{ city }}</option>
              </select>
            </div>
            <div class="form-group">
              <label>工作地址</label>
              <input v-model="form.workAddress" type="text" class="form-input" placeholder="详细地址" />
            </div>
          </div>
          
          <div class="form-group">
            <label class="required">职位描述</label>
            <textarea v-model="form.jobDescription" class="form-textarea" rows="5" placeholder="请描述职位的工作内容和职责"></textarea>
          </div>
          
          <div class="form-group">
            <label>任职要求</label>
            <textarea v-model="form.jobRequirements" class="form-textarea" rows="4" placeholder="请描述任职要求"></textarea>
          </div>
          
          <div class="form-group">
            <label>福利待遇</label>
            <textarea v-model="form.welfare" class="form-textarea" rows="3" placeholder="例如: 五险一金、带薪年假、节日福利等"></textarea>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn-secondary" @click="dialogVisible = false">取消</button>
          <button class="btn-primary" @click="handleSubmit">{{ isEdit ? '保存' : '发布' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import request from '@/utils/request'
import { cityOptions } from '@/utils/dict'

const positionList = ref<any[]>([])
const statusFilter = ref<number | undefined>(undefined)
const categoryFilter = ref<number | undefined>(undefined)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)

// 职位分类
const categoryList = ref<any[]>([])
const categoryTree = ref<any[]>([])
const categoryMap = ref<Record<number, string>>({})

// 企业信息（用于预填充）
const companyInfo = ref<any>(null)

// Toast 提示
const toastVisible = ref(false)
const toastMessage = ref('')
const toastType = ref<'success' | 'error' | 'warning'>('success')

const showToast = (message: string, type: 'success' | 'error' | 'warning' = 'success') => {
  toastMessage.value = message
  toastType.value = type
  toastVisible.value = true
  setTimeout(() => {
    toastVisible.value = false
  }, 2500)
}

const dialogVisible = ref(false)
const isEdit = ref(false)

const form = reactive({
  id: 0,
  positionName: '',
  categoryId: undefined as number | undefined,
  positionType: 1,
  education: '',
  workYears: '',
  salaryRange: '',
  city: '',
  workAddress: '',
  recruiterCount: 1,
  jobDescription: '',
  jobRequirements: '',
  welfare: ''
})

const totalPages = computed(() => Math.ceil(total.value / size.value))
const displayPages = computed(() => {
  const pages: number[] = []
  const start = Math.max(1, page.value - 2)
  const end = Math.min(totalPages.value, page.value + 2)
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

const getJobTypeName = (type: number) => {
  const types: Record<number, string> = { 1: '全职', 2: '兼职', 3: '实习' }
  return types[type] || '-'
}

const getJobTypeClass = (type: number) => {
  const classes: Record<number, string> = { 1: 'tag-primary', 2: 'tag-success', 3: 'tag-warning' }
  return classes[type] || ''
}

const getStatusName = (status: number) => {
  const names: Record<number, string> = { 0: '待审核', 1: '已发布', 2: '已下架', 3: '审核未通过' }
  return names[status] || '-'
}

const getStatusClass = (status: number) => {
  const classes: Record<number, string> = { 0: 'status-warning', 1: 'status-success', 2: 'status-info', 3: 'status-danger' }
  return classes[status] || ''
}

const getCategoryName = (categoryId: number) => {
  return categoryMap.value[categoryId] || '-'
}

const formatSalary = (row: any) => {
  // 优先使用 salaryMin/salaryMax 格式化为 k 格式
  if (row.salaryMin && row.salaryMax) {
    const min = row.salaryMin >= 1000 ? `${Math.round(row.salaryMin / 1000)}k` : row.salaryMin
    const max = row.salaryMax >= 1000 ? `${Math.round(row.salaryMax / 1000)}k` : row.salaryMax
    return `${min}-${max}`
  }
  if (row.salaryRange && row.salaryRange !== '面议') return row.salaryRange
  return '面议'
}

const formatTime = (time: string) => {
  if (!time) return '-'
  return new Date(time).toLocaleDateString()
}

// 加载职位分类
const loadCategories = async () => {
  try {
    // 获取树形结构
    const treeRes = await request.get('/public/job-categories/tree')
    if (treeRes.code === 200) {
      categoryTree.value = treeRes.data || []
    }
    
    // 获取平铺列表用于筛选和映射
    const listRes = await request.get('/public/job-categories/list')
    if (listRes.code === 200) {
      categoryList.value = listRes.data || []
      // 构建ID到名称的映射
      const map: Record<number, string> = {}
      categoryList.value.forEach((cat: any) => {
        map[cat.id] = cat.name
      })
      categoryMap.value = map
    }
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

const handleSearch = async () => {
  loading.value = true
  try {
    const res = await request.get('/company/positions', {
      params: { 
        page: page.value, 
        size: size.value, 
        status: statusFilter.value,
        categoryId: categoryFilter.value
      }
    })
    if (res.code === 200) {
      positionList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载失败', error)
  } finally {
    loading.value = false
  }
}

const changePage = (newPage: number) => {
  page.value = newPage
  handleSearch()
}

const handleCreate = () => {
  isEdit.value = false
  resetForm()
  // 预填充企业的城市和地址
  if (companyInfo.value) {
    form.city = companyInfo.value.city || ''
    form.workAddress = companyInfo.value.address || ''
  }
  dialogVisible.value = true
}

const handleEdit = async (position: any) => {
  isEdit.value = true
  try {
    const res = await request.get(`/company/positions/${position.id}`)
    if (res.code === 200) {
      Object.assign(form, res.data)
      dialogVisible.value = true
    }
  } catch (error) {
    showToast('加载失败', 'error')
  }
}

const handleSubmit = async () => {
  if (!form.positionName) {
    showToast('请输入职位名称', 'warning')
    return
  }
  if (!form.categoryId) {
    showToast('请选择职位分类', 'warning')
    return
  }
  if (!form.jobDescription) {
    showToast('请输入职位描述', 'warning')
    return
  }
  
  try {
    let res
    if (isEdit.value) {
      res = await request.put(`/company/positions/${form.id}`, form)
    } else {
      res = await request.post('/company/positions', form)
    }
    if (res.code === 200) {
      showToast(isEdit.value ? '更新成功' : '发布成功', 'success')
      dialogVisible.value = false
      handleSearch()
    } else {
      showToast(res.message || '操作失败', 'error')
    }
  } catch (error) {
    showToast('操作失败', 'error')
  }
}

const handleChangeStatus = async (id: number, status: number) => {
  try {
    const res = await request.put(`/company/positions/${id}/status`, null, { params: { status } })
    if (res.code === 200) {
      showToast('操作成功', 'success')
      handleSearch()
    }
  } catch (error) {
    showToast('操作失败', 'error')
  }
}

const handleDelete = async (id: number) => {
  if (!confirm('确定要删除这个职位吗?')) return
  try {
    const res = await request.delete(`/company/positions/${id}`)
    if (res.code === 200) {
      showToast('删除成功', 'success')
      handleSearch()
    }
  } catch (error) {
    showToast('删除失败', 'error')
  }
}

const resetForm = () => {
  Object.assign(form, {
    id: 0, positionName: '', categoryId: undefined, positionType: 1, education: '', workYears: '',
    salaryRange: '', city: '', workAddress: '', recruiterCount: 1,
    jobDescription: '', jobRequirements: '', welfare: ''
  })
}

// 获取企业信息
const loadCompanyInfo = async () => {
  try {
    const res = await request.get('/company/profile')
    if (res.code === 200) {
      companyInfo.value = res.data
    }
  } catch (error) {
    console.error('获取企业信息失败', error)
  }
}

onMounted(() => {
  loadCategories()
  handleSearch()
  loadCompanyInfo()
})
</script>


<style scoped lang="scss">
.position-page {
  padding: 20px;
}

/* Toast 提示样式 */
.toast {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  z-index: 9999;
  animation: toastIn 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  
  .toast-icon {
    width: 20px;
    height: 20px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    font-weight: bold;
  }
  
  &.toast-success {
    background: #f0f9eb;
    color: #67c23a;
    border: 1px solid #e1f3d8;
    .toast-icon { background: #67c23a; color: #fff; }
  }
  
  &.toast-error {
    background: #fef0f0;
    color: #f56c6c;
    border: 1px solid #fde2e2;
    .toast-icon { background: #f56c6c; color: #fff; }
  }
  
  &.toast-warning {
    background: #fdf6ec;
    color: #e6a23c;
    border: 1px solid #faecd8;
    .toast-icon { background: #e6a23c; color: #fff; }
  }
}

@keyframes toastIn {
  from { opacity: 0; transform: translateX(-50%) translateY(-20px); }
  to { opacity: 1; transform: translateX(-50%) translateY(0); }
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
  
  h3 {
    margin: 0;
    font-size: 18px;
    color: #1a1a2e;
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

.filter-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .filter-label {
    font-size: 14px;
    color: #606266;
  }
}

.filter-select {
  padding: 8px 32px 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  background: #fff url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23909399' d='M2 4l4 4 4-4z'/%3E%3C/svg%3E") no-repeat right 10px center;
  appearance: none;
  cursor: pointer;
  min-width: 120px;
  
  &:focus {
    outline: none;
    border-color: #67c23a;
  }
}

.btn-search {
  padding: 8px 20px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  color: #606266;
  font-size: 14px;
  cursor: pointer;
  
  &:hover {
    border-color: #67c23a;
    color: #67c23a;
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
  
  .job-name {
    font-weight: 500;
    color: #1a1a2e;
  }
  
  .salary {
    color: #f56c6c;
    font-weight: 600;
  }
}

.tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  
  &.tag-primary { background: #ecf5ff; color: #409eff; }
  &.tag-success { background: #f0f9eb; color: #67c23a; }
  &.tag-warning { background: #fdf6ec; color: #e6a23c; }
}

.status-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  
  &.status-warning { background: #fdf6ec; color: #e6a23c; }
  &.status-success { background: #f0f9eb; color: #67c23a; }
  &.status-info { background: #f4f4f5; color: #909399; }
  &.status-danger { background: #fef0f0; color: #f56c6c; }
}

.actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 4px 10px;
  border: none;
  background: transparent;
  font-size: 13px;
  cursor: pointer;
  border-radius: 4px;
  
  &.edit { color: #409eff; &:hover { background: #ecf5ff; } }
  &.success { color: #67c23a; &:hover { background: #f0f9eb; } }
  &.warning { color: #e6a23c; &:hover { background: #fdf6ec; } }
  &.danger { color: #f56c6c; &:hover { background: #fef0f0; } }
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
  max-width: 700px;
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

.form-group {
  margin-bottom: 20px;
  
  label {
    display: block;
    margin-bottom: 8px;
    font-size: 14px;
    color: #606266;
    
    &.required::before {
      content: '*';
      color: #f56c6c;
      margin-right: 4px;
    }
  }
}

.form-row {
  display: flex;
  gap: 20px;
  
  .form-group {
    flex: 1;
  }
}

.form-input, .form-select, .form-textarea {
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

.form-select {
  background: #fff url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23909399' d='M2 4l4 4 4-4z'/%3E%3C/svg%3E") no-repeat right 12px center;
  appearance: none;
  cursor: pointer;
}

.form-textarea {
  resize: vertical;
  min-height: 80px;
}
</style>
