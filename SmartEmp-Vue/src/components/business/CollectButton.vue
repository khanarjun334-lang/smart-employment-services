<template>
  <button 
    class="collect-btn" 
    :class="{ 'collected': isCollected, 'loading': loading }"
    @click="toggleCollect"
    :disabled="loading"
  >
    <span class="icon">{{ isCollected ? '★' : '☆' }}</span>
    <span class="text">{{ isCollected ? '已收藏' : '收藏' }}</span>
  </button>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { collectJob, uncollectJob, checkCollected } from '@/api/seeker/collection'

const props = defineProps<{
  jobId: number
  collected?: boolean
}>()

const emit = defineEmits<{
  (e: 'update:collected', value: boolean): void
  (e: 'change', value: boolean): void
}>()

const isCollected = ref(props.collected ?? false)
const loading = ref(false)

// 监听外部传入的collected状态变化
watch(() => props.collected, (newVal) => {
  if (newVal !== undefined) {
    isCollected.value = newVal
  }
})

// 检查收藏状态
const checkStatus = async () => {
  if (!props.jobId) return
  try {
    const res = await checkCollected(props.jobId)
    if (res.code === 200) {
      isCollected.value = res.data
      emit('update:collected', res.data)
    }
  } catch (error) {
    console.error('检查收藏状态失败:', error)
  }
}

// 切换收藏状态
const toggleCollect = async () => {
  if (loading.value || !props.jobId) return
  
  loading.value = true
  try {
    if (isCollected.value) {
      // 取消收藏
      const res = await uncollectJob(props.jobId)
      if (res.code === 200) {
        isCollected.value = false
        emit('update:collected', false)
        emit('change', false)
      }
    } else {
      // 添加收藏
      const res = await collectJob(props.jobId)
      if (res.code === 200) {
        isCollected.value = true
        emit('update:collected', true)
        emit('change', true)
      }
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
  } finally {
    loading.value = false
  }
}

// 如果没有传入collected状态，则主动检查
if (props.collected === undefined) {
  checkStatus()
}

// 暴露方法供外部调用
defineExpose({
  checkStatus,
  toggleCollect
})
</script>

<style scoped lang="scss">
.collect-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  color: #606266;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
  
  &:hover:not(:disabled) {
    border-color: #f7ba2a;
    color: #f7ba2a;
  }
  
  &.collected {
    background: #fdf6ec;
    border-color: #f7ba2a;
    color: #f7ba2a;
    
    .icon {
      color: #f7ba2a;
    }
  }
  
  &.loading {
    opacity: 0.7;
    cursor: not-allowed;
  }
  
  &:disabled {
    cursor: not-allowed;
  }
  
  .icon {
    font-size: 16px;
    line-height: 1;
  }
  
  .text {
    line-height: 1;
  }
}
</style>
