<template>
  <div class="resume-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="page-title">我的简历</h2>
        <p class="page-desc">管理您的简历，让HR更快找到您</p>
      </div>
      <el-button type="primary" class="create-btn" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        创建简历
      </el-button>
    </div>

    <!-- 简历列表 -->
    <div class="resume-list">
      <div 
        v-for="resume in resumeList" 
        :key="resume.id"
        class="resume-card"
      >
        <div class="card-header">
          <div class="resume-title">
            <el-icon class="resume-icon"><Document /></el-icon>
            <span>{{ resume.resumeName }}</span>
            <el-tag v-if="resume.isDefault === 1" type="success" size="small" class="default-tag">
              默认
            </el-tag>
          </div>
          <div class="resume-status">
            <span class="completeness">
              完整度 {{ resume.completeness || 0 }}%
            </span>
            <el-progress 
              :percentage="resume.completeness || 0" 
              :stroke-width="6"
              :show-text="false"
              color="#67C23A"
              style="width: 80px;"
            />
          </div>
        </div>
        
        <div class="card-stats">
          <div class="stat-item">
            <el-icon><View /></el-icon>
            <span class="stat-label">浏览</span>
            <span class="stat-value">{{ resume.viewCount || 0 }}</span>
          </div>
          <div class="stat-item">
            <el-icon><Download /></el-icon>
            <span class="stat-label">下载</span>
            <span class="stat-value">{{ resume.downloadCount || 0 }}</span>
          </div>
          <div class="stat-item">
            <el-icon><Clock /></el-icon>
            <span class="stat-label">更新</span>
            <span class="stat-value">{{ formatTime(resume.updateTime) }}</span>
          </div>
        </div>
        
        <div class="card-actions">
          <el-button type="primary" @click="handleEdit(resume)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button 
            v-if="resume.isDefault !== 1" 
            @click="handleSetDefault(resume.id)"
          >
            <el-icon><Star /></el-icon>
            设为默认
          </el-button>
          <el-button 
            type="danger" 
            plain
            @click="handleDelete(resume.id)"
          >
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-if="resumeList.length === 0" class="empty-state">
        <el-icon class="empty-icon"><DocumentAdd /></el-icon>
        <p class="empty-text">暂无简历</p>
        <p class="empty-hint">创建一份简历，开启您的求职之旅</p>
        <el-button type="primary" class="create-btn" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          创建简历
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Document, View, Download, Clock, Edit, Star, Delete, DocumentAdd 
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const resumeList = ref<any[]>([])

// 加载简历列表
const loadResumeList = async () => {
  try {
    const response = await request.get('/seeker/resumes', {
      params: { page: 1, size: 100 }
    })
    
    if (response.code === 200) {
      resumeList.value = response.data?.records || []
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '加载失败')
  }
}

// 创建简历 - 跳转到新页面
const handleCreate = () => {
  router.push('/seeker/resume/edit/new')
}

// 编辑简历 - 跳转到编辑页面
const handleEdit = (resume: any) => {
  router.push(`/seeker/resume/edit/${resume.id}`)
}

// 设为默认
const handleSetDefault = async (id: number) => {
  try {
    const response = await request.put(`/seeker/resumes/${id}/default`)
    
    if (response.code === 200) {
      ElMessage.success('设置成功')
      loadResumeList()
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '设置失败')
  }
}

// 删除简历
const handleDelete = (id: number) => {
  ElMessageBox.confirm('确定要删除这份简历吗？删除后无法恢复', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.delete(`/seeker/resumes/${id}`)
      
      if (response.code === 200) {
        ElMessage.success('删除成功')
        loadResumeList()
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  })
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return '-'
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString()
}

onMounted(() => {
  loadResumeList()
})
</script>

<style scoped lang="scss">
.resume-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  
  // 页面头部
  .page-header {
    background: #1a1a2e;
    padding: 40px;
    border-radius: 12px;
    margin-bottom: 24px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .header-content {
      .page-title {
        color: #fff;
        font-size: 28px;
        font-weight: 600;
        margin: 0 0 8px 0;
      }
      
      .page-desc {
        color: #B8C5D6;
        font-size: 14px;
        margin: 0;
      }
    }
    
    .create-btn {
      background: #67C23A !important;
      border-color: #67C23A !important;
      padding: 12px 24px;
      font-size: 16px;
      
      &:hover {
        background: #85CE61 !important;
        border-color: #85CE61 !important;
      }
    }
  }
  
  // 简历列表
  .resume-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
    gap: 20px;
    
    .resume-card {
      background: #fff;
      border-radius: 12px;
      padding: 24px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 4px 20px rgba(103, 194, 58, 0.15);
        border: 1px solid #67C23A;
      }
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 20px;
        padding-bottom: 16px;
        border-bottom: 1px solid #f0f0f0;
        
        .resume-title {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 18px;
          font-weight: 600;
          color: #1a1a2e;
          
          .resume-icon {
            color: #67C23A;
            font-size: 24px;
          }
          
          .default-tag {
            margin-left: 8px;
          }
        }
        
        .resume-status {
          display: flex;
          align-items: center;
          gap: 8px;
          
          .completeness {
            font-size: 12px;
            color: #909399;
          }
        }
      }
      
      .card-stats {
        display: flex;
        justify-content: space-around;
        margin-bottom: 20px;
        padding: 16px 0;
        background: #f9fafb;
        border-radius: 8px;
        
        .stat-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 4px;
          
          .el-icon {
            color: #67C23A;
            font-size: 20px;
          }
          
          .stat-label {
            font-size: 12px;
            color: #909399;
          }
          
          .stat-value {
            font-size: 16px;
            font-weight: 600;
            color: #1a1a2e;
          }
        }
      }
      
      .card-actions {
        display: flex;
        gap: 12px;
        
        .el-button {
          flex: 1;
        }
      }
    }
    
    // 空状态
    .empty-state {
      grid-column: 1 / -1;
      text-align: center;
      padding: 80px 20px;
      background: #fff;
      border-radius: 12px;
      
      .empty-icon {
        font-size: 80px;
        color: #dcdfe6;
        margin-bottom: 20px;
      }
      
      .empty-text {
        font-size: 18px;
        color: #606266;
        margin: 0 0 8px 0;
      }
      
      .empty-hint {
        font-size: 14px;
        color: #909399;
        margin: 0 0 24px 0;
      }
      
      .create-btn {
        background: #67C23A !important;
        border-color: #67C23A !important;
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .resume-page {
    .page-header {
      flex-direction: column;
      text-align: center;
      gap: 20px;
    }
    
    .resume-list {
      grid-template-columns: 1fr;
    }
  }
}
</style>
