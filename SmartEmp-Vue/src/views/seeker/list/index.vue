<template>
  <div class="seeker-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="姓名">
          <el-input v-model="searchForm.realName" placeholder="请输入姓名" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          <el-button type="success" :icon="Plus" @click="handleAdd">新增</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="80" />
        <el-table-column prop="education" label="学历" width="100" />
        <el-table-column prop="major" label="专业" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="jobStatus" label="求职状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getJobStatusType(row.jobStatus)">
              {{ getJobStatusText(row.jobStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expectedPosition" label="期望职位" width="120" />
        <el-table-column prop="expectedSalary" label="期望薪资" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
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
            <el-form-item label="姓名" prop="realName">
              <el-input v-model="formData.realName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="formData.gender">
                <el-radio label="男">男</el-radio>
                <el-radio label="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学历">
              <el-select v-model="formData.education" placeholder="请选择学历">
                <el-option label="高中" value="高中" />
                <el-option label="专科" value="专科" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业">
              <el-input v-model="formData.major" placeholder="请输入专业" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="formData.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="formData.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="求职状态">
              <el-select v-model="formData.jobStatus" placeholder="请选择求职状态">
                <el-option label="在职" :value="1" />
                <el-option label="离职" :value="2" />
                <el-option label="应届" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望职位">
              <el-input v-model="formData.expectedPosition" placeholder="请输入期望职位" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="期望薪资">
              <el-input v-model="formData.expectedSalary" placeholder="如：8k-12k" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期望城市">
              <el-input v-model="formData.expectedCity" placeholder="请输入期望城市" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="个人简介">
          <el-input v-model="formData.selfIntroduction" type="textarea" :rows="3" placeholder="请输入个人简介" />
        </el-form-item>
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
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getSeekerPage, createSeeker, updateSeeker, deleteSeeker } from '@/api/seeker'
import type { JobSeeker } from '@/types/business'

const searchForm = reactive({
  page: 1,
  size: 10,
  realName: ''
})

const tableData = ref<JobSeeker[]>([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增求职者')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const formData = reactive<JobSeeker>({
  realName: '',
  gender: '男',
  education: '',
  major: '',
  phone: '',
  email: '',
  jobStatus: 2,
  expectedPosition: '',
  expectedSalary: '',
  expectedCity: '',
  selfIntroduction: ''
})

const formRules: FormRules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const getJobStatusText = (status: number) => {
  const map: Record<number, string> = { 1: '在职', 2: '离职', 3: '应届' }
  return map[status] || '未知'
}

const getJobStatusType = (status: number) => {
  const map: Record<number, string> = { 1: 'success', 2: 'warning', 3: 'primary' }
  return map[status] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getSeekerPage(searchForm)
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
  searchForm.realName = ''
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增求职者'
  dialogVisible.value = true
}

const handleEdit = (row: JobSeeker) => {
  dialogTitle.value = '编辑求职者'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row: JobSeeker) => {
  ElMessageBox.confirm('确定要删除该求职者吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteSeeker(row.id!)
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
          await updateSeeker(formData.id, formData)
          ElMessage.success('更新成功')
        } else {
          await createSeeker(formData)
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
    realName: '',
    gender: '男',
    education: '',
    major: '',
    phone: '',
    email: '',
    jobStatus: 2,
    expectedPosition: '',
    expectedSalary: '',
    expectedCity: '',
    selfIntroduction: ''
  })
  delete formData.id
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.seeker-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
