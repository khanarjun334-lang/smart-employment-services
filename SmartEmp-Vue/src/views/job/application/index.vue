<template>
  <div class="application-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="职位名称">
          <el-input v-model="searchForm.positionName" placeholder="请输入职位名称" clearable />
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
        <el-table-column prop="seekerId" label="求职者ID" width="100" />
        <el-table-column prop="positionId" label="职位ID" width="100" />
        <el-table-column prop="resumeId" label="简历ID" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="投递时间" width="180" />
        <el-table-column prop="viewTime" label="查看时间" width="180" />
        <el-table-column prop="interviewTime" label="面试时间" width="180" />
        <el-table-column prop="feedback" label="反馈" width="200" show-overflow-tooltip />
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
            <el-form-item label="求职者ID" prop="seekerId">
              <el-input-number v-model="formData.seekerId" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职位ID" prop="positionId">
              <el-input-number v-model="formData.positionId" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="简历ID">
              <el-input-number v-model="formData.resumeId" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="formData.status" placeholder="请选择状态">
                <el-option label="已投递" :value="1" />
                <el-option label="已查看" :value="2" />
                <el-option label="面试邀请" :value="3" />
                <el-option label="面试完成" :value="4" />
                <el-option label="已通过" :value="5" />
                <el-option label="已拒绝" :value="6" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="投递时间">
              <el-date-picker 
                v-model="formData.applyTime" 
                type="datetime" 
                placeholder="选择日期时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="查看时间">
              <el-date-picker 
                v-model="formData.viewTime" 
                type="datetime" 
                placeholder="选择日期时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="面试时间">
          <el-date-picker 
            v-model="formData.interviewTime" 
            type="datetime" 
            placeholder="选择日期时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="反馈内容">
          <el-input v-model="formData.feedback" type="textarea" :rows="3" placeholder="请输入反馈内容" />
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
import { getApplicationPage, createApplication, updateApplication, deleteApplication } from '@/api/job'
import type { JobApplication } from '@/types/business'

const searchForm = reactive({
  page: 1,
  size: 10,
  positionName: ''
})

const tableData = ref<JobApplication[]>([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增投递记录')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const formData = reactive<JobApplication>({
  seekerId: 0,
  positionId: 0,
  resumeId: 0,
  status: 1,
  applyTime: '',
  viewTime: '',
  interviewTime: '',
  feedback: ''
})

const formRules: FormRules = {
  seekerId: [{ required: true, message: '请输入求职者ID', trigger: 'blur' }],
  positionId: [{ required: true, message: '请输入职位ID', trigger: 'blur' }]
}

const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '已投递',
    2: '已查看',
    3: '面试邀请',
    4: '面试完成',
    5: '已通过',
    6: '已拒绝'
  }
  return map[status] || '未知'
}

const getStatusTag = (status: number) => {
  const map: Record<number, string> = {
    1: 'info',
    2: 'primary',
    3: 'warning',
    4: '',
    5: 'success',
    6: 'danger'
  }
  return map[status] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getApplicationPage(searchForm)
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
  searchForm.positionName = ''
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增投递记录'
  dialogVisible.value = true
}

const handleEdit = (row: JobApplication) => {
  dialogTitle.value = '编辑投递记录'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row: JobApplication) => {
  ElMessageBox.confirm('确定要删除该投递记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteApplication(row.id!)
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
          await updateApplication(formData.id, formData)
          ElMessage.success('更新成功')
        } else {
          await createApplication(formData)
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
    seekerId: 0,
    positionId: 0,
    resumeId: 0,
    status: 1,
    applyTime: '',
    viewTime: '',
    interviewTime: '',
    feedback: ''
  })
  delete formData.id
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.application-container {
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
