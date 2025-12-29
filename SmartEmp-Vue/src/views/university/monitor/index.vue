<template>
  <div class="monitor-page">
    <!-- Tab切换 -->
    <el-card shadow="never">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="投递记录" name="applications">
          <!-- 投递记录列表 -->
          <div class="filter-bar">
            <el-select v-model="appFilter.status" placeholder="投递状态" clearable @change="loadApplications">
              <el-option label="已投递" :value="1" />
              <el-option label="已查看" :value="2" />
              <el-option label="邀请面试" :value="3" />
              <el-option label="不合适" :value="4" />
              <el-option label="已录用" :value="5" />
            </el-select>
          </div>
          
          <el-table :data="applicationList" v-loading="loading" stripe>
            <el-table-column label="学生" width="150">
              <template #default="{ row }">
                <div class="student-cell">
                  <div class="name">{{ row.realName || row.studentName }}</div>
                  <div class="no">{{ row.studentNo }} · {{ row.major }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="投递职位" min-width="180">
              <template #default="{ row }">
                <div class="job-cell">
                  <div class="title">{{ row.jobTitle }}</div>
                  <div class="company">{{ row.companyName }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="薪资" width="120">
              <template #default="{ row }">
                {{ row.salaryMin && row.salaryMax ? `${row.salaryMin/1000}-${row.salaryMax/1000}K` : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getAppStatusType(row.status)" size="small">
                  {{ getAppStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="投递时间" width="160">
              <template #default="{ row }">{{ formatTime(row.applyTime) }}</template>
            </el-table-column>
          </el-table>
          
          <div class="pagination-wrap">
            <el-pagination v-model:current-page="appPagination.page" v-model:page-size="appPagination.size"
              :total="appPagination.total" layout="total, prev, pager, next"
              @current-change="loadApplications" />
          </div>
        </el-tab-pane>

        <el-tab-pane label="面试邀约" name="interviews">
          <!-- 面试邀约列表 -->
          <div class="filter-bar">
            <el-select v-model="interviewFilter.status" placeholder="面试状态" clearable @change="loadInterviews">
              <el-option label="待确认" :value="1" />
              <el-option label="已接受" :value="2" />
              <el-option label="已拒绝" :value="3" />
              <el-option label="已完成" :value="4" />
              <el-option label="已取消" :value="5" />
            </el-select>
          </div>
          
          <el-table :data="interviewList" v-loading="loading" stripe>
            <el-table-column label="学生" width="150">
              <template #default="{ row }">
                <div class="student-cell">
                  <div class="name">{{ row.realName }}</div>
                  <div class="no">{{ row.studentNo }} · {{ row.major }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="面试职位" min-width="150">
              <template #default="{ row }">
                <div class="job-cell">
                  <div class="title">{{ row.jobTitle }}</div>
                  <div class="company">{{ row.companyName }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="面试时间" width="160">
              <template #default="{ row }">{{ formatTime(row.interviewTime) }}</template>
            </el-table-column>
            <el-table-column prop="interviewAddress" label="面试地点" min-width="150" show-overflow-tooltip />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getInterviewStatusType(row.interviewStatus)" size="small">
                  {{ getInterviewStatusName(row.interviewStatus) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination-wrap">
            <el-pagination v-model:current-page="interviewPagination.page" v-model:page-size="interviewPagination.size"
              :total="interviewPagination.total" layout="total, prev, pager, next"
              @current-change="loadInterviews" />
          </div>
        </el-tab-pane>

        <el-tab-pane label="简历情况" name="resumes">
          <!-- 简历列表 -->
          <div class="filter-bar">
            <el-input v-model="resumeFilter.keyword" placeholder="搜索姓名/学号" clearable style="width: 200px" @keyup.enter="loadResumes" />
            <el-select v-model="resumeFilter.completenessMin" placeholder="完整度" clearable @change="loadResumes">
              <el-option label="80%以上" :value="80" />
              <el-option label="50%以上" :value="50" />
              <el-option label="50%以下" :value="0" />
            </el-select>
            <el-button type="primary" @click="loadResumes">搜索</el-button>
          </div>
          
          <el-table :data="resumeList" v-loading="loading" stripe>
            <el-table-column label="学生" width="150">
              <template #default="{ row }">
                <div class="student-cell">
                  <div class="name">{{ row.realName }}</div>
                  <div class="no">{{ row.studentNo }} · {{ row.major }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="resumeName" label="简历名称" min-width="150" show-overflow-tooltip />
            <el-table-column prop="expectedPosition" label="期望职位" width="120" show-overflow-tooltip />
            <el-table-column prop="expectedCity" label="期望城市" width="100" />
            <el-table-column label="完整度" width="120">
              <template #default="{ row }">
                <el-progress :percentage="row.completeness || 0" :stroke-width="6" />
              </template>
            </el-table-column>
            <el-table-column prop="viewCount" label="被查看" width="80" />
            <el-table-column label="更新时间" width="160">
              <template #default="{ row }">{{ formatTime(row.updateTime) }}</template>
            </el-table-column>
          </el-table>
          
          <div class="pagination-wrap">
            <el-pagination v-model:current-page="resumePagination.page" v-model:page-size="resumePagination.size"
              :total="resumePagination.total" layout="total, prev, pager, next"
              @current-change="loadResumes" />
          </div>
        </el-tab-pane>

        <el-tab-pane label="就业统计" name="employment">
          <!-- 就业统计 -->
          <div class="employment-stats" v-loading="loading">
            <el-row :gutter="20" class="stat-cards">
              <el-col :span="8">
                <el-card class="stat-card">
                  <div class="stat-value">{{ employmentStats.totalStudents || 0 }}</div>
                  <div class="stat-label">学生总数</div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="stat-card">
                  <div class="stat-value success">{{ employmentStats.employedCount || 0 }}</div>
                  <div class="stat-label">已就业</div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="stat-card">
                  <div class="stat-value primary">{{ employmentStats.employmentRate || 0 }}%</div>
                  <div class="stat-label">就业率</div>
                </el-card>
              </el-col>
            </el-row>

            <el-row :gutter="20" class="chart-row">
              <el-col :span="12">
                <el-card>
                  <template #header><span>就业行业分布</span></template>
                  <div ref="industryChartRef" class="chart-container"></div>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card>
                  <template #header><span>就业城市分布</span></template>
                  <div ref="cityChartRef" class="chart-container"></div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const activeTab = ref('applications')
const loading = ref(false)

// 投递记录
const applicationList = ref<any[]>([])
const appFilter = reactive({ status: null as number | null })
const appPagination = reactive({ page: 1, size: 10, total: 0 })

// 面试邀约
const interviewList = ref<any[]>([])
const interviewFilter = reactive({ status: null as number | null })
const interviewPagination = reactive({ page: 1, size: 10, total: 0 })

// 简历
const resumeList = ref<any[]>([])
const resumeFilter = reactive({ keyword: '', completenessMin: null as number | null })
const resumePagination = reactive({ page: 1, size: 10, total: 0 })

// 就业统计
const employmentStats = ref<any>({})
const industryChartRef = ref<HTMLElement>()
const cityChartRef = ref<HTMLElement>()
let industryChart: echarts.ECharts | null = null
let cityChart: echarts.ECharts | null = null

const formatTime = (t: string) => t ? new Date(t).toLocaleString('zh-CN') : '-'

const getAppStatusName = (s: number) => ({ 1: '已投递', 2: '已查看', 3: '邀请面试', 4: '不合适', 5: '已录用' }[s] || '未知')
const getAppStatusType = (s: number) => ({ 1: 'info', 2: 'warning', 3: 'primary', 4: 'danger', 5: 'success' }[s] || '')

const getInterviewStatusName = (s: number) => ({ 1: '待确认', 2: '已接受', 3: '已拒绝', 4: '已完成', 5: '已取消' }[s] || '未知')
const getInterviewStatusType = (s: number) => ({ 1: 'warning', 2: 'success', 3: 'danger', 4: 'info', 5: 'info' }[s] || '')

const handleTabChange = (tab: string) => {
  if (tab === 'applications') loadApplications()
  else if (tab === 'interviews') loadInterviews()
  else if (tab === 'resumes') loadResumes()
  else if (tab === 'employment') loadEmploymentStats()
}

const loadApplications = async () => {
  loading.value = true
  try {
    const res = await request.get('/university/monitor/applications', {
      params: { page: appPagination.page, size: appPagination.size, status: appFilter.status }
    })
    if (res.code === 200) {
      applicationList.value = res.data.records || []
      appPagination.total = res.data.total || 0
    }
  } catch (e: any) {
    applicationList.value = []
  } finally { loading.value = false }
}

const loadInterviews = async () => {
  loading.value = true
  try {
    const res = await request.get('/university/monitor/interviews', {
      params: { page: interviewPagination.page, size: interviewPagination.size, interviewStatus: interviewFilter.status }
    })
    if (res.code === 200) {
      interviewList.value = res.data.records || []
      interviewPagination.total = res.data.total || 0
    }
  } catch (e: any) {
    interviewList.value = []
  } finally { loading.value = false }
}

const loadResumes = async () => {
  loading.value = true
  try {
    const res = await request.get('/university/monitor/resumes', {
      params: { 
        page: resumePagination.page, 
        size: resumePagination.size, 
        keyword: resumeFilter.keyword,
        completenessMin: resumeFilter.completenessMin 
      }
    })
    if (res.code === 200) {
      resumeList.value = res.data.records || []
      resumePagination.total = res.data.total || 0
    }
  } catch (e: any) {
    resumeList.value = []
  } finally { loading.value = false }
}

const loadEmploymentStats = async () => {
  loading.value = true
  try {
    const res = await request.get('/university/monitor/employment')
    if (res.code === 200) {
      employmentStats.value = res.data
      await nextTick()
      renderCharts()
    }
  } catch (e: any) {
    employmentStats.value = {}
  } finally { loading.value = false }
}

const renderCharts = () => {
  // 行业分布图
  if (industryChartRef.value) {
    industryChart = echarts.init(industryChartRef.value)
    const industryData = employmentStats.value.industryDistribution || []
    industryChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { orient: 'vertical', left: 'left', top: 'center' },
      series: [{
        type: 'pie', radius: ['40%', '70%'], center: ['60%', '50%'],
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        data: industryData.length > 0 ? industryData : [{ name: '暂无数据', value: 1 }]
      }],
      color: ['#67C23A', '#409EFF', '#E6A23C', '#F56C6C', '#909399', '#00D4AA']
    })
  }

  // 城市分布图
  if (cityChartRef.value) {
    cityChart = echarts.init(cityChartRef.value)
    const cityData = employmentStats.value.cityDistribution || []
    cityChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: cityData.map((d: any) => d.name), axisLabel: { rotate: 30 } },
      yAxis: { type: 'value' },
      series: [{
        type: 'bar',
        data: cityData.map((d: any) => d.value),
        itemStyle: { color: '#67C23A', borderRadius: [4, 4, 0, 0] },
        barWidth: '60%'
      }]
    })
  }
}

onMounted(() => {
  loadApplications()
  window.addEventListener('resize', () => {
    industryChart?.resize()
    cityChart?.resize()
  })
})

onUnmounted(() => {
  industryChart?.dispose()
  cityChart?.dispose()
})
</script>

<style scoped lang="scss">
.monitor-page {
  .filter-bar {
    display: flex; gap: 12px; margin-bottom: 16px;
  }
  .pagination-wrap {
    display: flex; justify-content: flex-end; margin-top: 16px;
  }
  .student-cell {
    .name { font-weight: 500; color: #303133; }
    .no { font-size: 12px; color: #909399; }
  }
  .job-cell {
    .title { font-weight: 500; color: #303133; }
    .company { font-size: 12px; color: #909399; }
  }
  
  .employment-stats {
    .stat-cards { margin-bottom: 20px; }
    .stat-card {
      text-align: center; padding: 20px;
      .stat-value { font-size: 36px; font-weight: 600; color: #303133;
        &.success { color: #67C23A; }
        &.primary { color: #409EFF; }
      }
      .stat-label { font-size: 14px; color: #909399; margin-top: 8px; }
    }
    .chart-row { margin-top: 20px; }
    .chart-container { height: 300px; }
  }
}
</style>
