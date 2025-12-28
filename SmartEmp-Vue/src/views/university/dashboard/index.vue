<template>
  <div class="university-dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(103, 194, 58, 0.1);">
              <el-icon :size="28" color="#67C23A"><User /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.totalStudents || 0 }}</span>
              <span class="stat-label">学生总数</span>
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
              <span class="stat-value">{{ stats.applicationCount || 0 }}</span>
              <span class="stat-label">投递总数</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(230, 162, 60, 0.1);">
              <el-icon :size="28" color="#E6A23C"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.interviewCount || 0 }}</span>
              <span class="stat-label">面试邀约</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(245, 108, 108, 0.1);">
              <el-icon :size="28" color="#F56C6C"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.employmentRate || 0 }}%</span>
              <span class="stat-label">就业率</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card" shadow="hover">
          <template #header><span class="card-title">就业行业分布</span></template>
          <div ref="industryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card" shadow="hover">
          <template #header><span class="card-title">就业城市分布</span></template>
          <div ref="cityChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <el-card class="quick-entry" shadow="hover">
      <template #header><span class="card-title">快捷操作</span></template>
      <div class="entry-grid">
        <div class="entry-item" @click="$router.push('/university/students')">
          <el-icon :size="32" color="#67C23A"><User /></el-icon>
          <span>学生管理</span>
        </div>
        <div class="entry-item" @click="$router.push('/university/monitor')">
          <el-icon :size="32" color="#409EFF"><DataAnalysis /></el-icon>
          <span>求职监控</span>
        </div>
        <div class="entry-item" @click="$router.push('/university/cooperation')">
          <el-icon :size="32" color="#E6A23C"><OfficeBuilding /></el-icon>
          <span>校企合作</span>
        </div>
        <div class="entry-item" @click="$router.push('/university/profile')">
          <el-icon :size="32" color="#909399"><Setting /></el-icon>
          <span>高校信息</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { User, Briefcase, Calendar, TrendCharts, DataAnalysis, OfficeBuilding, Setting } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const stats = ref<any>({})
const industryChartRef = ref<HTMLElement>()
const cityChartRef = ref<HTMLElement>()
let industryChart: echarts.ECharts | null = null
let cityChart: echarts.ECharts | null = null

const loadStats = async () => {
  try {
    const res = await request.get('/university/dashboard/stats')
    if (res.code === 200) stats.value = res.data
  } catch (e: any) {
    console.error('加载统计数据失败', e)
  }
}

const loadIndustryChart = async () => {
  try {
    const res = await request.get('/university/dashboard/industry-stats')
    if (res.code === 200 && industryChartRef.value) {
      industryChart = echarts.init(industryChartRef.value)
      const data = res.data || []
      industryChart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { orient: 'vertical', left: 'left', top: 'center' },
        series: [{ type: 'pie', radius: ['40%', '70%'], center: ['60%', '50%'],
          itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
          label: { show: false }, emphasis: { label: { show: true, fontSize: 14 } },
          data: data.length > 0 ? data : [{ name: '暂无数据', value: 1 }]
        }],
        color: ['#67C23A', '#409EFF', '#E6A23C', '#F56C6C', '#909399', '#00D4AA']
      })
    }
  } catch (e: any) {
    if (industryChartRef.value) {
      industryChart = echarts.init(industryChartRef.value)
      industryChart.setOption({
        tooltip: { trigger: 'item' },
        series: [{ type: 'pie', radius: ['40%', '70%'], center: ['60%', '50%'],
          data: [{ name: '暂无数据', value: 1 }] }],
        color: ['#909399']
      })
    }
  }
}

const loadCityChart = async () => {
  try {
    const res = await request.get('/university/dashboard/city-stats')
    if (res.code === 200 && cityChartRef.value) {
      cityChart = echarts.init(cityChartRef.value)
      const data = res.data || []
      cityChart.setOption({
        tooltip: { trigger: 'axis' }, grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: data.map((d: any) => d.name), axisLabel: { rotate: 30 } },
        yAxis: { type: 'value' },
        series: [{ type: 'bar', data: data.map((d: any) => d.value),
          itemStyle: { color: '#67C23A', borderRadius: [4, 4, 0, 0] }, barWidth: '60%' }]
      })
    }
  } catch (e: any) {
    if (cityChartRef.value) {
      cityChart = echarts.init(cityChartRef.value)
      cityChart.setOption({
        tooltip: { trigger: 'axis' }, grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', data: [] },
        yAxis: { type: 'value' },
        series: [{ type: 'bar', data: [] }]
      })
    }
  }
}

onMounted(() => {
  loadStats(); loadIndustryChart(); loadCityChart()
  window.addEventListener('resize', () => { industryChart?.resize(); cityChart?.resize() })
})
onUnmounted(() => { industryChart?.dispose(); cityChart?.dispose() })
</script>

<style scoped lang="scss">
.university-dashboard {
  .stats-row { margin-bottom: 20px; }
  .stat-card { height: 120px; }
  .stat-content { display: flex; align-items: center; gap: 16px; height: 100%; }
  .stat-icon { width: 60px; height: 60px; border-radius: 12px; display: flex; align-items: center; justify-content: center; }
  .stat-info { display: flex; flex-direction: column; }
  .stat-value { font-size: 32px; font-weight: 600; color: #1a1a2e; }
  .stat-label { font-size: 14px; color: #909399; margin-top: 4px; }
  .chart-row { margin-bottom: 20px; }
  .chart-card { height: 350px; }
  .chart-container { height: 280px; }
  .card-title { font-size: 16px; font-weight: 600; color: #1a1a2e; }
  .quick-entry { .entry-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
    .entry-item { display: flex; flex-direction: column; align-items: center; gap: 12px; padding: 24px;
      background: #f5f7fa; border-radius: 12px; cursor: pointer; transition: all 0.3s;
      &:hover { background: rgba(103, 194, 58, 0.1); transform: translateY(-4px); }
      span { font-size: 14px; color: #606266; } } }
}
</style>
