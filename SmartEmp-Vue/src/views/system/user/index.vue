<template>
  <div class="user-container">
    <!-- 搜索栏 + 操作按钮 -->
    <el-card class="toolbar-card">
      <div class="toolbar-wrapper">
        <!-- 左侧：搜索区域 -->
        <div class="search-area">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="用户名">
              <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable style="width: 120px" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable style="width: 120px" />
            </el-form-item>
            <el-form-item label="用户类型">
              <el-select v-model="searchForm.userType" placeholder="全部" clearable style="width: 100px">
                <el-option label="求职者" :value="1" />
                <el-option label="企业" :value="2" />
                <el-option label="高校" :value="3" />
                <el-option label="管理员" :value="4" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 80px">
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
          <el-button type="warning" :icon="Download" @click="handleExport">导出</el-button>
          <el-button type="info" :icon="Upload" @click="showImportDialog">导入</el-button>
          <el-button type="success" :icon="Plus" @click="handleAdd">新增用户</el-button>
        </div>
      </div>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">

      <!-- 表格 -->
      <el-table :data="tableData" border stripe v-loading="loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" sortable />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column prop="userType" label="用户类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getUserTypeTag(row.userType)">{{ getUserTypeText(row.userType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" sortable />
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
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="formData.username" placeholder="请输入用户名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="密码" prop="password" v-if="!formData.id">
              <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
            </el-form-item>
            <el-form-item label="用户类型" prop="userType" v-else>
              <el-select v-model="formData.userType" placeholder="请选择" style="width: 100%">
                <el-option label="求职者" :value="1" />
                <el-option label="企业" :value="2" />
                <el-option label="高校" :value="3" />
                <el-option label="管理员" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="formData.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="formData.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="!formData.id">
          <el-col :span="12">
            <el-form-item label="用户类型" prop="userType">
              <el-select v-model="formData.userType" placeholder="请选择" style="width: 100%">
                <el-option label="求职者" :value="1" />
                <el-option label="企业" :value="2" />
                <el-option label="高校" :value="3" />
                <el-option label="管理员" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-else>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="导入用户" width="500px">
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
              只能上传 xlsx/xls 文件，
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
  getUserPage, createUser, updateUser, deleteUser, 
  batchDeleteUsers, batchUpdateUserStatus, exportUsers, importUsers, downloadTemplate,
  type UserQuery
} from '@/api/system/user'
import type { SysUser } from '@/types/system'

const searchForm = reactive<UserQuery>({
  page: 1, size: 10, username: '', email: '', phone: '', userType: undefined, status: undefined
})

const tableData = ref<SysUser[]>([])
const total = ref(0)
const loading = ref(false)
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const importDialogVisible = ref(false)
const importLoading = ref(false)
const importFile = ref<File | null>(null)
const importResult = ref<{ successCount: number; failCount: number; errors: string[] } | null>(null)
const uploadRef = ref<UploadInstance>()

const formData = reactive<SysUser>({
  username: '', password: '', email: '', phone: '', userType: 1, status: 1
})

const formRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getUserPage(searchForm)
    if (res.data?.code === 200 && res.data?.data) {
      tableData.value = res.data.data.records
      total.value = res.data.data.total
    }
  } catch (error) {
    console.error('加载数据失败：', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { searchForm.page = 1; loadData() }
const handleReset = () => {
  searchForm.page = 1; searchForm.username = ''; searchForm.email = ''; searchForm.phone = ''
  searchForm.userType = undefined; searchForm.status = undefined; loadData()
}
const handleSelectionChange = (selection: SysUser[]) => {
  selectedIds.value = selection.map(item => item.id!).filter(id => id !== undefined)
}
const handleAdd = () => { dialogTitle.value = '新增用户'; dialogVisible.value = true }
const handleEdit = (row: SysUser) => { dialogTitle.value = '编辑用户'; Object.assign(formData, row); dialogVisible.value = true }

const handleDelete = (row: SysUser) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning', showClose: false
  }).then(async () => {
    try { await deleteUser(row.id!); ElMessage.success('删除成功'); loadData() } catch (e) { console.error(e) }
  })
}

