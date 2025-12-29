<template>
  <div class="cooperation-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="企业名称">
          <el-input v-model="searchForm.companyName" placeholder="请输入企业名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable>
            <el-option label="洽谈中" :value="1" />
            <el-option label="合作中" :value="2" />
            <el-option label="已结束" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>校企合作列表</span>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon>新增合作</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="企业信息" min-width="200">
          <template #default="{ row }">
            <div class="company-info">
              <el-avatar :size="40" :src="getLogoUrl(row.companyLogo)" />
              <div class="company-detail">
                <div class="company-name">{{ row.companyName || '-' }}</div>
                <div class="company-industry">{{ row.industry || '-' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="coopType" label="合作类型" width="120" />
        <el-table-column prop="coopContent" label="合作内容" min-width="150" show-overflow-tooltip />
        <el-table-column label="合作期限" width="200">
          <template #default="{ row }">
            {{ row.startDate || '-' }} ~ {{ row.endDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="contactPerson" label="对接人" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]" :total="pagination.total" layout="total, sizes, prev, pager, next"
          @size-change="loadData" @current-change="loadData" />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="选择企业" prop="companyId">
          <el-select v-model="formData.companyId" filterable remote :remote-method="searchCompany"
            placeholder="搜索企业名称" style="width: 100%">
            <el-option v-for="c in companyOptions" :key="c.id" :label="c.companyName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="合作类型" prop="coopType">
          <el-select v-model="formData.coopType" placeholder="请选择">
            <el-option label="实习基地" value="实习基地" />
            <el-option label="联合培养" value="联合培养" />
            <el-option label="产学研合作" value="产学研合作" />
            <el-option label="校园招聘" value="校园招聘" />
          </el-select>
        </el-form-item>
        <el-form-item label="合作内容">
          <el-input v-model="formData.coopContent" type="textarea" :rows="3" placeholder="请输入合作内容" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期">
              <el-date-picker v-model="formData.startDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期">
              <el-date-picker v-model="formData.endDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="对接人">
              <el-input v-model="formData.contactPerson" placeholder="请输入对接人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="formData.contactPhone" placeholder="请输入电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-select v-model="formData.status" placeholder="请选择">
            <el-option label="洽谈中" :value="1" />
            <el-option label="合作中" :value="2" />
            <el-option label="已结束" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'

const searchForm = reactive({ companyName: '', status: null as number | null })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const tableData = ref<any[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增合作')
const formRef = ref<FormInstance>()
const companyOptions = ref<any[]>([])
const formData = reactive({
  id: null as number | null, companyId: null as number | null, coopType: '',
  coopContent: '', startDate: '', endDate: '', contactPerson: '', contactPhone: '', status: 1
})
const formRules: FormRules = {
  companyId: [{ required: true, message: '请选择企业', trigger: 'change' }],
  coopType: [{ required: true, message: '请选择合作类型', trigger: 'change' }]
}

const getLogoUrl = (url: string) => url && !url.startsWith('http') ? `http://localhost:8080${url}` : url || ''
const getStatusName = (s: number) => ({ 1: '洽谈中', 2: '合作中', 3: '已结束' }[s] || '未知')
const getStatusType = (s: number) => ({ 1: 'warning', 2: 'success', 3: 'info' }[s] || '')

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/university/cooperation', {
      params: { page: pagination.page, size: pagination.size, ...searchForm }
    })
    if (res.code === 200) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (e: any) {
    // 错误已由request拦截器处理
    tableData.value = []
    pagination.total = 0
  } finally { loading.value = false }
}

const searchCompany = async (keyword: string) => {
  if (!keyword) return
  try {
    const res = await request.get('/university/companies/search', { params: { keyword } })
    if (res.code === 200) companyOptions.value = res.data || []
  } catch (e: any) {
    companyOptions.value = []
  }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { Object.assign(searchForm, { companyName: '', status: null }); handleSearch() }

const handleAdd = () => {
  dialogTitle.value = '新增合作'
  Object.assign(formData, { id: null, companyId: null, coopType: '', coopContent: '',
    startDate: '', endDate: '', contactPerson: '', contactPhone: '', status: 1 })
  companyOptions.value = []
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '编辑合作'
  Object.assign(formData, row)
  if (row.companyId && row.companyName) {
    companyOptions.value = [{ id: row.companyId, companyName: row.companyName }]
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (formData.id) {
        await request.put(`/university/cooperation/${formData.id}`, formData)
        ElMessage.success('更新成功')
      } else {
        await request.post('/university/cooperation', formData)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (e: any) {
      // 错误已由request拦截器处理并显示
    }
  })
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除该合作记录吗？', '提示', { type: 'warning' })
    await request.delete(`/university/cooperation/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    // 用户取消或错误已由request拦截器处理
  }
}

onMounted(() => loadData())
</script>

<style scoped lang="scss">
.cooperation-manage {
  .search-card { margin-bottom: 16px; }
  .card-header { display: flex; justify-content: space-between; align-items: center; }
  .pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
  .company-info { display: flex; align-items: center; gap: 12px;
    .company-detail { .company-name { font-weight: 500; color: #303133; }
      .company-industry { font-size: 12px; color: #909399; } } }
}
</style>
