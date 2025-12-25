<template>
  <div class="announcement-list">
    <!-- 分类标签 -->
    <div class="category-tabs">
      <el-radio-group v-model="activeCategory" @change="handleCategoryChange">
        <el-radio-button label="">全部公告</el-radio-button>
        <el-radio-button label="招聘会">招聘会</el-radio-button>
        <el-radio-button label="宣讲会">宣讲会</el-radio-button>
        <el-radio-button label="校园活动">校园活动</el-radio-button>
        <el-radio-button label="政策公告">政策公告</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 公告列表 -->
    <div class="announcement-items">
      <div 
        v-for="item in announcementList" 
        :key="item.id"
        class="announcement-card"
        @click="viewDetail(item.id)"
      >
        <div class="card-header">
          <el-tag :type="getTypeTag(item.type)" size="large">
            {{ item.type }}
          </el-tag>
          <span class="publish-time">
            <el-icon><Clock /></el-icon>
            {{ formatTime(item.publishTime) }}
          </span>
        </div>
        
        <h3 class="announcement-title">{{ item.title }}</h3>
        
        <div class="announcement-summary">
          {{ item.summary || item.content }}
        </div>
        
        <div class="announcement-info">
          <div class="info-item" v-if="item.location">
            <el-icon><Location /></el-icon>
            <span>{{ item.location }}</span>
          </div>
          <div class="info-item" v-if="item.eventTime">
            <el-icon><Calendar /></el-icon>
            <span>活动时间: {{ item.eventTime }}</span>
          </div>
          <div class="info-item" v-if="item.organizer">
            <el-icon><OfficeBuilding /></el-icon>
            <span>主办方: {{ item.organizer }}</span>
          </div>
        </div>
        
        <div class="card-footer">
          <div class="view-count">
            <el-icon><View /></el-icon>
            {{ item.viewCount || 0 }} 次浏览
          </div>
          <el-button type="primary" size="small" @click.stop="viewDetail(item.id)">
            查看详情
          </el-button>
        </div>
      </div>
      
      <el-empty v-if="announcementList.length === 0" description="暂无招聘公告" />
    </div>

    <!-- 分页 -->
    <el-pagination
      v-if="total > 0"
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 30, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @size-change="loadData"
      @current-change="loadData"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Clock, Location, Calendar, OfficeBuilding, View } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()

const activeCategory = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const announcementList = ref<any[]>([])

// 获取类型标签颜色
const getTypeTag = (type: string) => {
  const typeMap: Record<string, string> = {
    '招聘会': 'danger',
    '宣讲会': 'warning',
    '校园活动': 'success',
    '政策公告': 'info'
  }
  return typeMap[type] || ''
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 分类切换
const handleCategoryChange = () => {
  page.value = 1
  loadData()
}

// 加载数据
const loadData = async () => {
  try {
    const response = await axios.get('http://localhost:8090/api/seeker/announcements', {
      params: {
        page: page.value,
        size: pageSize.value,
        type: activeCategory.value || undefined
      }
    })
    
    if (response.data.code === 200) {
      announcementList.value = response.data.data.records
      total.value = response.data.data.total
    }
  } catch (error) {
    console.error('加载公告列表失败:', error)
    // 如果后端接口还没准备好,使用模拟数据
    announcementList.value = [
      {
        id: 1,
        type: '招聘会',
        title: '2025春季综合类人才招聘会',
        summary: '百家知名企业参展，提供优质就业岗位，欢迎广大求职者参加',
        location: '市人才市场一楼大厅',
        eventTime: '2025-03-15 09:00-16:00',
        organizer: '市人力资源和社会保障局',
        publishTime: '2025-01-15 10:00:00',
        viewCount: 1250
      },
      {
        id: 2,
        type: '宣讲会',
        title: '知名互联网公司校园宣讲会',
        summary: '公司介绍、岗位需求、招聘流程详解，现场接受简历投递',
        location: '大学生活动中心',
        eventTime: '2025-03-20 14:00-17:00',
        organizer: 'XX科技有限公司',
        publishTime: '2025-01-18 15:30:00',
        viewCount: 890
      },
      {
        id: 3,
        type: '政策公告',
        title: '应届毕业生就业补贴政策解读',
        summary: '详细介绍2025年应届毕业生就业创业补贴申请条件和流程',
        location: '线上直播',
        eventTime: '2025-03-10 10:00-11:30',
        organizer: '就业指导中心',
        publishTime: '2025-01-20 09:00:00',
        viewCount: 2340
      }
    ]
    total.value = 3
  }
}

// 查看详情
const viewDetail = (id: number) => {
  router.push(`/seeker/announcements/${id}`)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.announcement-list {
  .category-tabs {
    background: white;
    padding: 20px;
    border-radius: 12px;
    margin-bottom: 24px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  }
  
  .announcement-items {
    display: flex;
    flex-direction: column;
    gap: 20px;
    
    .announcement-card {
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
      
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
        
        .publish-time {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 14px;
          color: #909399;
        }
      }
      
      .announcement-title {
        font-size: 20px;
        font-weight: 600;
        color: #303133;
        margin: 0 0 12px 0;
        line-height: 1.4;
      }
      
      .announcement-summary {
        font-size: 14px;
        color: #606266;
        line-height: 1.6;
        margin-bottom: 16px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .announcement-info {
        display: flex;
        flex-wrap: wrap;
        gap: 24px;
        margin-bottom: 16px;
        padding-bottom: 16px;
        border-bottom: 1px solid #ebeef5;
        
        .info-item {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 14px;
          color: #606266;
          
          .el-icon {
            color: #909399;
          }
        }
      }
      
      .card-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .view-count {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 14px;
          color: #909399;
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
