<template>
  <div class="employment-container">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon" style="background: #409eff;">
              <el-icon :size="30"><UserFilled /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ statsData.totalStudents }}</div>
              <div class="stats-label">总学生数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon" style="background: #67c23a;">
              <el-icon :size="30"><Select /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ statsData.employedStudents }}</div>
              <div class="stats-label">已就业人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon" style="background: #e6a23c;">
              <el-icon :size="30"><TrendCharts /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ statsData.employmentRate }}%</div>
              <div class="stats-label">就业率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon" style="background: #f56c6c;">
              <el-icon :size="30"><Money /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ statsData.avgSalary }}k</div>
              <div class="stats-label">平均薪资</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="search-card">
      <div class="search-wrapper">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="学生姓名">
            <el-input v-model="searchForm.studentName" placeholder="请输入学生姓名" clearable />
          </el-form-item>
          <el-form-item label="毕业年份">
            <el-select v-model="searchForm.graduationYear" placeholder="请选择毕业年份" clearable>
              <el-option label="2025" :value="2025" />
              <el-option label="2024" :value="2024" />
              <el-option label="2023" :value="2023" />
              <el-option label="2022" :value="2022" />
            </el-select>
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
                <el-dropdown-item :command="1">已就业</el-dropdown-item>
                <el-dropdown-item :command="2">未就业</el-dropdown-item>
                <el-dropdown-item :command="3">升学</el-dropdown-item>
                <el-dropdown-item :command="4">出国</el-dropdown-item>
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
        <el-table-column prop="studentName" label="学生姓名" min-width="100" />
        <el-table-column prop="studentNo" label="学号" min-width="120" />
        <el-table-column prop="major" label="专业" min-width="120" />
        <el-table-column prop="grade" label="年级" width="100" />
        <el-table-column prop="status" label="就业状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getEmploymentStatusTag(row.status)">
              {{ getEmploymentStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="companyName" label="就业企业" min-width="180" />
        <el-table-column prop="position" label="职位" min-width="120" />
        <el-table-column prop="salary" label="薪资" width="100" />
        <el-table-column prop="startDate" label="入职时间" width="120" />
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" @close="handleDialogClose">
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学生姓名" prop="studentName">
              <el-input v-model="formData.studentName" placeholder="请输入学生姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学号" prop="studentNo">
              <el-input v-model="formData.studentNo" placeholder="请输入学号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专业">
              <el-input v-model="formData.major" placeholder="请输入专业" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年级">
              <el-input v-model="formData.grade" placeholder="请输入年级" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="就业状态">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">已就业</el-radio>
            <el-radio :label="2">未就业</el-radio>
            <el-radio :label="3">升学</el-radio>
            <el-radio :label="4">出国</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-row :gutter="20" v-if="formData.status === 1">
          <el-col :span="12">
            <el-form-item label="就业企业">
              <el-input v-model="formData.companyName" placeholder="请输入企业名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职位">
              <el-input v-model="formData.position" placeholder="请输入职位" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20" v-if="formData.status === 1">
          <el-col :span="12">
            <el-form-item label="薪资">
              <el-input v-model="formData.salary" placeholder="如：8000" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职时间">
              <el-date-picker 
                v-model="formData.startDate" 
                type="date" 
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
              />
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
    <el-dialog v-model="importDialogVisible" title="导入就业统计数据" width="500px">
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
import { Search, Refresh, Plus, Edit, Delete, UserFilled, Select, TrendCharts, Money, Download, Upload, ArrowDown } from '@element-plus/icons-vue'
import { 
  getEmploymentPage, createEmployment, updateEmployment, deleteEmployment,
  batchDeleteEmployments, batchUpdateEmploymentStatus, exportEmployments, importEmployments, downloadEmploymentTemplate
} from '@/api/university'
import type { StudentEmployment } from '@/types/business'

const searchForm = reactive({
  page: 1,
  size: 10,
  studentName: '',
  graduationYear: null as number | null
})

const statsData = reactive({
  totalStudents: 0,
  employedStudents: 0,
  employmentRate: 0,
  avgSalary: 0
})

const tableData = ref<StudentEmployment[]>([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增就业信息')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()
const selectedIds = ref<number[]>([])
const importDialogVisible = ref(false)
const importLoading = ref(false)
const uploadRef = ref<UploadInstance>()
const importFile = ref<File | null>(null)

const formData = reactive<StudentEmployment>({
  studentName: '',
  studentNo: '',
  major: '',
  grade: '',
  status: 1,
  companyName: '',
  position: '',
  salary: '',
  startDate: ''
})

const formRules: FormRules = {
  studentName: [{ required: true, message: '请输入学生姓名', trigger: 'blur' }],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }]
}

const getEmploymentStatusText = (status: number) => {
  const map: Record<number, string> = { 1: '已就业', 2: '未就业', 3: '升学', 4: '出国' }
  return map[status] || '未知'
}

const getEmploymentStatusTag = (status: number) => {
  const map: Record<number, string> = { 1: 'success', 2: 'warning', 3: 'primary', 4: 'info' }
  return map[status] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getEmploymentPage(searchForm)
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records
      total.value = res.data.total
      
      // 计算统计数据
      statsData.totalStudents = res.data.total
      statsData.employedStudents = res.data.records.filter((item: StudentEmployment) => item.status === 1).length
      statsData.employmentRate = statsData.totalStudents > 0 
        ? Math.round((statsData.employedStudents / statsData.totalStudents) * 100) 
        : 0
      // 模拟平均薪资
      statsData.avgSalary = 8.5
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
  searchForm.studentName = ''
  searchForm.graduationYear = null
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增就业信息'
  dialogVisible.value = true
}

const handleEdit = (row: StudentEmployment) => {
  dialogTitle.value = '编辑就业信息'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row: StudentEmployment) => {
  ElMessageBox.confirm('确定要删除该就业信息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteEmployment(row.id!)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败：', error)
    }
  })
}

const handleSelectionChange = (selection: StudentEmployment[]) => {
  selectedIds.value = selection.map(item => item.id!)
}

const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要删除的就业记录')
    return
  }
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条就业记录吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await batchDeleteEmployments(selectedIds.value)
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
    ElMessage.warning('请选择要修改的就业记录')
    return
  }
  const statusText = getEmploymentStatusText(status)
  ElMessageBox.confirm(`确定要将选中的 ${selectedIds.value.length} 条就业记录状态修改为"${statusText}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await batchUpdateEmploymentStatus(selectedIds.value, status)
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
    const res = await exportEmployments(exportParams)
    const blob = new Blob([res as any], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `就业统计数据_${new Date().getTime()}.xlsx`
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
    const res = await downloadEmploymentTemplate()
    const blob = new Blob([res as any], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '就业统计导入模板.xlsx'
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
    const res = await importEmployments(importFile.value)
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
          await updateEmployment(formData.id, formData)
          ElMessage.success('更新成功')
        } else {
          await createEmployment(formData)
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
    studentName: '',
    studentNo: '',
    major: '',
    grade: '',
    status: 1,
    companyName: '',
    position: '',
    salary: '',
    startDate: ''
  })
  delete formData.id
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.employment-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  display: flex;
  align-items: center;
}

.batch-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stats-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stats-content {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-right: 20px;
}

.stats-info {
  flex: 1;
}

.stats-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  line-height: 1.2;
}

.stats-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
