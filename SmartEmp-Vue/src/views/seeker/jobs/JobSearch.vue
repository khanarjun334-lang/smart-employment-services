<template>
  <div class="job-search-page">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入职位名称或公司名称"
            clearable
            style="width: 300px"
          />
        </el-form-item>
        <el-form-item label="城市">
          <el-select v-model="searchForm.city" placeholder="请选择城市" clearable>
            <el-option label="北京" value="北京" />
            <el-option label="上海" value="上海" />
            <el-option label="广州" value="广州" />
            <el-option label="深圳" value="深圳" />
            <el-option label="杭州" value="杭州" />
            <el-option label="成都" value="成都" />
          </el-select>
        </el-form-item>
        <el-form-item label="学历">
          <el-select v-model="searchForm.education" placeholder="请选择学历" clearable>
            <el-option label="不限" value="" />
            <el-option label="大专" value="大专" />
            <el-option label="本科" value="本科" />
            <el-option label="硕士" value="硕士" />
            <el-option label="博士" value="博士" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-select v-model="searchForm.sortField" placeholder="排序方式">
            <el-option label="最新发布" value="publishTime" />
            <el-option label="浏览最多" value="viewCount" />
            <el-option label="投递最多" value="applyCount" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 职位列表 -->
    <div class="job-list">
      <el-card 
        v-for="job in jobList" 
        :key="job.id" 
        class="job-card"
        shadow="hover"
        @click="viewJobDetail(job.id)"
      >
        <div class="job-header">
          <div class="job-info">
            <h3 class="job-title">{{ job.positionName }}</h3>
            <div class="job-salary">{{ job.salaryRange }}</div>
          </div>
          <el-image 
            :src="job.companyLogo || '/default-company.png'" 
            class="company-logo"
            fit="cover"
          />
        </div>
        
        <div class="company-name">{{ job.companyName }}</div>
        
        <div class="job-tags">
          <el-tag v-if="job.education" size="small">{{ job.education }}</el-tag>
          <el-tag v-if="job.workYears" size="small" type="info">{{ job.workYears }}</el-tag>
          <el-tag v-if="job.city" size="small" type="success">{{ job.city }}</el-tag>
          <el-tag v-if="job.positionType === 1" size="small" type="warning">全职</el-tag>
          <el-tag v-if="job.positionType === 2" size="small" type="warning">兼职</el-tag>
          <el-tag v-if="job.positionType === 3" size="small" type="warning">实习</el-tag>
        </div>
        
        <div class="job-desc">{{ job.jobDescription }}</div>
        
        <div class="job-footer">
          <span class="view-count">浏览 {{ job.viewCount }}</span>
          <span class="apply-count">投递 {{ job.applicationCount }}</span>
          <el-button 
            type="primary" 
            size="small"
            @click.stop="handleApply(job)"
          >
            立即投递
          </el-button>
        </div>
      </el-card>
      
      <!-- 空状态 -->
      <el-empty v-if="jobList.length === 0" description="暂无职位" />
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="searchForm.page"
        v-model:page-size="searchForm.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSearch"
        @current-change="handleSearch"
      />
    </div>

    <!-- 职位详情对话框 -->
    <el-dialog v-model="detailVisible" title="职位详情" width="800px">
      <div v-if="currentJob" class="job-detail">
        <h2>{{ currentJob.positionName }}</h2>
        <div class="detail-salary">{{ currentJob.salaryRange }}</div>
        
        <el-divider />
        
        <div class="detail-section">
          <h3>公司信息</h3>
          <p><strong>公司名称:</strong> {{ currentJob.companyName }}</p>
          <p><strong>工作地点:</strong> {{ currentJob.city }} {{ currentJob.workAddress }}</p>
        </div>
        
        <div class="detail-section">
          <h3>职位要求</h3>
          <p><strong>学历:</strong> {{ currentJob.education }}</p>
          <p><strong>经验:</strong> {{ currentJob.workYears }}</p>
          <p><strong>招聘人数:</strong> {{ currentJob.recruiterCount }}人</p>
        </div>
        
        <div class="detail-section">
          <h3>职位描述</h3>
          <div v-html="currentJob.jobDescription"></div>
        </div>
        
        <div class="detail-section">
          <h3>任职要求</h3>
          <div v-html="currentJob.jobRequirements"></div>
        </div>
        
        <div class="detail-section" v-if="currentJob.welfare">
          <h3>福利待遇</h3>
          <p>{{ currentJob.welfare }}</p>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleApply(currentJob)">立即投递</el-button>
      </template>
    </el-dialog>

    <!-- 投递简历对话框 -->
    <el-dialog v-model="applyVisible" title="投递简历" width="500px">
      <el-form :model="applyForm" label-width="100px">
        <el-form-item label="选择简历">
          <el-select v-model="applyForm.resumeId" placeholder="请选择简历">
            <el-option
              v-for="resume in resumeList"
              :key="resume.id"
              :label="resume.resumeName"
              :value="resume.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="applyVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApply">确认投递</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import axios from 'axios'

