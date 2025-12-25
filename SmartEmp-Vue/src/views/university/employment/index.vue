<template>
  <div class="employment-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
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
          <el-button type="success" :icon="Plus" @click="handleAdd">新增</el-button>
        </el-form-item>
      </el-form>
    </el-card>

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

    <el-card class="table-card">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="studentName" label="学生姓名" width="100" />
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="major" label="专业" width="120" />
        <el-table-column prop="graduationYear" label="毕业年份" width="100" />
        <el-table-column prop="employmentStatus" label="就业状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getEmploymentStatusTag(row.employmentStatus)">
              {{ getEmploymentStatusText(row.employmentStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="companyName" label="就业企业" width="180" />
        <el-table-column prop="position" label="职位" width="120" />
        <el-table-column prop="salary" label="薪资" width="100" />
        <el-table-column prop="employmentDate" label="就业时间" width="120" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button type="success" size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" :icon="Delete" @click="handleDelete(row)">删除</el-button>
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
            <el-form-item label="学号" prop="studentId">
              <el-input v-model="formData.studentId" placeholder="请输入学号" />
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
            <el-form-item label="毕业年份">
              <el-input-number v-model="formData.graduationYear" :min="2020" :max="2030" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="就业状态">
          <el-radio-group v-model="formData.employmentStatus">
            <el-radio :label="1">已就业</el-radio>
            <el-radio :label="2">未就业</el-radio>
            <el-radio :label="3">升学</el-radio>
            <el-radio :label="4">出国</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-row :gutter="20" v-if="formData.employmentStatus === 1">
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
        <el-row :gutter="20" v-if="formData.employmentStatus === 1">
          <el-col :span="12">
            <el-form-item label="薪资">
              <el-input v-model="formData.salary" placeholder="如：8k-12k" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="就业时间">
              <el-date-picker 
                v-model="formData.employmentDate" 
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, UserFilled, Select, TrendCharts, Money } from '@element-plus/icons-vue'
import { getEmploymentPage, createEmployment, updateEmployment, deleteEmployment } from '@/api/university'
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

const formData = reactive<StudentEmployment>({
  studentName: '',
  studentId: '',
  major: '',
  graduationYear: new Date().getFullYear(),
  employmentStatus: 1,
  companyName: '',
  position: '',
  salary: '',
  employmentDate: ''
})

const formRules: FormRules = {
  studentName: [{ required: true, message: '请输入学生姓名', trigger: 'blur' }],
  studentId: [{ required: true, message: '请输入学号', trigger: 'blur' }]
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
      statsData.employedStudents = res.data.records.filter((item: StudentEmployment) => item.employmentStatus === 1).length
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
    studentId: '',
    major: '',
    graduationYear: new Date().getFullYear(),
    employmentStatus: 1,
    companyName: '',
    position: '',
    salary: '',
    employmentDate: ''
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
