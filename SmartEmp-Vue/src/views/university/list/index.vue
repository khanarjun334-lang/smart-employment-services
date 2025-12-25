<template>
  <div class="university-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="高校名称">
          <el-input v-model="searchForm.universityName" placeholder="请输入高校名称" clearable />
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
        <el-table-column prop="universityName" label="高校名称" width="200" />
        <el-table-column prop="province" label="所在省份" width="120" />
        <el-table-column prop="city" label="所在城市" width="120" />
        <el-table-column prop="universityType" label="高校类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getUniversityTypeTag(row.universityType)">
              {{ row.universityType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="高校等级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.level" type="success">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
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
            <el-form-item label="高校名称" prop="universityName">
              <el-input v-model="formData.universityName" placeholder="请输入高校名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="高校类型">
              <el-select v-model="formData.universityType" placeholder="请选择高校类型">
                <el-option label="综合类" value="综合类" />
                <el-option label="理工类" value="理工类" />
                <el-option label="师范类" value="师范类" />
                <el-option label="财经类" value="财经类" />
                <el-option label="医药类" value="医药类" />
                <el-option label="艺术类" value="艺术类" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所在省份">
              <el-input v-model="formData.province" placeholder="请输入省份" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在城市">
              <el-input v-model="formData.city" placeholder="请输入城市" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="高校等级">
              <el-select v-model="formData.level" placeholder="请选择高校等级">
                <el-option label="985" value="985" />
                <el-option label="211" value="211" />
                <el-option label="双一流" value="双一流" />
                <el-option label="普通本科" value="普通本科" />
                <el-option label="专科" value="专科" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学生人数">
              <el-input-number v-model="formData.studentCount" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="地址">
          <el-input v-model="formData.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人">
              <el-input v-model="formData.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="高校简介">
          <el-input v-model="formData.introduction" type="textarea" :rows="3" placeholder="请输入高校简介" />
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
import { getUniversityPage, createUniversity, updateUniversity, deleteUniversity } from '@/api/university'
import type { University } from '@/types/business'

const searchForm = reactive({
  page: 1,
  size: 10,
  universityName: ''
})

const tableData = ref<University[]>([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增高校')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const formData = reactive<University>({
  universityName: '',
  province: '',
  city: '',
  address: '',
  universityType: '',
  level: '',
  studentCount: 0,
  contactPerson: '',
  contactPhone: '',
  introduction: ''
})

const formRules: FormRules = {
  universityName: [{ required: true, message: '请输入高校名称', trigger: 'blur' }],
  contactPhone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const getUniversityTypeTag = (type: string) => {
  const map: Record<string, string> = {
    '综合类': 'primary',
    '理工类': 'success',
    '师范类': 'warning',
    '财经类': 'danger',
    '医药类': 'info'
  }
  return map[type] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getUniversityPage(searchForm)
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
  searchForm.universityName = ''
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增高校'
  dialogVisible.value = true
}

const handleEdit = (row: University) => {
  dialogTitle.value = '编辑高校'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleDelete = (row: University) => {
  ElMessageBox.confirm('确定要删除该高校吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteUniversity(row.id!)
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
          await updateUniversity(formData.id, formData)
          ElMessage.success('更新成功')
        } else {
          await createUniversity(formData)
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
    universityName: '',
    province: '',
    city: '',
    address: '',
    universityType: '',
    level: '',
    studentCount: 0,
    contactPerson: '',
    contactPhone: '',
    introduction: ''
  })
  delete formData.id
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.university-container {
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
