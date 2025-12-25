<template>
  <div class="position-container">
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
        <el-table-column prop="positionName" label="职位名称" width="180" />
        <el-table-column prop="salaryRange" label="薪资范围" width="120" />
        <el-table-column prop="workYears" label="工作经验" width="100" />
        <el-table-column prop="education" label="学历要求" width="100" />
        <el-table-column prop="positionType" label="职位类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getPositionTypeTag(row.positionType)">
              {{ getPositionTypeText(row.positionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="recruiterCount" label="招聘人数" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="查看次数" width="100" />
        <el-table-column prop="applicationCount" label="投递次数" width="100" />
        <el-table-column prop="publishTime" label="发布时间" width="180" />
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
            <el-form-item label="职位名称" prop="positionName">
              <el-input v-model="formData.positionName" placeholder="请输入职位名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="薪资范围">
              <el-input v-model="formData.salaryRange" placeholder="如：8k-12k" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作经验">
              <el-select v-model="formData.workYears" placeholder="请选择工作经验">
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
              <el-select v-model="formData.education" placeholder="请选择学历要求">
                <el-option label="不限" value="不限" />
                <el-option label="专科" value="专科" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="职位类型">
              <el-radio-group v-model="formData.positionType">
                <el-radio :label="1">全职</el-radio>
                <el-radio :label="2">兼职</el-radio>
                <el-radio :label="3">实习</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="招聘人数">
              <el-input-number v-model="formData.recruiterCount" :min="1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="工作地点">
          <el-input v-model="formData.workAddress" placeholder="请输入工作地点" />
        </el-form-item>
        <el-form-item label="职位描述">
          <el-input v-model="formData.jobDescription" type="textarea" :rows="3" placeholder="请输入职位描述" />
        </el-form-item>
        <el-form-item label="任职要求">
          <el-input v-model="formData.jobRequirements" type="textarea" :rows="3" placeholder="请输入任职要求" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="formData.status">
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getPositionPage, createPosition, updatePosition, deletePosition } from '@/api/job'
import type { JobPosition } from '@/types/business'

const searchForm = reactive({
  page: 1,
  size: 10,
  positionName: ''
})

const tableData = ref<JobPosition[]>([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增职位')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const formData = reactive<JobPosition>({
  positionName: '',
  salaryRange: '',
  workYears: '',
  education: '',
  positionType: 1,
  jobDescription: '',
  jobRequirements: '',
  workAddress: '',
  recruiterCount: 1,
  status: 1
})

const formRules: FormRules = {
  positionName: [{ required: true, message: '请输入职位名称', trigger: 'blur' }]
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
  const map: Record<number, string> = { 1: '招聘中', 2: '已暂停', 3: '已结束' }
  return map[status] || '未知'
}

const getStatusTag = (status: number) => {
  const map: Record<number, string> = { 1: 'success', 2: 'warning', 3: 'info' }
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
  searchForm.positionName = ''
  loadData()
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
    type: 'warning'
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
    positionName: '',
    salaryRange: '',
    workYears: '',
    education: '',
    positionType: 1,
    jobDescription: '',
    jobRequirements: '',
    workAddress: '',
    recruiterCount: 1,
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
