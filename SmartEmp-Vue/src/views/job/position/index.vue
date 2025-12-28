<template>
  <div class="position-container">
    <!-- 搜索栏 + 操作按钮 -->
    <el-card class="toolbar-card">
      <div class="toolbar-wrapper">
        <!-- 左侧：搜索区域 -->
        <div class="search-area">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="职位名称">
              <el-input v-model="searchForm.title" placeholder="请输入职位名称" clearable style="width: 150px" />
            </el-form-item>
            <el-form-item label="城市">
              <el-input v-model="searchForm.city" placeholder="请输入城市" clearable style="width: 120px" />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 100px">
                <el-option label="待审核" :value="0" />
                <el-option label="招聘中" :value="1" />
                <el-option label="已暂停" :value="2" />
                <el-option label="已结束" :value="3" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
              <el-button :icon="Refresh" @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
        <!-- 右侧：操作按钮 -->
        <div class="action-area">
          <el-button type="danger" :icon="Delete" :disabled="!selectedIds.length" @click="handleBatchDelete">
            批量删除 ({{ selectedIds.length }})
          </el-button>
          <el-dropdown @command="handleBatchStatus" :disabled="!selectedIds.length">
            <el-button :disabled="!selectedIds.length">
              批量修改状态 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item :command="1">招聘中</el-dropdown-item>
                <el-dropdown-item :command="2">已暂停</el-dropdown-item>
                <el-dropdown-item :command="3">已结束</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button type="warning" :icon="Upload" @click="handleExport">导出</el-button>
          <el-button type="info" :icon="Download" @click="showImportDialog">导入</el-button>
          <el-button type="success" :icon="Plus" @click="handleAdd">新增职位</el-button>
        </div>
      </div>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" border stripe v-loading="loading" @selection-change="handleSelectionChange" style="width: 100%">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="职位名称" min-width="180" show-overflow-tooltip />
        <el-table-column label="薪资范围" width="120">
          <template #default="{ row }">
            {{ formatSalary(row) }}
          </template>
        </el-table-column>
        <el-table-column prop="experience" label="工作经验" width="100" />
        <el-table-column prop="education" label="学历要求" width="100" />
        <el-table-column prop="jobType" label="职位类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getPositionTypeTag(row.jobType)">
              {{ getPositionTypeText(row.jobType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="city" label="城市" width="100" />
        <el-table-column prop="recruitNum" label="招聘人数" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="查看次数" width="100" />
        <el-table-column prop="applyCount" label="投递次数" width="100" />
        <el-table-column prop="publishTime" label="发布时间" min-width="180" />
        <el-table-column label="操作" fixed="right" width="160">
          <template #default="{ row }">
            <el-button type="primary" size="small" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <span class="pagination-info">共 {{ total }} 条</span>
        <el-pagination
          v-model:current-page="searchForm.page"
          v-model:page-size="searchForm.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" @close="handleDialogClose">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="职位名称" prop="title">
              <el-input v-model="formData.title" placeholder="请输入职位名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职位类型">
              <el-radio-group v-model="formData.jobType">
                <el-radio :label="1">全职</el-radio>
                <el-radio :label="2">兼职</el-radio>
                <el-radio :label="3">实习</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最低薪资">
              <el-input-number v-model="formData.salaryMin" :min="0" placeholder="最低薪资" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最高薪资">
              <el-input-number v-model="formData.salaryMax" :min="0" placeholder="最高薪资" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作经验">
              <el-select v-model="formData.experience" placeholder="请选择工作经验" style="width: 100%">
                <el-option label="应届生" value="应届生" />
                <el-option label="1年以下" value="1年以下" />
                <el-option label="1-3年" value="1-3年" />
                <el-option label="3-5年" value="3-5年" />
                <el-option label="5-10年" value="5-10年" />
                <el-option label="10年以上" value="10年以上" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学历要求">
              <el-select v-model="formData.education" placeholder="请选择学历要求" style="width: 100%">
                <el-option label="不限" value="不限" />
                <el-option label="专科" value="专科" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="城市">
              <el-input v-model="formData.city" placeholder="请输入城市" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="招聘人数">
              <el-input-number v-model="formData.recruitNum" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="工作地址">
          <el-input v-model="formData.address" placeholder="请输入工作地址" />
        </el-form-item>
        <el-form-item label="职位描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入职位描述" />
        </el-form-item>
        <el-form-item label="任职要求">
          <el-input v-model="formData.requirement" type="textarea" :rows="3" placeholder="请输入任职要求" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :label="0">待审核</el-radio>
            <el-radio :label="1">招聘中</el-radio>
            <el-radio :label="2">已暂停</el-radio>
            <el-radio :label="3">已结束</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="导入职位" width="500px">
      <div class="import-content">
        <el-upload
          ref="uploadRef"
          class="upload-area"
          drag
          :auto-upload="false"
          :limit="1"
          accept=".xlsx,.xls"
          :on-change="handleFileChange"
          :on-exceed="handleExceed"
        >
          <el-icon class="el-icon--upload"><Upload /></el-icon>
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">
              只能上传 xlsx/xls 文件。
              <el-button type="primary" link @click="handleDownloadTemplate">下载模板</el-button>
            </div>
          </template>
        </el-upload>
        <div v-if="importResult" class="import-result">
          <el-alert
            :title="`导入完成：成功 ${importResult.successCount} 条，失败 ${importResult.failCount} 条`"
            :type="importResult.failCount > 0 ? 'warning' : 'success'"
            show-icon
          />
          <div v-if="importResult.errors.length > 0" class="error-list">
            <p>错误详情：</p>
            <ul>
              <li v-for="(error, index) in importResult.errors" :key="index">{{ error }}</li>
            </ul>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="importDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleImport" :loading="importLoading" :disabled="!importFile">开始导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules, type UploadInstance, type UploadFile } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Download, Upload, ArrowDown } from '@element-plus/icons-vue'
import { 
  getPositionPage, createPosition, updatePosition, deletePosition,
  batchDeletePositions, batchUpdatePositionStatus, exportPositions, importPositions, downloadPositionTemplate,
  type PositionQuery
} from '@/api/job'
import type { JobPosition } from '@/types/business'

const searchForm = reactive<PositionQuery>({
  page: 1,
  size: 10,
  title: '',
  city: '',
  status: undefined
})

const tableData = ref<JobPosition[]>([])
const total = ref(0)
const loading = ref(false)
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增职位')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const importDialogVisible = ref(false)
const importLoading = ref(false)
const importFile = ref<File | null>(null)
const importResult = ref<{ successCount: number; failCount: number; errors: string[] } | null>(null)
const uploadRef = ref<UploadInstance>()

const formData = reactive<any>({
  title: '',
  jobType: 1,
  salaryMin: undefined,
  salaryMax: undefined,
  experience: '',
  education: '',
  city: '',
  address: '',
  recruitNum: 1,
  description: '',
  requirement: '',
  status: 1
})

const formRules: FormRules = {
  title: [{ required: true, message: '请输入职位名称', trigger: 'blur' }]
}

const formatSalary = (row: any) => {
  if (row.salaryMin && row.salaryMax) {
    const min = row.salaryMin >= 1000 ? `${Math.round(row.salaryMin / 1000)}k` : row.salaryMin
    const max = row.salaryMax >= 1000 ? `${Math.round(row.salaryMax / 1000)}k` : row.salaryMax
    return `${min}-${max}`
  }
  return '面议'
}

const getPositionTypeText = (type: number) => {
  const map: Record<number, string> = { 1: '全职', 2: '兼职', 3: '实习' }
  return map[type] || '未知'
}

const getPositionTypeTag = (type: number) => {
  const map: Record<number, string> = { 1: 'primary', 2: 'success', 3: 'warning' }
  return map[type] || ''
}

const getStatusText = (status: number) => {
  const map: Record<number, string> = { 0: '待审核', 1: '招聘中', 2: '已暂停', 3: '已结束' }
  return map[status] || '未知'
}

const getStatusTag = (status: number) => {
  const map: Record<number, string> = { 0: 'info', 1: 'success', 2: 'warning', 3: 'danger' }
  return map[status] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPositionPage(searchForm)
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('加载数据失败：', error)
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
  searchForm.title = ''
  searchForm.city = ''
  searchForm.status = undefined
  loadData()
}

const handleSelectionChange = (selection: JobPosition[]) => {
  selectedIds.value = selection.map(item => item.id!).filter(id => id !== undefined)
}

const handleAdd = () => {
  dialogTitle.value = '新增职位'
  dialogVisible.value = true
}

const handleEdit = (row: JobPosition) => {
  dialogTitle.value = '编辑职位'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row: JobPosition) => {
  ElMessageBox.confirm('确定要删除该职位吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    showClose: false
  }).then(async () => {
    try {
      await deletePosition(row.id!)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败：', error)
    }
  })
}

