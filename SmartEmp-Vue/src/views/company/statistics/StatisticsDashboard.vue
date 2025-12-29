<template>
  <div class="statistics-page">
    <!-- Toast 提示 -->
    <transition name="toast">
      <div v-if="toast.show" class="toast-message" :class="toast.type">
        <span class="toast-icon">{{ toast.type === 'success' ? '✓' : toast.type === 'error' ? '✕' : '!' }}</span>
        {{ toast.message }}
      </div>
    </transition>

    <!-- 企业未认证提示 -->
    <div v-if="!isVerified" class="unverified-notice">
      <div class="notice-icon">🏢</div>
      <div class="notice-content">
        <h3>企业未认证</h3>
        <p>您的企业信息尚未完成认证，请先完成企业认证后再查看数据分析。</p>
        <button class="verify-btn" @click="goToVerify">去认证</button>
      </div>
    </div>

    <!-- 已认证企业显示数据 -->
    <template v-else>

    <!-- 数据概览卡片 -->
    <div class="stats-overview">
      <div class="stat-card">
        <div class="stat-icon jobs">📋</div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.totalJobs || 0 }}</div>
          <div class="stat-label">发布职位数</div>
          <div class="stat-sub">
            <span class="active">招聘中 {{ statistics.activeJobs || 0 }}</span>
            <span class="closed">已关闭 {{ statistics.closedJobs || 0 }}</span>
          </div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon resumes">📄</div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.totalApplications || 0 }}</div>
          <div class="stat-label">收到简历数</div>
          <div class="stat-sub">
            <span class="today">今日 +{{ statistics.todayApplications || 0 }}</span>
            <span class="week">本周 +{{ statistics.weekApplications || 0 }}</span>
          </div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon interviews">📅</div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.pendingApplications || 0 }}</div>
          <div class="stat-label">待处理简历</div>
          <div class="stat-sub">
            <span class="passed">已通过 {{ statistics.passedApplications || 0 }}</span>
          </div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon hired">🎉</div>
        <div class="stat-info">
          <div class="stat-value">{{ statistics.rejectedApplications || 0 }}</div>
          <div class="stat-label">已拒绝</div>
          <div class="stat-sub">
            <span class="month">本月 +{{ statistics.monthApplications || 0 }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-container">
      <!-- 投递趋势折线图 -->
      <div class="chart-card">
        <div class="chart-header">
          <h3>📈 投递趋势</h3>
          <div class="chart-actions">
            <button 
              v-for="range in trendRanges" 
              :key="range.value"
              class="range-btn"
              :class="{ active: selectedRange === range.value }"
              @click="changeTrendRange(range.value)"
            >
              {{ range.label }}
            </button>
          </div>
        </div>
        <div class="chart-body">
          <v-chart v-if="trendData.length > 0" class="chart" :option="trendChartOption" autoresize />
          <div v-else class="chart-empty">
            <span class="empty-icon">📊</span>
            <p>暂无投递数据</p>
          </div>
        </div>
      </div>

      <!-- 职位数据对比柱状图 -->
      <div class="chart-card">
        <div class="chart-header">
          <h3>📊 职位数据对比</h3>
        </div>
        <div class="chart-body">
          <v-chart v-if="positionStats.length > 0" class="chart" :option="positionChartOption" autoresize />
          <div v-else class="chart-empty">
            <span class="empty-icon">📋</span>
            <p>暂无职位数据</p>
          </div>
        </div>
      </div>

      <!-- 简历状态分布饼图 -->
      <div class="chart-card">
        <div class="chart-header">
          <h3>🥧 简历状态分布</h3>
        </div>
        <div class="chart-body">
          <v-chart v-if="statusDistribution.length > 0" class="chart" :option="statusChartOption" autoresize />
          <div v-else class="chart-empty">
            <span class="empty-icon">📄</span>
            <p>暂无简历数据</p>
          </div>
        </div>
      </div>
    </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import {
  getStatisticsOverview,
  getApplicationTrend,
  getPositionStats,
  getStatusDistribution,
  type CompanyStatistics,
  type TrendData,
  type PositionStat,
  type StatusDistribution
} from '@/api/company/statistics'

const router = useRouter()

// 注册 ECharts 组件
use([
  CanvasRenderer,
  LineChart,
  BarChart,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
])

// Toast 提示
const toast = reactive({
  show: false,
  message: '',
  type: 'success' as 'success' | 'error' | 'warning'
})

const showToast = (message: string, type: 'success' | 'error' | 'warning' = 'success') => {
  toast.message = message
  toast.type = type
  toast.show = true
  setTimeout(() => { toast.show = false }, 2500)
}

// 企业认证状态
const isVerified = ref(true)

// 统计数据
const statistics = reactive<CompanyStatistics>({
  totalJobs: 0,
  activeJobs: 0,
  closedJobs: 0,
  totalApplications: 0,
  pendingApplications: 0,
  passedApplications: 0,
  rejectedApplications: 0,
  todayApplications: 0,
  weekApplications: 0,
  monthApplications: 0
})

// 图表数据
const trendData = ref<TrendData[]>([])
const positionStats = ref<PositionStat[]>([])
const statusDistribution = ref<StatusDistribution[]>([])

// 趋势范围选择
const trendRanges = [
  { label: '7天', value: 7 },
  { label: '15天', value: 15 },
  { label: '30天', value: 30 }
]
const selectedRange = ref(7)

const loading = ref(false)

// 投递趋势图表配置
const trendChartOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    backgroundColor: 'rgba(255, 255, 255, 0.95)',
    borderColor: '#e0e0e0',
    borderWidth: 1,
    textStyle: { color: '#333' },
    formatter: (params: any) => {
      const data = params[0]
      return `<div style="padding: 8px;">
        <div style="font-weight: 500; margin-bottom: 4px;">${data.name}</div>
        <div style="color: #67c23a;">投递数: ${data.value}</div>
      </div>`
    }
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    top: '10%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: trendData.value.map(item => item.date),
    axisLine: { lineStyle: { color: '#e0e0e0' } },
    axisLabel: { color: '#909399', fontSize: 12 }
  },
  yAxis: {
    type: 'value',
    axisLine: { show: false },
    axisTick: { show: false },
    splitLine: { lineStyle: { color: '#f0f0f0', type: 'dashed' } },
    axisLabel: { color: '#909399', fontSize: 12 }
  },
  series: [{
    name: '投递数',
    type: 'line',
    smooth: true,
    symbol: 'circle',
    symbolSize: 8,
    lineStyle: { color: '#67c23a', width: 3 },
    itemStyle: { color: '#67c23a', borderWidth: 2, borderColor: '#fff' },
    areaStyle: {
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
          { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
        ]
      }
    },
    data: trendData.value.map(item => item.count)
  }]
}))

