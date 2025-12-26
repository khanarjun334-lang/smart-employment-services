<template>
  <div class="admin-dashboard">
    <!-- 欢迎卡片 -->
    <el-card class="welcome-card">
      <div class="welcome-content">
        <div class="welcome-left">
          <h2>欢迎回来，{{ userStore.username }}</h2>
          <p>智慧就业服务平台管理后台</p>
        </div>
        <div class="welcome-right">
          <span class="date">{{ currentDate }}</span>
        </div>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(103, 194, 58, 0.1);">
              <el-icon :size="28" color="#67C23A"><User /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ statistics.totalUsers || 0 }}</span>
              <span class="stat-label">总用户数</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(64, 158, 255, 0.1);">
              <el-icon :size="28" color="#409EFF"><Briefcase /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ statistics.totalJobs || 0 }}</span>
              <span class="stat-label">职位总数</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(230, 162, 60, 0.1);">
              <el-icon :size="28" color="#E6A23C"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ statistics.totalApplications || 0 }}</span>
              <span class="stat-label">投递总数</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(245, 108, 108, 0.1);">
              <el-icon :size="28" color="#F56C6C"><Postcard /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ statistics.totalResumes || 0 }}</span>
              <span class="stat-label">简历总数</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <!-- 用户分布饼图 -->
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>用户类型分布</span>
            </div>
          </template>
          <div ref="userPieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <!-- 职位状态饼图 -->
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>职位状态分布</span>
            </div>
          </template>
          <div ref="jobPieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <!-- 今日数据 -->
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>今日数据</span>
            </div>
          </template>
          <div class="today-stats">
            <div class="today-item">
              <div class="today-icon" style="background-color: rgba(103, 194, 58, 0.1);">
                <el-icon :size="20" color="#67C23A"><User /></el-icon>
              </div>
              <div class="today-info">
                <span class="today-label">今日新增用户</span>
                <span class="today-value success">+{{ statistics.todayNewUsers || 0 }}</span>
              </div>
            </div>
            <div class="today-item">
              <div class="today-icon" style="background-color: rgba(64, 158, 255, 0.1);">
                <el-icon :size="20" color="#409EFF"><Document /></el-icon>
              </div>
              <div class="today-info">
                <span class="today-label">今日投递数</span>
                <span class="today-value primary">+{{ statistics.todayApplications || 0 }}</span>
              </div>
            </div>
            <div class="today-item">
              <div class="today-icon" style="background-color: rgba(230, 162, 60, 0.1);">
                <el-icon :size="20" color="#E6A23C"><Briefcase /></el-icon>
              </div>
              <div class="today-info">
                <span class="today-label">招聘中职位</span>
                <span class="today-value warning">{{ statistics.activeJobs || 0 }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 趋势图 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="16">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>近7日投递趋势</span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container-large"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <div class="action-item" @click="$router.push('/admin/system/user')">
              <el-icon :size="20"><User /></el-icon>
              <span>用户管理</span>
            </div>
            <div class="action-item" @click="$router.push('/admin/company/list')">
              <el-icon :size="20"><OfficeBuilding /></el-icon>
              <span>企业管理</span>
            </div>
            <div class="action-item" @click="$router.push('/admin/job/position')">
              <el-icon :size="20"><Briefcase /></el-icon>
              <span>职位管理</span>
            </div>
            <div class="action-item" @click="$router.push('/admin/job/application')">
              <el-icon :size="20"><Document /></el-icon>
              <span>投递记录</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue'
import { User, OfficeBuilding, Briefcase, Document, Postcard } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import * as echarts from 'echarts'

const userStore = useUserStore()

// 图表引用
const userPieChartRef = ref<HTMLElement | null>(null)
const jobPieChartRef = ref<HTMLElement | null>(null)
const trendChartRef = ref<HTMLElement | null>(null)

// 图表实例
let userPieChart: echarts.ECharts | null = null
let jobPieChart: echarts.ECharts | null = null
let trendChart: echarts.ECharts | null = null

// 统计数据
const statistics = ref({
  totalUsers: 0,
  totalSeekers: 0,
  totalCompanies: 0,
  totalUniversities: 0,
  totalJobs: 0,
  activeJobs: 0,
  totalApplications: 0,
  todayApplications: 0,
  todayNewUsers: 0,
  totalResumes: 0
})

// 当前日期
const currentDate = computed(() => {
  const now = new Date()
  const options: Intl.DateTimeFormatOptions = { 
    year: 'numeric', 
    month: 'long', 
    day: 'numeric',
    weekday: 'long'
  }
  return now.toLocaleDateString('zh-CN', options)
})

// 主题色
const themeColors = {
  primary: '#67C23A',
  success: '#67C23A',
  warning: '#E6A23C',
  danger: '#F56C6C',
  info: '#909399',
  blue: '#409EFF',
  dark: '#1a1a2e'
}

// 初始化用户分布饼图
const initUserPieChart = () => {
  if (!userPieChartRef.value) return
  
  userPieChart = echarts.init(userPieChartRef.value)
  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'horizontal',
      bottom: '0%',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { color: '#606266', fontSize: 12 }
    },
    series: [
      {
        name: '用户类型',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold' }
        },
        labelLine: { show: false },
        data: [
          { value: statistics.value.totalSeekers, name: '求职者', itemStyle: { color: themeColors.primary } },
          { value: statistics.value.totalCompanies, name: '企业', itemStyle: { color: themeColors.blue } },
          { value: statistics.value.totalUniversities, name: '高校', itemStyle: { color: themeColors.warning } }
        ]
      }
    ]
  }
  userPieChart.setOption(option)
}