const handleBatchDelete = () => {
  if (!selectedIds.value.length) {
    ElMessage.warning('请选择要删除的职位')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个职位吗？`, '批量删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    showClose: false
  }).then(async () => {
    try {
      await batchDeletePositions(selectedIds.value)
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      loadData()
    } catch (error) {
      console.error('批量删除失败：', error)
    }
  })
}

const handleBatchStatus = async (status: number) => {
  if (!selectedIds.value.length) {
    ElMessage.warning('请选择要修改的职位')
    return
  }
  const statusText = getStatusText(status)
  ElMessageBox.confirm(`确定要将选中的 ${selectedIds.value.length} 个职位设为${statusText}吗？`, '批量修改状态', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    showClose: false
  }).then(async () => {
    try {
      await batchUpdatePositionStatus(selectedIds.value, status)
      ElMessage.success('批量修改状态成功')
      selectedIds.value = []
      loadData()
    } catch (error) {
      console.error('批量修改状态失败：', error)
    }
  })
}

const handleExport = async () => {
  try {
    const exportParams = selectedIds.value.length > 0 
      ? { ids: selectedIds.value.join(',') }
      : { ...searchForm }
    const res = await exportPositions(exportParams)
    const blob = new Blob([res as BlobPart], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `职位数据_${new Date().toISOString().slice(0, 10)}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success(selectedIds.value.length > 0 ? `导出成功，共 ${selectedIds.value.length} 条数据` : '导出成功')
  } catch (error) {
    console.error('导出失败：', error)
    ElMessage.error('导出失败')
  }
}

