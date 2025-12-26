<template>
  <div class="university-dashboard">
    <el-card class="welcome-card">
      <div class="welcome-content">
        <el-icon :size="48" color="#67C23A"><School /></el-icon>
        <div class="welcome-text">
          <h2>欢迎使用高校就业服务平台</h2>
          <p>该模块正在开发中，敬请期待...</p>
        </div>
      </div>
    </el-card>
    
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(103, 194, 58, 0.1);">
              <el-icon :size="24" color="#67C23A"><User /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">--</span>
              <span class="stat-label">学生总数</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(64, 158, 255, 0.1);">
              <el-icon :size="24" color="#409EFF"><Briefcase /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">--</span>
              <span class="stat-label">已就业</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(230, 162, 60, 0.1);">
              <el-icon :size="24" color="#E6A23C"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">--</span>
              <span class="stat-label">合作企业</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: rgba(245, 108, 108, 0.1);">
              <el-icon :size="24" color="#F56C6C"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">--%</span>
              <span class="stat-label">就业率</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { School, User, Briefcase, OfficeBuilding, TrendCharts } from '@element-plus/icons-vue'
</script>

<style scoped>
.university-dashboard {
  padding: 20px;
}

.welcome-card {
  margin-bottom: 20px;
}

.welcome-content {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
}

.welcome-text h2 {
  margin: 0 0 8px 0;
  color: #1a1a2e;
}

.welcome-text p {
  margin: 0;
  color: #909399;
}

.stats-row {
  margin-top: 20px;
}

.stat-card {
  height: 120px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
  height: 100%;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a2e;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}
</style>