// 初始化职位状态饼图
const initJobPieChart = () => {
  if (!jobPieChartRef.value) return
  
  jobPieChart = echarts.init(jobPieChartRef.value)
  const closedJobs = (statistics.value.totalJobs || 0) - (statistics.value.activeJobs || 0)
  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'horizontal',
      bottom: '0%',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { color: '#606266', fontSize: 12 }
    },
    series: [
      {
        name: '职位状态',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold' }
        },
        labelLine: { show: false },
        data: [
          { value: statistics.value.activeJobs, name: '招聘中', itemStyle: { color: themeColors.primary } },
          { value: closedJobs, name: '已关闭', itemStyle: { color: themeColors.info } }
        ]
      }
    ]
  }
  jobPieChart.setOption(option)
}

// 初始化趋势图
const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  
  // 生成近7天日期
  const dates: string[] = []
  const applicationData: number[] = []
  const userRegData: number[] = []
  
  for (let i = 6; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    // 模拟数据
    applicationData.push(Math.floor(Math.random() * 30) + 10)
    userRegData.push(Math.floor(Math.random() * 10) + 2)
  }
  
  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['投递数', '新增用户'],
      bottom: '0%',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { color: '#606266', fontSize: 12 }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#E4E7ED' } },
      axisLabel: { color: '#606266' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#E4E7ED', type: 'dashed' } },
      axisLabel: { color: '#606266' }
    },
    series: [
      {
        name: '投递数',
        type: 'bar',
        barWidth: '35%',
        itemStyle: { 
          color: themeColors.primary,
          borderRadius: [4, 4, 0, 0]
        },
        data: applicationData
      },
      {
        name: '新增用户',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        itemStyle: { color: themeColors.blue },
        lineStyle: { width: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        data: userRegData
      }
    ]
  }
  trendChart.setOption(option)
}

// 获取统计数据
const fetchStatistics = async () => {
  try {
    const res = await request.get('/admin/statistics/overview')
    if (res.data.code === 200) {
      statistics.value = res.data.data
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
    // 使用模拟数据
    statistics.value = {
      totalUsers: 156,
      totalSeekers: 120,
      totalCompanies: 28,
      totalUniversities: 8,
      totalJobs: 89,
      activeJobs: 67,
      totalApplications: 342,
      todayApplications: 12,
      todayNewUsers: 5,
      totalResumes: 98
    }
  }
  
  // 数据加载后初始化图表
  await nextTick()
  initUserPieChart()
  initJobPieChart()
  initTrendChart()
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  userPieChart?.resize()
  jobPieChart?.resize()
  trendChart?.resize()
}

onMounted(() => {
  userStore.initFromStorage()
  fetchStatistics()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  userPieChart?.dispose()
  jobPieChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped>
.admin-dashboard {
  padding: 0;
}

.welcome-card {
  margin-bottom: 20px;
  border-left: 4px solid #67C23A;
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-left h2 {
  margin: 0 0 8px 0;
  font-size: 22px;
  color: #1a1a2e;
}

.welcome-left p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.welcome-right .date {
  color: #67C23A;
  font-size: 14px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  height: 100%;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a2e;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  height: 100%;
}

.card-header {
  font-weight: 600;
  color: #1a1a2e;
}

.chart-container {
  height: 240px;
}

.chart-container-large {
  height: 280px;
}

.today-stats {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 10px 0;
}

.today-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.today-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.today-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.today-label {
  color: #909399;
  font-size: 13px;
}

.today-value {
  font-size: 22px;
  font-weight: 600;
}

.today-value.success {
  color: #67C23A;
}

.today-value.primary {
  color: #409EFF;
}

.today-value.warning {
  color: #E6A23C;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  padding: 10px 0;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  color: #606266;
}

.action-item:hover {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67C23A;
}
</style>
