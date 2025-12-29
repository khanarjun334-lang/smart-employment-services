<template>
  <div class="student-manage">
    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="姓名/学号/手机号" clearable />
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="searchForm.major" placeholder="请输入专业" clearable />
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="searchForm.grade" placeholder="如：2024届" clearable />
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
          <span>学生列表</span>
          <div>
            <el-button type="success" @click="showImportDialog">
              <el-icon><Upload /></el-icon>批量导入
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>添加学生
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="学生信息" min-width="180">
          <template #default="{ row }">
            <div class="student-info">
              <el-avatar :size="40" :src="getAvatarUrl(row.avatar)">
                {{ row.realName?.charAt(0) || row.username?.charAt(0) }}
              </el-avatar>
              <div class="student-detail">
                <div class="student-name">{{ row.realName || row.username }}</div>
                <div class="student-no">{{ row.studentNo }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="major" label="专业" width="120" show-overflow-tooltip />
        <el-table-column prop="grade" label="年级" width="90" />
        <el-table-column prop="className" label="班级" width="100" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column label="简历" width="100">
          <template #default="{ row }">
            <el-progress 
              :percentage="row.resumeCompleteness || 0" 
              :stroke-width="6"
              :color="getCompletenessColor(row.resumeCompleteness)"
            />
          </template>
        </el-table-column>
        <el-table-column label="求职数据" width="120">
          <template #default="{ row }">
            <div class="job-stats">
              <span>投递: {{ row.applicationCount || 0 }}</span>
              <span>面试: {{ row.interviewCount || 0 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="就业状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.employedStatus === 1 ? 'success' : 'info'" size="small">
              {{ row.employedStatus === 1 ? '已就业' : '求职中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="账号状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleResetPassword(row)">重置密码</el-button>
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

    <!-- 添加学生弹窗 -->
    <el-dialog v-model="addDialogVisible" title="添加学生" width="500px" destroy-on-close>
      <el-form ref="addFormRef" :model="addForm" :rules="addFormRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="addForm.username" placeholder="请输入登录用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="addForm.password" placeholder="请输入登录密码" show-password />
        </el-form-item>
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="addForm.studentNo" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="addForm.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="addForm.major" placeholder="请输入专业" />
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="addForm.grade" placeholder="如：2024届" />
        </el-form-item>
        <el-form-item label="班级">
          <el-input v-model="addForm.className" placeholder="请输入班级" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="addForm.email" placeholder="请输入邮箱（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 批量导入弹窗 -->
    <el-dialog v-model="importDialogVisible" title="批量导入学生" width="600px" destroy-on-close>
      <div class="import-content">
        <el-alert type="info" :closable="false" show-icon>
          <template #title>
            <div>
              <p>1. 请先下载导入模板，按模板格式填写学生信息</p>
              <p>2. 必填字段：用户名、密码、学号、姓名</p>
              <p>3. 导入成功后学生可使用用户名和密码登录系统</p>
            </div>
          </template>
        </el-alert>
        
        <div class="import-actions">
          <el-button type="primary" @click="downloadTemplate">
            <el-icon><Download /></el-icon>下载模板
          </el-button>
        </div>

        <el-divider>上传文件</el-divider>

        <el-upload
          ref="uploadRef"
          class="upload-area"
          drag
          action="#"
          :auto-upload="false"
          :limit="1"
          accept=".xlsx,.xls"
          :on-change="handleFileChange"
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">只能上传 xlsx/xls 文件</div>
          </template>
        </el-upload>

        <!-- 预览数据 -->
        <div v-if="importPreviewData.length > 0" class="preview-section">
          <el-divider>预览数据（前5条）</el-divider>
          <el-table :data="importPreviewData.slice(0, 5)" size="small" border>
            <el-table-column prop="username" label="用户名" width="100" />
            <el-table-column prop="password" label="密码" width="100" />
            <el-table-column prop="studentNo" label="学号" width="100" />
            <el-table-column prop="realName" label="姓名" width="80" />
            <el-table-column prop="major" label="专业" />
            <el-table-column prop="grade" label="年级" width="80" />
            <el-table-column prop="className" label="班级" width="80" />
          </el-table>
          <p class="preview-tip">共 {{ importPreviewData.length }} 条数据</p>
        </div>

        <!-- 导入结果 -->
        <div v-if="importResult" class="import-result">
          <el-divider>导入结果</el-divider>
          <el-result 
            :icon="importResult.failCount === 0 ? 'success' : 'warning'"
            :title="importResult.failCount === 0 ? '导入成功' : '部分导入成功'"
          >
            <template #sub-title>
              <p>成功: {{ importResult.successCount }} 条，失败: {{ importResult.failCount }} 条</p>
            </template>
            <template #extra v-if="importResult.failReasons?.length > 0">
              <div class="fail-reasons">
                <p v-for="(reason, index) in importResult.failReasons" :key="index" class="fail-item">
                  {{ reason }}
                </p>
              </div>
            </template>
          </el-result>
        </div>
      </div>
      <template #footer>
        <el-button @click="importDialogVisible = false">关闭</el-button>
        <el-button 
          type="primary" 
          @click="handleImport" 
          :disabled="importPreviewData.length === 0"
          :loading="importing"
        >
          {{ importing ? '导入中，请耐心等待...' : '开始导入' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Upload, Download, UploadFilled } from '@element-plus/icons-vue'
import * as XLSX from 'xlsx'
import request from '@/utils/request'

const searchForm = reactive({ keyword: '', major: '', grade: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const tableData = ref<any[]>([])
const loading = ref(false)

// 添加学生
const addDialogVisible = ref(false)
const addFormRef = ref<FormInstance>()
const addForm = reactive({
  username: '', password: '', studentNo: '', realName: '', major: '', grade: '', className: '', phone: '', email: ''
})
const addFormRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

// 批量导入
const importDialogVisible = ref(false)
const importPreviewData = ref<any[]>([])
const importResult = ref<any>(null)
const importing = ref(false)
const uploadRef = ref()

const getAvatarUrl = (url: string) => url && !url.startsWith('http') ? `http://localhost:8080${url}` : url || ''
const getCompletenessColor = (val: number) => {
  if (val >= 80) return '#67C23A'
  if (val >= 50) return '#E6A23C'
  return '#F56C6C'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/university/students', {
      params: { page: pagination.page, size: pagination.size, ...searchForm }
    })
    if (res.code === 200) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (e: any) {
    tableData.value = []
    pagination.total = 0
  } finally { loading.value = false }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { 
  Object.assign(searchForm, { keyword: '', major: '', grade: '' })
  handleSearch() 
}

const handleAdd = () => {
  Object.assign(addForm, { username: '', password: '', studentNo: '', realName: '', major: '', grade: '', className: '', phone: '', email: '' })
  addDialogVisible.value = true
}

const handleAddSubmit = async () => {
  if (!addFormRef.value) return
  await addFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await request.post('/university/students', addForm)
      ElMessage.success('添加成功')
      addDialogVisible.value = false
      loadData()
    } catch (e: any) {
      // 错误已由request拦截器处理
    }
  })
}

const handleResetPassword = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要重置学生 ${row.realName || row.username} 的密码吗？`, '提示', { type: 'warning' })
    const res = await request.put(`/university/students/${row.id}/reset-password`)
    if (res.code === 200) {
      ElMessage.success(`密码已重置为: ${res.data}`)
    }
  } catch (e: any) {
    // 用户取消或错误已处理
  }
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除学生 ${row.realName || row.username} 吗？`, '提示', { type: 'warning' })
    await request.delete(`/university/students/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    // 用户取消或错误已处理
  }
}

// 批量导入相关
const showImportDialog = () => {
  importPreviewData.value = []
  importResult.value = null
  importDialogVisible.value = true
}

const downloadTemplate = () => {
  const template = [
    { '用户名': 'stu2024001', '密码': '123456', '学号': '2024001', '姓名': '张三', '专业': '计算机科学与技术', '年级': '2024届', '班级': '1班', '手机号': '13800138000', '邮箱': 'zhangsan@example.com' }
  ]
  const ws = XLSX.utils.json_to_sheet(template)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '学生信息')
  XLSX.writeFile(wb, '学生导入模板.xlsx')
}

const handleFileChange = (file: any) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    const data = new Uint8Array(e.target?.result as ArrayBuffer)
    const workbook = XLSX.read(data, { type: 'array' })
    const sheetName = workbook.SheetNames[0]
    const worksheet = workbook.Sheets[sheetName]
    const jsonData = XLSX.utils.sheet_to_json(worksheet)
    
    // 转换字段名
    importPreviewData.value = jsonData.map((row: any) => ({
      username: row['用户名'] || '',
      password: row['密码'] || '',
      studentNo: row['学号'] || '',
      realName: row['姓名'] || '',
      major: row['专业'] || '',
      grade: row['年级'] || '',
      className: row['班级'] || '',
      phone: row['手机号'] ? String(row['手机号']) : '',
      email: row['邮箱'] || ''
    }))
  }
  reader.readAsArrayBuffer(file.raw)
}

const handleImport = async () => {
  if (importPreviewData.value.length === 0) {
    ElMessage.warning('请先上传文件')
    return
  }
  
  const dataCount = importPreviewData.value.length
  if (dataCount > 50000) {
    ElMessage.error('单次导入不能超过50000条')
    return
  }
  
  // 大数据量提示
  if (dataCount > 1000) {
    try {
      await ElMessageBox.confirm(
        `即将导入 ${dataCount} 条数据，预计需要 ${Math.ceil(dataCount / 1000)} 分钟，请耐心等待。`,
        '数据量较大',
        { confirmButtonText: '开始导入', cancelButtonText: '取消', type: 'warning' }
      )
    } catch {
      return
    }
  }
  
  importing.value = true
  importResult.value = null
  
  try {
    // 根据数据量动态设置超时时间（每1000条约1分钟）
    const timeout = Math.max(60000, Math.ceil(dataCount / 500) * 60000)
    const res = await request.post('/university/students/import', importPreviewData.value, { timeout })
    if (res.code === 200) {
      importResult.value = res.data
      if (res.data.successCount > 0) {
        ElMessage.success(`成功导入 ${res.data.successCount} 条数据`)
        loadData()
      }
    }
  } catch (e: any) {
    if (e.code === 'ECONNABORTED' || e.message?.includes('timeout')) {
      ElMessage.warning('导入请求超时，数据可能仍在后台处理中，请稍后刷新查看')
    } else {
      ElMessage.error(e.message || '导入失败')
    }
  } finally {
    importing.value = false
  }
}

onMounted(() => loadData())
</script>

<style scoped lang="scss">
.student-manage {
  .search-card { margin-bottom: 16px; }
  .card-header { display: flex; justify-content: space-between; align-items: center; }
  .pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
  
  .student-info {
    display: flex; align-items: center; gap: 12px;
    .student-detail {
      .student-name { font-weight: 500; color: #303133; }
      .student-no { font-size: 12px; color: #909399; }
    }
  }
  
  .job-stats {
    display: flex; flex-direction: column; gap: 2px;
    font-size: 12px; color: #606266;
  }
}

.import-content {
  .import-actions { margin: 16px 0; }
  .upload-area { width: 100%; }
  .preview-section { margin-top: 16px; }
  .preview-tip { text-align: center; color: #909399; margin-top: 8px; }
  .import-result { margin-top: 16px; }
  .fail-reasons {
    max-height: 150px; overflow-y: auto; text-align: left;
    .fail-item { color: #F56C6C; font-size: 12px; margin: 4px 0; }
  }
}
</style>
