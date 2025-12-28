<template>
  <div class="resume-container">
    <el-card class="search-card">
      <div class="search-wrapper">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="简历名称">
            <el-input v-model="searchForm.resumeName" placeholder="请输入简历名称" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="batch-actions">
          <el-button type="danger" :icon="Delete" :disabled="selectedIds.length === 0" @click="handleBatchDelete">批量删除</el-button>
          <el-dropdown :disabled="selectedIds.length === 0" @command="handleBatchStatus">
            <el-button type="warning" :disabled="selectedIds.length === 0">
              批量修改状态 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item :command="1">公开</el-dropdown-item>
                <el-dropdown-item :command="0">隐藏</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button type="info" :icon="Upload" @click="handleExport">导出</el-button>
          <el-button type="primary" :icon="Download" @click="importDialogVisible = true">导入</el-button>
          <el-button type="success" :icon="Plus" @click="handleAdd">新增</el-button>
        </div>
      </div>
    </el-card>

    <el-card class="table-card">
      <el-table :data="tableData" border stripe v-loading="loading" @selection-change="handleSelectionChange" style="width: 100%">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="resumeName" label="简历名称" min-width="200" />
        <el-table-column prop="isDefault" label="默认简历" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isDefault === 1 ? 'success' : 'info'">
              {{ row.isDefault === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'">
              {{ row.status === 1 ? '公开' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="completeness" label="完整度" min-width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.completeness || 0" :color="getProgressColor(row.completeness)" />
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="查看次数" width="100" />
        <el-table-column prop="downloadCount" label="下载次数" width="100" />
        <el-table-column prop="createTime" label="创建时间" min-width="180" />
        <el-table-column label="操作" fixed="right" width="160">
          <template #default="{ row }">
            <el-button type="primary" size="small" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="searchForm.page"
        v-model:page-size="searchForm.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        class="pagination"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="handleDialogClose">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="简历名称" prop="resumeName">
          <el-input v-model="formData.resumeName" placeholder="请输入简历名称" />
        </el-form-item>
        <el-form-item label="默认简历">
          <el-radio-group v-model="formData.isDefault">
            <el-radio :label="1">是</el-radio>
            <el-radio :label="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">公开</el-radio>
            <el-radio :label="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="完整度">
          <el-slider v-model="formData.completeness" :max="100" :marks="{ 0: '0%', 50: '50%', 100: '100%' }" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="导入简历数据" width="500px">
      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :limit="1"
        accept=".xlsx,.xls"
        :on-change="handleFileChange"
        drag
      >
        <el-icon class="el-icon--upload"><Upload /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip">
            只能上传 xlsx/xls 文件
            <el-button type="primary" link @click="handleDownloadTemplate">下载模板</el-button>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleImport" :loading="importLoading">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules, type UploadInstance } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Download, Upload, ArrowDown } from '@element-plus/icons-vue'
import { 
  getResumePage, createResume, updateResume, deleteResume,
  batchDeleteResumes, batchUpdateResumeStatus, exportResumes, importResumes, downloadResumeTemplate
} from '@/api/seeker'
import type { Resume } from '@/types/business'

const searchForm = reactive({
  page: 1,
  size: 10,
  resumeName: ''
})

const tableData = ref<Resume[]>([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增简历')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const selectedIds = ref<number[]>([])
const importDialogVisible = ref(false)
const importLoading = ref(false)
const uploadRef = ref<UploadInstance>()
const importFile = ref<File | null>(null)

const formData = reactive<Resume>({
  resumeName: '',
  isDefault: 0,
  status: 1,
  completeness: 0
})

const formRules: FormRules = {
  resumeName: [{ required: true, message: '请输入简历名称', trigger: 'blur' }]
}

const getProgressColor = (percentage: number) => {
  if (percentage < 30) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getResumePage(searchForm)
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
  searchForm.resumeName = ''
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增简历'
  dialogVisible.value = true
}

const handleEdit = (row: Resume) => {
  dialogTitle.value = '编辑简历'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row: Resume) => {
  ElMessageBox.confirm('确定要删除该简历吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteResume(row.id!)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败：', error)
    }
  })
}

const handleSelectionChange = (selection: Resume[]) => {
  selectedIds.value = selection.map(item => item.id!)
}

const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要删除的简历')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条简历吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await batchDeleteResumes(selectedIds.value)
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      loadData()
    } catch (error) {
      console.error('批量删除失败：', error)
    }
  })
}

const handleBatchStatus = async (status: number) => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要修改的简历')
    return
  }
  const statusText = status === 1 ? '公开' : '隐藏'
  ElMessageBox.confirm(`确定要将选中的 ${selectedIds.value.length} 条简历状态修改为"${statusText}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await batchUpdateResumeStatus(selectedIds.value, status)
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
    // 如果有选中的数据，则导出选中的；否则根据搜索条件导出
    const exportParams = selectedIds.value.length > 0 
      ? { ids: selectedIds.value.join(',') }
      : { ...searchForm }
    const res = await exportResumes(exportParams)
    const blob = new Blob([res as any], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `简历数据_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success(selectedIds.value.length > 0 ? `导出成功，共 ${selectedIds.value.length} 条数据` : '导出成功')
  } catch (error) {
    console.error('导出失败：', error)
    ElMessage.error('导出失败')
  }
}

const handleFileChange = (file: any) => {
  importFile.value = file.raw
}

const handleDownloadTemplate = async () => {
  try {
    const res = await downloadResumeTemplate()
    const blob = new Blob([res as any], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '简历导入模板.xlsx'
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
    const res = await importResumes(importFile.value)
    if (res.code === 200 && res.data) {
      const { successCount, failCount, errors } = res.data
      if (failCount > 0) {
        ElMessage.warning(`导入完成：成功 ${successCount} 条，失败 ${failCount} 条`)
        console.log('导入错误详情：', errors)
      } else {
        ElMessage.success(`导入成功：${successCount} 条`)
      }
      importDialogVisible.value = false
      importFile.value = null
      uploadRef.value?.clearFiles()
      loadData()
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
          await updateResume(formData.id, formData)
          ElMessage.success('更新成功')
        } else {
          await createResume(formData)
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
    resumeName: '',
    isDefault: 0,
    status: 1,
    completeness: 0
  })
  delete formData.id
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.resume-container {
  padding: 0;
}

.search-card {
  margin-bottom: 16px;
}

.search-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.batch-actions {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
  align-items: center;
}

.table-card {
  margin-bottom: 0;
}

.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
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
