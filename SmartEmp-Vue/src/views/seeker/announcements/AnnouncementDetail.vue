<template>
  <div class="announcement-detail">
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="!announcement" class="empty-state">
      <div class="empty-icon">📢</div>
      <p>公告不存在或已下架</p>
      <button class="back-btn" @click="goBack">返回列表</button>
    </div>

    <template v-else>
      <div class="detail-card">
        <div class="detail-header">
          <button class="back-btn" @click="goBack">← 返回列表</button>
          <span class="type-tag" :class="getTypeClass(announcement.type)">
            {{ getTypeName(announcement.type) }}
          </span>
        </div>

        <h1 class="detail-title">{{ announcement.title }}</h1>

        <div class="detail-meta">
          <span class="meta-item" v-if="announcement.source">
            📍 来源: {{ announcement.source }}
          </span>
          <span class="meta-item" v-if="announcement.author">
            ✍️ 作者: {{ announcement.author }}
          </span>
          <span class="meta-item">
            🕐 发布时间: {{ formatTime(announcement.publishTime) }}
          </span>
          <span class="meta-item">
            👁 浏览: {{ announcement.viewCount || 0 }}
          </span>
        </div>

        <div v-if="announcement.coverImage" class="cover-image">
          <img :src="getImageUrl(announcement.coverImage)" :alt="announcement.title" />
        </div>

        <div class="detail-content" v-html="formatContent(announcement.content)"></div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()

const loading = ref(true)
const announcement = ref<any>(null)

// 类型映射
const typeMap: Record<number, string> = {
  1: '就业政策',
  2: '行业动态',
  3: '招聘会',
  4: '就业指导'
}

const getTypeName = (type: number) => typeMap[type] || '其他'

const getTypeClass = (type: number) => {
  const classMap: Record<number, string> = {
    1: 'type-info',
    2: 'type-warning',
    3: 'type-danger',
    4: 'type-success'
  }
  return classMap[type] || 'type-default'
}

const formatTime = (time: string) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const formatContent = (content: string) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}

const getImageUrl = (url: string) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

const goBack = () => {
  router.push('/seeker/announcements')
}

const loadDetail = async () => {
  const id = route.params.id
  if (!id) {
    loading.value = false
    return
  }

  try {
    const res = await request.get(`/seeker/announcements/${id}`)
    if (res.code === 200) {
      announcement.value = res.data
    }
  } catch (error) {
    console.error('加载公告详情失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped lang="scss">
.announcement-detail {
  max-width: 900px;
  margin: 0 auto;
}

.loading-state,
.empty-state {
  background: #fff;
  border-radius: 12px;
  padding: 80px 20px;
  text-align: center;
  color: #909399;
  
  .spinner {
    width: 40px;
    height: 40px;
    border: 3px solid #f0f0f0;
    border-top-color: #67c23a;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
    margin: 0 auto 16px;
  }
  
  .empty-icon {
    font-size: 64px;
    margin-bottom: 16px;
    opacity: 0.5;
  }
  
  p {
    margin: 0 0 20px 0;
    font-size: 16px;
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.detail-card {
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.back-btn {
  padding: 8px 16px;
  background: #f5f5f5;
  border: none;
  border-radius: 8px;
  color: #606266;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  
  &:hover {
    background: #e8e8e8;
    color: #303133;
  }
}

.type-tag {
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 500;
  
  &.type-danger {
    background: #fef0f0;
    color: #f56c6c;
  }
  
  &.type-warning {
    background: #fdf6ec;
    color: #e6a23c;
  }
  
  &.type-success {
    background: #f0f9eb;
    color: #67c23a;
  }
  
  &.type-info {
    background: #f4f4f5;
    color: #909399;
  }
}

.detail-title {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0 0 20px 0;
  line-height: 1.4;
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 24px;
  
  .meta-item {
    font-size: 14px;
    color: #909399;
  }
}

.cover-image {
  margin-bottom: 24px;
  border-radius: 8px;
  overflow: hidden;
  
  img {
    width: 100%;
    max-height: 400px;
    object-fit: cover;
  }
}

.detail-content {
  font-size: 16px;
  color: #303133;
  line-height: 1.8;
}

@media (max-width: 768px) {
  .detail-card {
    padding: 20px;
  }
  
  .detail-title {
    font-size: 22px;
  }
  
  .detail-meta {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
