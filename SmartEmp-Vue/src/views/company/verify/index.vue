<template>
  <div class="verify-container">
    <!-- 搜索栏 -->
    <el-card class="toolbar-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="企业名称">
          <el-input v-model="searchForm.companyName" placeholder="请输入企业名称" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="认证状态">
          <el-select v-model="searchForm.verifyStatus" placeholder="全部" clearable style="width: 120px">
            <el-option label="待审核" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
            <el-option label="未提交" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="companyName" label="企业名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="companyType" label="企业类型" width="100" />
        <el-table-column prop="industry" label="所属行业" width="120" />
        <el-table-column prop="scale" label="企业规模" width="110" />
        <el-table-column prop="city" label="所在城市" width="100" />
        <el-table-column prop="legalPerson" label="法人代表" width="100" />
        <el-table-column label="认证状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.verifyStatus)">{{ getStatusText(row.verifyStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="170" />
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleView(row)">查看详情</el-button>
            <el-button v-if="row.verifyStatus === 1" type="success" size="small" link @click="handleAudit(row)">审核</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <span class="pagination-info">共 {{ total }} 条</span>
        <el-pagination
          v-model:current-page="searchForm.page"
          v-model:page-size="searchForm.size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="企业详情" width="800px">
      <div class="detail-content" v-if="currentCompany">
        <div class="detail-section">
          <h4>基本信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">企业名称：</span>
              <span class="value">{{ currentCompany.companyName || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">企业类型：</span>
              <span class="value">{{ currentCompany.companyType || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">所属行业：</span>
              <span class="value">{{ currentCompany.industry || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">企业规模：</span>
              <span class="value">{{ currentCompany.scale || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">法人代表：</span>
              <span class="value">{{ currentCompany.legalPerson || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">注册资本：</span>
              <span class="value">{{ currentCompany.registeredCapital || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">成立日期：</span>
              <span class="value">{{ currentCompany.establishDate || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">企业官网：</span>
              <span class="value">{{ currentCompany.website || '-' }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>联系信息</h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">所在城市：</span>
              <span class="value">{{ currentCompany.city || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">联系人：</span>
              <span class="value">{{ currentCompany.contactPerson || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">联系电话：</span>
              <span class="value">{{ currentCompany.contactPhone || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">联系邮箱：</span>
              <span class="value">{{ currentCompany.contactEmail || '-' }}</span>
            </div>
            <div class="detail-item full">
              <span class="label">详细地址：</span>
              <span class="value">{{ currentCompany.address || '-' }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>企业介绍</h4>
          <div class="detail-text">{{ currentCompany.description || '暂无介绍' }}</div>
        </div>

        <div class="detail-section">
          <h4>企业福利</h4>
          <div class="detail-text">{{ currentCompany.welfare || '暂无福利信息' }}</div>
        </div>

        <div class="detail-section">
          <h4>认证材料</h4>
          <div class="cert-materials">
            <div class="material-item">
              <span class="material-label">企业Logo：</span>
              <div v-if="currentCompany.companyLogo" class="material-preview">
                <el-image :src="getFileUrl(currentCompany.companyLogo)" :preview-src-list="[getFileUrl(currentCompany.companyLogo)]" fit="contain" />
              </div>
              <span v-else class="no-material">未上传</span>
            </div>
            <div class="material-item">
              <span class="material-label">营业执照：</span>
              <div v-if="currentCompany.businessLicense" class="material-preview">
                <el-image :src="getFileUrl(currentCompany.businessLicense)" :preview-src-list="[getFileUrl(currentCompany.businessLicense)]" fit="contain" />
              </div>
              <span v-else class="no-material">未上传</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" title="认证审核" width="500px">
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="企业名称">
          <span>{{ currentCompany?.companyName }}</span>
        </el-form-item>
        <el-form-item label="审核结果" required>
          <el-radio-group v-model="auditForm.result">
            <el-radio :label="2">通过</el-radio>
            <el-radio :label="3">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="auditForm.remark" type="textarea" :rows="3" placeholder="请输入审核意见（拒绝时必填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit" :loading="auditLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'

const searchForm = reactive({
  page: 1,
  size: 10,
  companyName: '',
  verifyStatus: undefined as number | undefined
})

const tableData = ref<any[]>([])
const total = ref(0)
const loading = ref(false)
const detailVisible = ref(false)
const auditVisible = ref(false)
const auditLoading = ref(false)
const currentCompany = ref<any>(null)

const auditForm = reactive({
  result: 2,
  remark: ''
})

const getStatusText = (status: number) => {
  const texts: Record<number, string> = { 0: '未提交', 1: '待审核', 2: '已通过', 3: '已拒绝' }
  return texts[status] || '未知'
}

const getStatusType = (status: number) => {
  const types: Record<number, string> = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || 'info'
}

const getFileUrl = (url: string) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/company/verify/list', { params: searchForm })
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载数据失败', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchForm.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.page = 1
  searchForm.companyName = ''
  searchForm.verifyStatus = undefined
  loadData()
}

const handleView = (row: any) => {
  currentCompany.value = row
  detailVisible.value = true
}

const handleAudit = (row: any) => {
  currentCompany.value = row
  auditForm.result = 2
  auditForm.remark = ''
  auditVisible.value = true
}

const submitAudit = async () => {
  if (auditForm.result === 3 && !auditForm.remark) {
    ElMessage.warning('拒绝时请填写审核意见')
    return
  }
  auditLoading.value = true
  try {
    const res = await request.post('/admin/company/verify/audit', {
      companyId: currentCompany.value.id,
      verifyStatus: auditForm.result,
      remark: auditForm.remark
    })
    if (res.code === 200) {
      ElMessage.success('审核成功')
      auditVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.message || '审核失败')
    }
  } catch (e) {
    ElMessage.error('审核失败')
  } finally {
    auditLoading.value = false
  }
}

onMounted(() => loadData())
</script>


<style scoped>
.verify-container {
  padding: 0;
}

.toolbar-card {
  margin-bottom: 16px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}

.search-form .el-form-item {
  margin-bottom: 0;
  margin-right: 12px;
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.pagination-info {
  color: #606266;
  font-size: 14px;
}

.detail-content {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.detail-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.detail-section h4 {
  margin: 0 0 16px 0;
  font-size: 15px;
  color: #303133;
  font-weight: 600;
  padding-left: 10px;
  border-left: 3px solid #67c23a;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 24px;
}

.detail-item {
  display: flex;
  align-items: flex-start;
}

.detail-item.full {
  grid-column: span 2;
}

.detail-item .label {
  color: #909399;
  font-size: 14px;
  min-width: 80px;
  flex-shrink: 0;
}

.detail-item .value {
  color: #303133;
  font-size: 14px;
  word-break: break-all;
}

.detail-text {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
  background: #f9f9f9;
  padding: 12px 16px;
  border-radius: 6px;
  white-space: pre-wrap;
}

.cert-materials {
  display: flex;
  gap: 40px;
}

.material-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.material-label {
  color: #909399;
  font-size: 14px;
}

.material-preview {
  width: 150px;
  height: 150px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  overflow: hidden;
}

.material-preview :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.no-material {
  color: #c0c4cc;
  font-size: 13px;
}
</style>