// 搜索表单
const searchForm = reactive({
  page: 1,
  size: 10,
  keyword: '',
  city: '',
  education: '',
  sortField: 'publishTime',
  sortOrder: 'desc'
})

// 职位列表
const jobList = ref<any[]>([])
const total = ref(0)

// 职位详情
const detailVisible = ref(false)
const currentJob = ref<any>(null)

// 投递相关
const applyVisible = ref(false)
const applyForm = reactive({
  jobId: 0,
  resumeId: 0
})
const resumeList = ref<any[]>([])

// 搜索职位
const handleSearch = async () => {
  try {
    const response = await axios.get('http://localhost:8090/api/seeker/jobs', {
      params: searchForm
    })
    
    if (response.data.code === 200) {
      jobList.value = response.data.data.records
      total.value = response.data.data.total
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '搜索失败')
  }
}

// 重置搜索
const handleReset = () => {
  Object.assign(searchForm, {
    page: 1,
    size: 10,
    keyword: '',
    city: '',
    education: '',
    sortField: 'publishTime',
    sortOrder: 'desc'
  })
  handleSearch()
}

// 查看职位详情
const viewJobDetail = async (id: number) => {
  try {
    const response = await axios.get(`http://localhost:8090/api/seeker/jobs/${id}`)
    
    if (response.data.code === 200) {
      currentJob.value = response.data.data
      detailVisible.value = true
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '获取详情失败')
  }
}

// 准备投递
const handleApply = async (job: any) => {
  applyForm.jobId = job.id
  
  // 加载简历列表
  try {
    const response = await axios.get('http://localhost:8090/api/seeker/resumes', {
      params: { page: 1, size: 100 }
    })
    
    if (response.data.code === 200) {
      resumeList.value = response.data.data.records
      
      if (resumeList.value.length === 0) {
        ElMessageBox.confirm('您还没有简历,是否前往创建?', '提示', {
          confirmButtonText: '去创建',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          // TODO: 跳转到简历创建页面
        })
        return
      }
      
      // 如果有默认简历,自动选中
      const defaultResume = resumeList.value.find(r => r.isDefault === 1)
      if (defaultResume) {
        applyForm.resumeId = defaultResume.id
      }
      
      applyVisible.value = true
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '加载简历失败')
  }
}

// 提交投递
const submitApply = async () => {
  if (!applyForm.resumeId) {
    ElMessage.warning('请选择简历')
    return
  }
  
  try {
    const response = await axios.post('http://localhost:8090/api/seeker/applications', applyForm)
    
    if (response.data.code === 200) {
      ElMessage.success('投递成功')
      applyVisible.value = false
      detailVisible.value = false
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '投递失败')
  }
}

onMounted(() => {
  handleSearch()
})
</script>

<style scoped lang="scss">
.job-search-page {
  padding: 20px;
  
  .search-card {
    margin-bottom: 20px;
  }
  
  .job-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
    gap: 16px;
    margin-bottom: 20px;
    
    .job-card {
      cursor: pointer;
      transition: transform 0.2s;
      
      &:hover {
        transform: translateY(-4px);
      }
      
      .job-header {
        display: flex;
        justify-content: space-between;
        margin-bottom: 12px;
        
        .job-info {
          flex: 1;
          
          .job-title {
            font-size: 18px;
            font-weight: bold;
            margin: 0 0 8px 0;
            color: #303133;
          }
          
          .job-salary {
            font-size: 16px;
            color: #f56c6c;
            font-weight: bold;
          }
        }
        
        .company-logo {
          width: 60px;
          height: 60px;
          border-radius: 4px;
        }
      }
      
      .company-name {
        font-size: 14px;
        color: #606266;
        margin-bottom: 8px;
      }
      
      .job-tags {
        display: flex;
        gap: 8px;
        margin-bottom: 12px;
        flex-wrap: wrap;
      }
      
      .job-desc {
        font-size: 14px;
        color: #909399;
        margin-bottom: 12px;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }
      
      .job-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-top: 12px;
        border-top: 1px solid #ebeef5;
        
        span {
          font-size: 12px;
          color: #909399;
          margin-right: 16px;
        }
      }
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
  }
  
  .job-detail {
    .detail-salary {
      font-size: 20px;
      color: #f56c6c;
      font-weight: bold;
      margin-bottom: 16px;
    }
    
    .detail-section {
      margin-bottom: 24px;
      
      h3 {
        font-size: 16px;
        margin-bottom: 12px;
        color: #303133;
      }
      
      p {
        margin: 8px 0;
        line-height: 1.6;
      }
    }
  }
}
</style>