// 职位数据对比柱状图配置
const positionChartOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' },
    backgroundColor: 'rgba(255, 255, 255, 0.95)',
    borderColor: '#e0e0e0',
    borderWidth: 1,
    textStyle: { color: '#333' }
  },
  legend: {
    data: ['浏览量', '投递量'],
    bottom: 0,
    textStyle: { color: '#909399' }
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
    data: positionStats.value.map(item => 
      item.title.length > 8 ? item.title.substring(0, 8) + '...' : item.title
    ),
    axisLine: { lineStyle: { color: '#e0e0e0' } },
    axisLabel: { 
      color: '#909399', 
      fontSize: 12,
      rotate: positionStats.value.length > 5 ? 30 : 0
    }
  },
  yAxis: {
    type: 'value',
    axisLine: { show: false },
    axisTick: { show: false },
    splitLine: { lineStyle: { color: '#f0f0f0', type: 'dashed' } },
    axisLabel: { color: '#909399', fontSize: 12 }
  },
  series: [
    {
      name: '浏览量',
      type: 'bar',
      barWidth: '35%',
      itemStyle: { 
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: '#409eff' },
            { offset: 1, color: '#79bbff' }
          ]
        },
        borderRadius: [4, 4, 0, 0]
      },
      data: positionStats.value.map(item => item.viewCount)
    },
    {
      name: '投递量',
      type: 'bar',
      barWidth: '35%',
      itemStyle: { 
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: '#67c23a' },
            { offset: 1, color: '#95d475' }
          ]
        },
        borderRadius: [4, 4, 0, 0]
      },
      data: positionStats.value.map(item => item.applyCount)
    }
  ]
}))