const showImportDialog = () => {
  importFile.value = null
  importResult.value = null
  uploadRef.value?.clearFiles()
  importDialogVisible.value = true
}

const handleFileChange = (file: UploadFile) => {
  importFile.value = file.raw || null
}

const handleExceed = () => {
  ElMessage.warning('只能上传一个文件')
}

const handleDownloadTemplate = async () => {
  try {
    const res = await downloadPositionTemplate()
    const blob = new Blob([res as BlobPart], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '职位导入模板.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
  } catch (error) {
    console.error('下载模板失败：', error)
    ElMessage.error('下载模板失败')
  }
}

const handleImport = async () => {
  if (!importFile.value) {
    ElMessage.warning('请选择要导入的文件')
    return
  }
  importLoading.value = true
  try {
    const res = await importPositions(importFile.value)
    if (res.code === 200 && res.data) {
      importResult.value = res.data
      if (res.data.successCount > 0) {
        loadData()
      }
    }
  } catch (error) {
    console.error('导入失败：', error)
    ElMessage.error('导入失败')
  } finally {
    importLoading.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (formData.id) {
          await updatePosition(formData.id, formData)
          ElMessage.success('更新成功')
        } else {
          await createPosition(formData)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error('提交失败：', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(formData, {
    title: '',
    jobType: 1,
    salaryMin: undefined,
    salaryMax: undefined,
    experience: '',
    education: '',
    city: '',
    address: '',
    recruitNum: 1,
    description: '',
    requirement: '',
    status: 1
  })
  delete formData.id
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.position-container {
  padding: 0;
}

.toolbar-card {
  margin-bottom: 16px;
}

.toolbar-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-area {
  flex: 1;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  margin-bottom: 0;
}

.search-form .el-form-item {
  margin-bottom: 0;
  margin-right: 12px;
}

.action-area {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
  align-items: center;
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

.import-content {
  padding: 10px 0;
}

.upload-area {
  width: 100%;
}

.import-result {
  margin-top: 20px;
}

.error-list {
  margin-top: 10px;
  max-height: 200px;
  overflow-y: auto;
  background-color: #fef0f0;
  padding: 10px;
  border-radius: 4px;
}

.error-list p {
  margin: 0 0 8px 0;
  color: #f56c6c;
  font-weight: 500;
}

.error-list ul {
  margin: 0;
  padding-left: 20px;
}

.error-list li {
  color: #f56c6c;
  font-size: 13px;
  line-height: 1.6;
}
</style>
