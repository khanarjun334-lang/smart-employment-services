<template>
  <div class="role-container">
    <!-- 搜索栏 + 操作按钮 -->
    <el-card class="toolbar-card">
      <div class="toolbar-wrapper">
        <!-- 左侧：搜索区域 -->
        <div class="search-area">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="角色名称">
              <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" clearable style="width: 150px" />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 100px">
                <el-option label="启用" :value="1" />
                <el-option label="禁用" :value="0" />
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
                <el-dropdown-item :command="1">启用</el-dropdown-item>
                <el-dropdown-item :command="0">禁用</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button type="warning" :icon="Upload" @click="handleExport">导出</el-button>
          <el-button type="info" :icon="Download" @click="showImportDialog">导入</el-button>
          <el-button type="success" :icon="Plus" @click="handleAdd">新增角色</el-button>
        </div>
      </div>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" border stripe v-loading="loading" @selection-change="handleSelectionChange" style="width: 100%">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" sortable />
        <el-table-column prop="roleName" label="角色名称" min-width="150" />
        <el-table-column prop="roleCode" label="角色编码" min-width="150" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="180" sortable />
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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="handleDialogClose">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="formData.roleCode" placeholder="请输入角色编码，如：admin" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="导入角色" width="500px">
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
          <div v-if="importResult.warnings && importResult.warnings.length > 0" class="warning-list">
            <p>提示信息：</p>
            <ul>
              <li v-for="(warning, index) in importResult.warnings" :key="'w'+index">{{ warning }}</li>
            </ul>
          </div>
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
  getRolePage, createRole, updateRole, deleteRole,
  batchDeleteRoles, batchUpdateRoleStatus, exportRoles, importRoles, downloadRoleTemplate,
  type RoleQuery
} from '@/api/system/role'
import type { SysRole } from '@/types/system'

const searchForm = reactive<RoleQuery>({
  page: 1,
  size: 10,
  roleName: '',
  status: undefined
})

const tableData = ref<SysRole[]>([])
const total = ref(0)
const loading = ref(false)
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const importDialogVisible = ref(false)
const importLoading = ref(false)
const importFile = ref<File | null>(null)
const importResult = ref<{ successCount: number; failCount: number; errors: string[]; warnings?: string[] } | null>(null)
const uploadRef = ref<UploadInstance>()

const formData = reactive<SysRole>({
  roleName: '',
  roleCode: '',
  description: '',
  status: 1
})

const formRules: FormRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRolePage(searchForm)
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
  searchForm.roleName = ''
  searchForm.status = undefined
  loadData()
}

const handleSelectionChange = (selection: SysRole[]) => {
  selectedIds.value = selection.map(item => item.id!).filter(id => id !== undefined)
}

const handleAdd = () => {
  dialogTitle.value = '新增角色'
  dialogVisible.value = true
}

const handleEdit = (row: SysRole) => {
  dialogTitle.value = '编辑角色'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row: SysRole) => {
  ElMessageBox.confirm('确定要删除该角色吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    showClose: false
  }).then(async () => {
    try {
      await deleteRole(row.id!)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败：', error)
    }
  })
}

const handleBatchDelete = () => {
  if (!selectedIds.value.length) {
    ElMessage.warning('请选择要删除的角色')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个角色吗？`, '批量删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    showClose: false
  }).then(async () => {
    try {
      await batchDeleteRoles(selectedIds.value)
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
    ElMessage.warning('请选择要修改的角色')
    return
  }
  const statusText = status === 1 ? '启用' : '禁用'
  ElMessageBox.confirm(`确定要将选中的 ${selectedIds.value.length} 个角色设为${statusText}吗？`, '批量修改状态', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    showClose: false
  }).then(async () => {
    try {
      await batchUpdateRoleStatus(selectedIds.value, status)
      ElMessage.success('批量修改状态成功')
      selectedIds.value = []
      loadData()
    } catch (error) {
      console.error('批量修改状态失败：', error)
    }
  })
}

const handleStatusChange = async (row: SysRole) => {
  try {
    await updateRole(row.id!, { status: row.status } as SysRole)
    ElMessage.success('状态修改成功')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
    console.error('状态修改失败：', error)
  }
}

const handleExport = async () => {
  try {
    // 如果有选中的数据，则导出选中的；否则根据搜索条件导出
    const exportParams = selectedIds.value.length > 0 
      ? { ids: selectedIds.value.join(',') }
      : { ...searchForm }
    const res = await exportRoles(exportParams)
    const blob = new Blob([res as BlobPart], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `角色数据_${new Date().toISOString().slice(0, 10)}.xlsx`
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
    const res = await downloadRoleTemplate()
    const blob = new Blob([res as BlobPart], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '角色导入模板.xlsx'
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
    const res = await importRoles(importFile.value)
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
          await updateRole(formData.id, formData)
          ElMessage.success('更新成功')
        } else {
          await createRole(formData)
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
    roleName: '',
    roleCode: '',
    description: '',
    status: 1
  })
  delete formData.id
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.role-container {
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

.warning-list {
  margin-top: 10px;
  max-height: 100px;
  overflow-y: auto;
  background-color: #fdf6ec;
  padding: 10px;
  border-radius: 4px;
}

.warning-list p {
  margin: 0 0 8px 0;
  color: #e6a23c;
  font-weight: 500;
}

.warning-list ul {
  margin: 0;
  padding-left: 20px;
}

.warning-list li {
  color: #e6a23c;
  font-size: 13px;
  line-height: 1.6;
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