// 简历状态分布饼图配置
const statusChartOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: 'rgba(255, 255, 255, 0.95)',
    borderColor: '#e0e0e0',
    borderWidth: 1,
    textStyle: { color: '#333' },
    formatter: (params: any) => {
      return `<div style="padding: 8px;">
        <div style="font-weight: 500; margin-bottom: 4px;">${params.name}</div>
        <div>数量: ${params.value}</div>
        <div>占比: ${params.percent}%</div>
      </div>`
    }
  },
  legend: {
    orient: 'vertical',
    right: '5%',
    top: 'center',
    textStyle: { color: '#606266' }
  },
  series: [{
    name: '简历状态',
    type: 'pie',
    radius: ['45%', '70%'],
    center: ['35%', '50%'],
    avoidLabelOverlap: false,
    itemStyle: {
      borderRadius: 8,
      borderColor: '#fff',
      borderWidth: 2
    },
    label: {
      show: false,
      position: 'center'
    },
    emphasis: {
      label: {
        show: true,
        fontSize: 16,
        fontWeight: 'bold'
      }
    },
    labelLine: { show: false },
    data: statusDistribution.value.map((item, index) => ({
      value: item.count,
      name: item.statusName,
      itemStyle: {
        color: getStatusColor(index)
      }
    }))
  }]
}))

// 获取状态颜色
const getStatusColor = (index: number) => {
  const colors = ['#67c23a', '#409eff', '#e6a23c', '#f56c6c', '#909399']
  return colors[index % colors.length]
}

// 加载统计概览
const loadStatistics = async () => {
  try {
    const res = await getStatisticsOverview()
    if (res.code === 200 && res.data) {
      Object.assign(statistics, res.data)
      isVerified.value = true
    } else if (res.message && res.message.includes('企业信息不存在')) {
      // 企业未认证
      isVerified.value = false
    }
  } catch (error: any) {
    // 检查是否是企业未认证的错误
    const errorMsg = error?.response?.data?.message || error?.message || ''
    if (errorMsg.includes('企业信息不存在') || errorMsg.includes('未认证')) {
      isVerified.value = false
    } else {
      console.error('加载统计数据失败', error)
    }
  }
}

// 跳转到企业认证页面
const goToVerify = () => {
  router.push('/company/verify')
}

// 加载投递趋势 - 使用真实API数据
const loadTrendData = async () => {
  try {
    const res = await getApplicationTrend(selectedRange.value)
    if (res.code === 200 && res.data) {
      trendData.value = res.data
    } else {
      trendData.value = []
    }
  } catch (error) {
    console.error('加载投递趋势失败', error)
    trendData.value = []
  }
}

// 加载职位统计 - 使用真实API数据
const loadPositionStats = async () => {
  try {
    const res = await getPositionStats()
    if (res.code === 200 && res.data) {
      positionStats.value = res.data
    } else {
      positionStats.value = []
    }
  } catch (error) {
    console.error('加载职位统计失败', error)
    positionStats.value = []
  }
}

// 加载状态分布 - 使用真实API数据
const loadStatusDistribution = async () => {
  try {
    const res = await getStatusDistribution()
    if (res.code === 200 && res.data) {
      statusDistribution.value = res.data
    } else {
      statusDistribution.value = []
    }
  } catch (error) {
    console.error('加载状态分布失败', error)
    statusDistribution.value = []
  }
}

// 切换趋势范围
const changeTrendRange = async (range: number) => {
  selectedRange.value = range
  await loadTrendData()
}