const handleBatchDelete = () => {
  if (!selectedIds.value.length) { ElMessage.warning('请选择要删除的用户'); return }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个用户吗？`, '批量删除', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning', showClose: false
  }).then(async () => {
    try { await batchDeleteUsers(selectedIds.value); ElMessage.success('批量删除成功'); selectedIds.value = []; loadData() } catch (e) { console.error(e) }
  })
}

const handleBatchStatus = async (status: number) => {
  if (!selectedIds.value.length) { ElMessage.warning('请选择要修改的用户'); return }
  const statusText = status === 1 ? '启用' : '禁用'
  ElMessageBox.confirm(`确定要将选中的 ${selectedIds.value.length} 个用户设为${statusText}吗？`, '批量修改状态', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning', showClose: false
  }).then(async () => {
    try { await batchUpdateUserStatus(selectedIds.value, status); ElMessage.success('批量修改状态成功'); selectedIds.value = []; loadData() } catch (e) { console.error(e) }
  })
}

const handleStatusChange = async (row: SysUser) => {
  try { await updateUser(row.id!, { status: row.status } as SysUser); ElMessage.success('状态修改成功') } 
  catch (e) { row.status = row.status === 1 ? 0 : 1; console.error(e) }
}

const handleExport = async () => {
  try {
    const res = await exportUsers(searchForm)
    const blob = new Blob([res.data as BlobPart], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url; link.download = `用户数据_${new Date().toISOString().slice(0, 10)}.xlsx`; link.click()
    window.URL.revokeObjectURL(url); ElMessage.success('导出成功')
  } catch (e) { console.error(e); ElMessage.error('导出失败') }
}

const showImportDialog = () => { importFile.value = null; importResult.value = null; uploadRef.value?.clearFiles(); importDialogVisible.value = true }
const handleFileChange = (file: UploadFile) => { importFile.value = file.raw || null }
const handleExceed = () => { ElMessage.warning('只能上传一个文件') }

const handleDownloadTemplate = async () => {
  try {
    const res = await downloadTemplate()
    const blob = new Blob([res.data as BlobPart], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a'); link.href = url; link.download = '用户导入模板.xlsx'; link.click()
    window.URL.revokeObjectURL(url)
  } catch (e) { console.error(e); ElMessage.error('下载模板失败') }
}

const handleImport = async () => {
  if (!importFile.value) { ElMessage.warning('请选择要导入的文件'); return }
  importLoading.value = true
  try {
    const res = await importUsers(importFile.value)
    if (res.data?.code === 200 && res.data?.data) { importResult.value = res.data.data; if (res.data.data.successCount > 0) loadData() }
  } catch (e) { console.error(e); ElMessage.error('导入失败') } finally { importLoading.value = false }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (formData.id) { await updateUser(formData.id, formData); ElMessage.success('更新成功') }
        else { await createUser(formData); ElMessage.success('新增成功') }
        dialogVisible.value = false; loadData()
      } catch (e) { console.error(e) } finally { submitLoading.value = false }
    }
  })
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(formData, { username: '', password: '', email: '', phone: '', userType: 1, status: 1 })
  delete formData.id
}

const getUserTypeText = (type: number) => ({ 1: '求职者', 2: '企业', 3: '高校', 4: '管理员' }[type] || '未知')
const getUserTypeTag = (type: number) => ({ 1: 'primary', 2: 'success', 3: 'warning', 4: 'danger' }[type] || '')

onMounted(() => { loadData() })
</script>

<style scoped>
.user-container { padding: 0; }
.toolbar-card { margin-bottom: 16px; }
.toolbar-wrapper { display: flex; justify-content: space-between; align-items: center; }
.search-area { flex: 1; }
.search-form { display: flex; flex-wrap: wrap; align-items: center; margin-bottom: 0; }
.search-form .el-form-item { margin-bottom: 0; margin-right: 12px; }
.action-area { display: flex; gap: 10px; flex-shrink: 0; align-items: center; }
.pagination-container { display: flex; justify-content: space-between; align-items: center; margin-top: 16px; padding-top: 16px; border-top: 1px solid #ebeef5; }
.pagination-info { color: #606266; font-size: 14px; }
.import-content { padding: 10px 0; }
.upload-area { width: 100%; }
.import-result { margin-top: 20px; }
.error-list { margin-top: 10px; max-height: 200px; overflow-y: auto; background-color: #fef0f0; padding: 10px; border-radius: 4px; }
.error-list p { margin: 0 0 8px 0; color: #f56c6c; font-weight: 500; }
.error-list ul { margin: 0; padding-left: 20px; }
.error-list li { color: #f56c6c; font-size: 13px; line-height: 1.6; }
</style>
