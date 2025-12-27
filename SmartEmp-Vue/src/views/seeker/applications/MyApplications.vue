<template>
  <div class="my-applications-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的投递</span>
          <el-radio-group v-model="statusFilter" @change="handleSearch">
            <el-radio-button :label="undefined">全部</el-radio-button>
            <el-radio-button :label="1">已投递</el-radio-button>
            <el-radio-button :label="2">已查看</el-radio-button>
            <el-radio-button :label="3">邀请面试</el-radio-button>
            <el-radio-button :label="4">不合适</el-radio-button>
            <el-radio-button :label="5">已录用</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <!-- 投递列表 -->
      <el-table :data="applicationList" style="width: 100%">
        <el-table-column prop="jobTitle" label="职位名称" width="200" />
        <el-table-column prop="companyName" label="公司名称" width="180" />
        <el-table-column prop="resumeName" label="简历" width="150" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="info">已投递</el-tag>
            <el-tag v-else-if="row.status === 2" type="primary">已查看</el-tag>
            <el-tag v-else-if="row.status === 3" type="success">邀请面试</el-tag>
            <el-tag v-else-if="row.status === 4" type="danger">不合适</el-tag>
            <el-tag v-else-if="row.status === 5" type="success">已录用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="投递时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.applyTime) }}
          </template>
        </el-table-column>
        <el-table-column label="查看时间" width="180">
          <template #default="{ row }">
            {{ row.viewTime ? formatTime(row.viewTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="反馈" min-width="200">
          <template #default="{ row }">
            {{ row.feedback || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small" 
              text
              @click="viewDetail(row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSearch"
          @current-change="handleSearch"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="投递详情" width="700px">
      <div v-if="currentApplication">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="职位名称">
            {{ currentApplication.jobTitle }}
          </el-descriptions-item>
          <el-descriptions-item label="公司名称">
            {{ currentApplication.companyName }}
          </el-descriptions-item>
          <el-descriptions-item label="简历名称">
            {{ currentApplication.resumeName }}
          </el-descriptions-item>
          <el-descriptions-item label="投递状态">
            <el-tag v-if="currentApplication.status === 1" type="info">已投递</el-tag>
            <el-tag v-else-if="currentApplication.status === 2" type="primary">已查看</el-tag>
            <el-tag v-else-if="currentApplication.status === 3" type="success">邀请面试</el-tag>
            <el-tag v-else-if="currentApplication.status === 4" type="danger">不合适</el-tag>
            <el-tag v-else-if="currentApplication.status === 5" type="success">已录用</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="投递时间">
            {{ formatTime(currentApplication.applyTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="查看时间">
            {{ currentApplication.viewTime ? formatTime(currentApplication.viewTime) : '未查看' }}
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="currentApplication.status === 3" class="interview-info">
          <el-divider content-position="left">面试信息</el-divider>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="面试时间">
              {{ formatTime(currentApplication.interviewTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="面试地点">
              {{ currentApplication.interviewAddress }}
            </el-descriptions-item>
            <el-descriptions-item label="面试备注">
              {{ currentApplication.interviewRemark || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div v-if="currentApplication.feedback" class="feedback-info">
          <el-divider content-position="left">企业反馈</el-divider>
          <p>{{ currentApplication.feedback }}</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const applicationList = ref<any[]>([])
const statusFilter = ref<number | undefined>(undefined)
const page = ref(1)
const size = ref(10)
const total = ref(0)

const detailVisible = ref(false)
const currentApplication = ref<any>(null)

// 加载投递记录
const handleSearch = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/seeker/applications', {
      params: {
        page: page.value,
        size: size.value,
        status: statusFilter.value
      }
    })
    
    if (response.data.code === 200) {
      applicationList.value = response.data.data.records
      total.value = response.data.data.total
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '加载失败')
  }
}

// 查看详情
const viewDetail = (application: any) => {
  currentApplication.value = application
  detailVisible.value = true
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return '-'
  const date = new Date(time)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

onMounted(() => {
  handleSearch()
})
</script>

<style scoped lang="scss">
.my-applications-page {
  padding: 20px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
  
  .interview-info,
  .feedback-info {
    margin-top: 20px;
    
    p {
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;
      line-height: 1.6;
    }
  }
}
</style>
