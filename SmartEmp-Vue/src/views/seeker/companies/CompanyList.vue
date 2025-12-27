<template>
  <div class="companies-page">
    <el-card class="filter-card">
      <div class="filter-section">
        <div class="filter-item">
          <label>行业领域:</label>
          <el-radio-group v-model="filters.industry" @change="handleSearch">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="互联网">互联网</el-radio-button>
            <el-radio-button label="金融">金融</el-radio-button>
            <el-radio-button label="教育">教育</el-radio-button>
            <el-radio-button label="制造业">制造业</el-radio-button>
            <el-radio-button label="医疗健康">医疗健康</el-radio-button>
          </el-radio-group>
        </div>
        
        <div class="filter-item">
          <label>公司规模:</label>
          <el-radio-group v-model="filters.scale" @change="handleSearch">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="0-20人">0-20人</el-radio-button>
            <el-radio-button label="20-99人">20-99人</el-radio-button>
            <el-radio-button label="100-499人">100-499人</el-radio-button>
            <el-radio-button label="500-999人">500-999人</el-radio-button>
            <el-radio-button label="1000人以上">1000人以上</el-radio-button>
          </el-radio-group>
        </div>
        
        <div class="filter-item">
          <label>所在城市:</label>
          <el-select v-model="filters.city" placeholder="选择城市" clearable @change="handleSearch">
            <el-option label="北京" value="北京" />
            <el-option label="上海" value="上海" />
            <el-option label="广州" value="广州" />
            <el-option label="深圳" value="深圳" />
            <el-option label="杭州" value="杭州" />
            <el-option label="成都" value="成都" />
          </el-select>
        </div>
      </div>
    </el-card>

    <div class="companies-list">
      <div 
        v-for="company in companiesList" 
        :key="company.id"
        class="company-item"
        @click="viewCompanyDetail(company.id)"
      >
        <div class="company-header">
          <el-avatar :size="80" :src="company.logo" class="company-logo" />
          <div class="company-basic">
            <h3 class="company-name">{{ company.companyName }}</h3>
            <div class="company-tags">
              <el-tag size="small">{{ company.industry }}</el-tag>
              <el-tag size="small" type="info">{{ company.scale }}</el-tag>
              <el-tag size="small" type="success" v-if="company.verifyStatus === 2">
                <el-icon><Select /></el-icon>
                已认证
              </el-tag>
            </div>
            <div class="company-location">
              <el-icon><Location /></el-icon>
              {{ company.city }} · {{ company.address }}
            </div>
          </div>
          <div class="company-action">
            <div class="job-count">在招 <span>{{ company.jobCount || 0 }}</span> 个职位</div>
            <el-button type="primary" @click.stop="viewJobs(company.id)">
              查看职位
            </el-button>
          </div>
        </div>
        
        <div class="company-intro" v-if="company.introduction">
          {{ company.introduction }}
        </div>
        
        <div class="hot-jobs" v-if="company.hotJobs && company.hotJobs.length">
          <div class="hot-jobs-title">热招职位:</div>
          <div class="hot-jobs-list">
            <div 
              v-for="job in company.hotJobs.slice(0, 3)" 
              :key="job.id"
              class="hot-job-item"
              @click.stop="viewJobDetail(job.id)"
            >
              <span class="job-name">{{ job.positionName }}</span>
              <span class="job-salary">{{ job.salaryRange }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <el-empty v-if="companiesList.length === 0" description="暂无公司信息" />
    </div>

    <el-pagination
      v-if="total > 0"
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :page-sizes="[12, 24, 36, 48]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @size-change="handleSearch"
      @current-change="handleSearch"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Location, Select } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()

const filters = reactive({
  industry: '',
  scale: '',
  city: ''
})

const page = ref(1)
const pageSize = ref(12)
const total = ref(0)
const companiesList = ref<any[]>([])

// 搜索公司
const handleSearch = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/seeker/companies', {
      params: {
        page: page.value,
        size: pageSize.value,
        ...filters
      }
    })
    
    if (response.data.code === 200) {
      companiesList.value = response.data.data.records
      total.value = response.data.data.total
    }
  } catch (error) {
    console.error('加载公司列表失败:', error)
  }
}

// 查看公司详情
const viewCompanyDetail = (id: number) => {
  router.push(`/seeker/companies/${id}`)
}

// 查看公司职位
const viewJobs = (companyId: number) => {
  router.push({
    path: '/seeker/jobs',
    query: { companyId }
  })
}

// 查看职位详情
const viewJobDetail = (id: number) => {
  router.push(`/seeker/jobs/${id}`)
}

onMounted(() => {
  handleSearch()
})
</script>

<style scoped lang="scss">
.companies-page {
  .filter-card {
    margin-bottom: 24px;
    
    .filter-section {
      display: flex;
      flex-direction: column;
      gap: 20px;
      
      .filter-item {
        display: flex;
        align-items: center;
        gap: 16px;
        
        label {
          font-size: 14px;
          color: #606266;
          white-space: nowrap;
          min-width: 80px;
        }
      }
    }
  }
  
  .companies-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
    
    .company-item {
      background: white;
      padding: 24px;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
      
      &:hover {
        box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
        transform: translateY(-2px);
      }
      
      .company-header {
        display: flex;
        gap: 20px;
        margin-bottom: 16px;
        
        .company-logo {
          flex-shrink: 0;
        }
        
        .company-basic {
          flex: 1;
          
          .company-name {
            font-size: 20px;
            font-weight: 600;
            color: #303133;
            margin: 0 0 12px 0;
          }
          
          .company-tags {
            display: flex;
            gap: 8px;
            margin-bottom: 8px;
          }
          
          .company-location {
            font-size: 14px;
            color: #909399;
            display: flex;
            align-items: center;
            gap: 4px;
          }
        }
        
        .company-action {
          display: flex;
          flex-direction: column;
          align-items: flex-end;
          gap: 12px;
          
          .job-count {
            font-size: 14px;
            color: #606266;
            
            span {
              color: #409eff;
              font-size: 20px;
              font-weight: bold;
              margin: 0 4px;
            }
          }
        }
      }
      
      .company-intro {
        font-size: 14px;
        color: #606266;
        line-height: 1.6;
        margin-bottom: 16px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .hot-jobs {
        padding-top: 16px;
        border-top: 1px solid #ebeef5;
        
        .hot-jobs-title {
          font-size: 14px;
          color: #909399;
          margin-bottom: 12px;
        }
        
        .hot-jobs-list {
          display: flex;
          gap: 24px;
          
          .hot-job-item {
            flex: 1;
            padding: 12px;
            background: #f5f7fa;
            border-radius: 8px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            transition: all 0.3s;
            
            &:hover {
              background: #ecf5ff;
            }
            
            .job-name {
              font-size: 14px;
              color: #303133;
            }
            
            .job-salary {
              font-size: 14px;
              color: #f56c6c;
              font-weight: 600;
            }
          }
        }
      }
    }
  }
  
  .pagination {
    margin-top: 24px;
    display: flex;
    justify-content: center;
  }
}
</style>