// 加载所有数据
const loadAllData = async () => {
  loading.value = true
  try {
    // 加载真实的统计概览数据
    await loadStatistics()
    // 只有企业已认证才加载图表数据
    if (isVerified.value) {
      // 并行加载所有图表数据
      await Promise.all([
        loadTrendData(),
        loadPositionStats(),
        loadStatusDistribution()
      ])
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadAllData()
})
</script>


<style scoped lang="scss">
.statistics-page {
  padding: 20px;
  min-height: 100vh;
  background: #f5f7fa;
}

// 企业未认证提示样式
.unverified-notice {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  background: #fff;
  border-radius: 16px;
  padding: 60px 40px;
  text-align: center;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  
  .notice-icon {
    font-size: 80px;
    margin-bottom: 24px;
    opacity: 0.8;
  }
  
  .notice-content {
    h3 {
      margin: 0 0 12px 0;
      font-size: 24px;
      font-weight: 600;
      color: #1a1a2e;
    }
    
    p {
      margin: 0 0 24px 0;
      font-size: 15px;
      color: #909399;
      line-height: 1.6;
      max-width: 400px;
    }
    
    .verify-btn {
      padding: 12px 40px;
      background: linear-gradient(135deg, #67c23a, #4a9c2d);
      color: #fff;
      border: none;
      border-radius: 8px;
      font-size: 15px;
      font-weight: 500;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 6px 20px rgba(103, 194, 58, 0.4);
      }
    }
  }
}

// Toast 提示样式
.toast-message {
  position: fixed;
  top: 80px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
  z-index: 9999;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  
  &.success {
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    color: #fff;
  }
  
  &.error {
    background: linear-gradient(135deg, #f56c6c, #dd4a4a);
    color: #fff;
  }
  
  &.warning {
    background: linear-gradient(135deg, #e6a23c, #d48806);
    color: #fff;
  }
  
  .toast-icon {
    width: 20px;
    height: 20px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.3);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
  }
}

.toast-enter-active, .toast-leave-active {
  transition: all 0.3s ease;
}

.toast-enter-from, .toast-leave-to {
  opacity: 0;
  transform: translateX(-50%) translateY(-20px);
}

// 数据概览卡片
.stats-overview {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: flex-start;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  flex-shrink: 0;
  
  &.jobs {
    background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
  }
  
  &.resumes {
    background: linear-gradient(135deg, #e3f2fd, #bbdefb);
  }
  
  &.interviews {
    background: linear-gradient(135deg, #fff3e0, #ffe0b2);
  }
  
  &.hired {
    background: linear-gradient(135deg, #fce4ec, #f8bbd9);
  }
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-sub {
  display: flex;
  gap: 12px;
  margin-top: 8px;
  font-size: 12px;
  
  span {
    padding: 2px 8px;
    border-radius: 10px;
    
    &.active {
      background: #f0f9eb;
      color: #67c23a;
    }
    
    &.closed {
      background: #f4f4f5;
      color: #909399;
    }
    
    &.today {
      background: #fdf6ec;
      color: #e6a23c;
    }
    
    &.week {
      background: #ecf5ff;
      color: #409eff;
    }
    
    &.passed {
      background: #f0f9eb;
      color: #67c23a;
    }
    
    &.month {
      background: #fef0f0;
      color: #f56c6c;
    }
  }
}

// 图表区域
.charts-container {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.chart-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  
  &:first-child {
    grid-column: span 2;
  }
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  
  h3 {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
    color: #1a1a2e;
  }
}

.chart-actions {
  display: flex;
  gap: 8px;
}

.range-btn {
  padding: 6px 14px;
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
  font-size: 13px;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.2s;
  
  &:hover {
    border-color: #67c23a;
    color: #67c23a;
  }
  
  &.active {
    background: linear-gradient(135deg, #67c23a, #4a9c2d);
    border-color: transparent;
    color: #fff;
  }
}

.chart-body {
  padding: 20px;
  min-height: 300px;
}

.chart {
  width: 100%;
  height: 300px;
}

.chart-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  color: #909399;
  
  .empty-icon {
    font-size: 48px;
    margin-bottom: 12px;
    opacity: 0.5;
  }
  
  p {
    margin: 0;
    font-size: 14px;
  }
}

// 响应式布局
@media (max-width: 1200px) {
  .stats-overview {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .charts-container {
    grid-template-columns: 1fr;
    
    .chart-card:first-child {
      grid-column: span 1;
    }
  }
}

@media (max-width: 768px) {
  .stats-overview {
    grid-template-columns: 1fr;
  }
  
  .stat-card {
    padding: 16px;
  }
  
  .stat-value {
    font-size: 24px;
  }
  
  .chart-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>
