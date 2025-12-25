<template>
  <div class="position-manage-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>职位管理</span>
          <el-button type="primary" @click="handleCreate">发布职位</el-button>
        </div>
      </template>

      <!-- 筛选栏 -->
      <el-form :inline="true" class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="statusFilter" @change="handleSearch" clearable>
            <el-option label="全部" :value="undefined" />
            <el-option label="待审核" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下架" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>

      <!-- 职位列表 -->
      <el-table :data="positionList" style="width: 100%">
        <el-table-column prop="positionName" label="职位名称" width="200" />
        <el-table-column label="职位类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.positionType === 1">全职</el-tag>
            <el-tag v-else-if="row.positionType === 2" type="success">兼职</el-tag>
            <el-tag v-else-if="row.positionType === 3" type="warning">实习</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="salaryRange" label="薪资" width="150" />
        <el-table-column prop="city" label="城市" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已发布</el-tag>
            <el-tag v-else-if="row.status === 2" type="info">已下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column prop="applicationCount" label="投递" width="80" />
        <el-table-column label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" text @click="handleEdit(row)">编辑</el-button>
            <el-button 
              v-if="row.status === 1" 
              size="small" 
              text
              @click="handleChangeStatus(row.id, 2)"
            >
              下架
            </el-button>
            <el-button 
              v-if="row.status === 2" 
              type="success"
              size="small" 
              text
              @click="handleChangeStatus(row.id, 1)"
            >
              上架
            </el-button>
            <el-button type="danger" size="small" text @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handleSearch"
        />
      </div>
    </el-card>

    <!-- 发布/编辑职位对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="isEdit ? '编辑职位' : '发布职位'"
      width="800px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="职位名称" prop="positionName">
          <el-input v-model="form.positionName" placeholder="请输入职位名称" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="职位类型" prop="positionType">
              <el-select v-model="form.positionType" placeholder="请选择" style="width: 100%">
                <el-option label="全职" :value="1" />
                <el-option label="兼职" :value="2" />
                <el-option label="实习" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="招聘人数">
              <el-input-number v-model="form.recruiterCount" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学历要求">
              <el-select v-model="form.education" placeholder="请选择" style="width: 100%">
                <el-option label="不限" value="" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经验要求">
              <el-select v-model="form.workYears" placeholder="请选择" style="width: 100%">
                <el-option label="不限" value="" />
                <el-option label="应届生" value="应届生" />
                <el-option label="1年以下" value="1年以下" />
                <el-option label="1-3年" value="1-3年" />
                <el-option label="3-5年" value="3-5年" />
                <el-option label="5年以上" value="5年以上" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="薪资范围">
          <el-input v-model="form.salaryRange" placeholder="例如: 8000-12000" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作城市">
              <el-select v-model="form.city" placeholder="请选择" style="width: 100%">
                <el-option label="北京" value="北京" />
                <el-option label="上海" value="上海" />
                <el-option label="广州" value="广州" />
                <el-option label="深圳" value="深圳" />
                <el-option label="杭州" value="杭州" />
                <el-option label="成都" value="成都" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作地址">
              <el-input v-model="form.workAddress" placeholder="详细地址" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="职位描述" prop="jobDescription">
          <el-input 
            v-model="form.jobDescription" 
            type="textarea" 
            :rows="5"
            placeholder="请描述职位的工作内容和职责"
          />
        </el-form-item>
        
        <el-form-item label="任职要求">
          <el-input 
            v-model="form.jobRequirements" 
            type="textarea" 
            :rows="5"
            placeholder="请描述任职要求"
          />
        </el-form-item>
        
        <el-form-item label="福利待遇">
          <el-input 
            v-model="form.welfare" 
            type="textarea" 
            :rows="3"
            placeholder="例如: 五险一金、带薪年假、节日福利等"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const positionList = ref<any[]>([])
const statusFilter = ref<number | undefined>(undefined)
const page = ref(1)
const size = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const form = reactive({
  id: 0,
  positionName: '',
  positionType: 1,
  education: '',
  workYears: '',
  salaryRange: '',
  city: '',
  workAddress: '',
  recruiterCount: 1,
  jobDescription: '',
  jobRequirements: '',
  welfare: ''
})

const rules = {
  positionName: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
  positionType: [{ required: true, message: '请选择职位类型', trigger: 'change' }],
  jobDescription: [{ required: true, message: '请输入职位描述', trigger: 'blur' }]
}

// 加载职位列表
const handleSearch = async () => {
  try {
    const response = await axios.get('http://localhost:8090/api/company/positions', {
      params: {
        page: page.value,
        size: size.value,
        status: statusFilter.value
      }
    })
    
    if (response.data.code === 200) {
      positionList.value = response.data.data.records
      total.value = response.data.data.total
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '加载失败')
  }
}

// 发布职位
const handleCreate = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

// 编辑职位
const handleEdit = async (position: any) => {
  isEdit.value = true
  
  try {
    const response = await axios.get(`http://localhost:8090/api/company/positions/${position.id}`)
    
    if (response.data.code === 200) {
      Object.assign(form, response.data.data)
      dialogVisible.value = true
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '加载失败')
  }
}

// 提交
const handleSubmit = async () => {
  await formRef.value.validate()
  
  try {
    let response
    if (isEdit.value) {
      response = await axios.put(`http://localhost:8090/api/company/positions/${form.id}`, form)
    } else {
      response = await axios.post('http://localhost:8090/api/company/positions', form)
    }
    
    if (response.data.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '发布成功,等待审核')
      dialogVisible.value = false
      handleSearch()
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

// 更改状态
const handleChangeStatus = async (id: number, status: number) => {
  try {
    const response = await axios.put(
      `http://localhost:8090/api/company/positions/${id}/status`,
      null,
      { params: { status } }
    )
    
    if (response.data.code === 200) {
      ElMessage.success(response.data.message)
      handleSearch()
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

// 删除
const handleDelete = (id: number) => {
  ElMessageBox.confirm('确定要删除这个职位吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`http://localhost:8090/api/company/positions/${id}`)
      
      if (response.data.code === 200) {
        ElMessage.success('删除成功')
        handleSearch()
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(form, {
    id: 0,
    positionName: '',
    positionType: 1,
    education: '',
    workYears: '',
    salaryRange: '',
    city: '',
    workAddress: '',
    recruiterCount: 1,
    jobDescription: '',
    jobRequirements: '',
    welfare: ''
  })
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return '-'
  return new Date(time).toLocaleDateString()
}

onMounted(() => {
  handleSearch()
})
</script>

<style scoped lang="scss">
.position-manage-page {
  padding: 20px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .filter-form {
    margin-bottom: 16px;
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
