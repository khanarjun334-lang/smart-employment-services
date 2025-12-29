<template>
  <div class="resume-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="page-title">我的简历</h2>
        <p class="page-desc">管理您的简历，让HR更快找到您</p>
      </div>
      <div class="header-actions">
        <button class="upload-btn" @click="handleUploadPdf" :disabled="parsing">
          <span class="btn-icon">📄</span>
          {{ parsing ? '解析中...' : '上传PDF简历' }}
        </button>
        <button class="create-btn" @click="showTemplateDialog">
          <span class="btn-icon">+</span>
          创建简历
        </button>
      </div>
    </div>

    <!-- 隐藏的文件上传input -->
    <input 
      ref="pdfInputRef"
      type="file" 
      accept=".pdf,application/pdf" 
      style="display: none"
      @change="handlePdfFileChange"
    />

    <!-- 简历列表 -->
    <div class="resume-list">
      <div 
        v-for="resume in resumeList" 
        :key="resume.id"
        class="resume-card"
      >
        <div class="card-header">
          <div class="resume-title">
            <span class="resume-icon">📄</span>
            <span>{{ resume.resumeName }}</span>
            <span v-if="resume.isDefault === 1" class="default-tag">默认</span>
          </div>
          <div class="resume-status">
            <span class="completeness">完整度 {{ resume.completeness || 0 }}%</span>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: (resume.completeness || 0) + '%' }"></div>
            </div>
          </div>
        </div>
        
        <div class="card-stats">
          <div class="stat-item">
            <span class="stat-icon">👁</span>
            <span class="stat-label">浏览</span>
            <span class="stat-value">{{ resume.viewCount || 0 }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-icon">⬇</span>
            <span class="stat-label">下载</span>
            <span class="stat-value">{{ resume.downloadCount || 0 }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-icon">🕐</span>
            <span class="stat-label">更新</span>
            <span class="stat-value">{{ formatTime(resume.updateTime) }}</span>
          </div>
        </div>
        
        <div class="card-actions">
          <button class="action-btn primary" @click="handleEdit(resume)">
            <span>✏️</span> 编辑
          </button>
          <button class="action-btn ai-review" @click="handleAiReview(resume)">
            <span>🤖</span> AI点评
          </button>
          <button class="action-btn" @click="handleDownload(resume)">
            <span>⬇️</span> 下载
          </button>
          <button v-if="resume.isDefault !== 1" class="action-btn" @click="handleSetDefault(resume.id)">
            <span>⭐</span> 设为默认
          </button>
          <button class="action-btn danger" @click="handleDelete(resume.id)">
            <span>🗑</span> 删除
          </button>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-if="resumeList.length === 0" class="empty-state">
        <div class="empty-icon">📝</div>
        <p class="empty-text">暂无简历</p>
        <p class="empty-hint">创建一份简历，开启您的求职之旅</p>
        <div class="empty-actions">
          <button class="upload-btn" @click="handleUploadPdf" :disabled="parsing">
            <span class="btn-icon">📄</span>
            上传PDF简历
          </button>
          <button class="create-btn" @click="showTemplateDialog">
            <span class="btn-icon">+</span>
            创建简历
          </button>
        </div>
      </div>
    </div>

    <!-- 模板选择弹窗 -->
    <div v-if="templateDialogVisible" class="template-dialog-overlay" @click.self="templateDialogVisible = false">
      <div class="template-dialog">
        <div class="dialog-header">
          <h3>选择简历模板</h3>
          <button class="close-btn" @click="templateDialogVisible = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="template-tabs">
            <button 
              :class="['tab-btn', { active: selectedCategory === '' }]"
              @click="selectedCategory = ''"
            >全部</button>
            <button 
              v-for="cat in categories" 
              :key="cat"
              :class="['tab-btn', { active: selectedCategory === cat }]"
              @click="selectedCategory = cat"
            >{{ cat }}</button>
          </div>
          <div class="template-grid">
            <!-- 空白模板 -->
            <div class="template-card blank" @click="handleCreateBlank">
              <div class="template-preview">
                <div class="blank-icon">+</div>
              </div>
              <div class="template-info">
                <h4>空白简历</h4>
                <p>从零开始创建</p>
              </div>
            </div>
            <!-- 模板列表 -->
            <div 
              v-for="template in filteredTemplates" 
              :key="template.id"
              class="template-card"
              @click="handleUseTemplate(template)"
            >
              <div class="template-preview">
                <div class="preview-content">
                  <div class="preview-header"></div>
                  <div class="preview-line"></div>
                  <div class="preview-line short"></div>
                  <div class="preview-line"></div>
                </div>
              </div>
              <div class="template-info">
                <h4>{{ template.templateName }}</h4>
                <p>{{ template.category || '通用' }}</p>
                <span class="use-count">{{ template.useCount || 0 }}人使用</span>
              </div>
            </div>
          </div>
          <div v-if="templateLoading" class="loading-mask">加载中...</div>
        </div>
      </div>
    </div>

    <!-- Toast提示 -->
    <div v-if="toast.show" :class="['toast', toast.type]">{{ toast.message }}</div>

    <!-- AI点评弹窗 -->
    <div v-if="reviewDialogVisible" class="review-dialog-overlay" @click.self="reviewDialogVisible = false">
      <div class="review-dialog">
        <div class="dialog-header">
          <h3>🤖 AI简历点评</h3>
          <span class="resume-name" v-if="currentReviewResume">{{ currentReviewResume.resumeName }}</span>
          <button class="close-btn" @click="reviewDialogVisible = false">×</button>
        </div>
        <div class="dialog-body">
          <div v-if="reviewing" class="loading-state">
            <div class="loading-spinner"></div>
            <p>AI正在分析您的简历，请稍候...</p>
          </div>
          <div v-else class="review-content" v-html="renderMarkdown(reviewContent)"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { downloadResumePdf, parseResumePdf, aiReviewResume } from '@/api/seeker/resume'

const router = useRouter()
const resumeList = ref<any[]>([])
const templateDialogVisible = ref(false)
const templateList = ref<any[]>([])
const templateLoading = ref(false)
const selectedCategory = ref('')
const categories = ['技术类', '产品类', '设计类', '销售类', '通用']

// PDF上传相关
const pdfInputRef = ref<HTMLInputElement | null>(null)
const parsing = ref(false)

// AI点评相关
const reviewing = ref(false)
const reviewDialogVisible = ref(false)
const reviewContent = ref('')
const currentReviewResume = ref<any>(null)

// Toast
const toast = ref({ show: false, message: '', type: 'success' })
const showToast = (message: string, type = 'success') => {
  toast.value = { show: true, message, type }
  setTimeout(() => { toast.value.show = false }, 2000)
}

// 过滤模板
const filteredTemplates = computed(() => {
  if (!selectedCategory.value) return templateList.value
  return templateList.value.filter(t => t.category === selectedCategory.value)
})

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
    showToast(error.response?.data?.message || '加载失败', 'error')
  }
}

// 加载模板列表
const loadTemplates = async () => {
  templateLoading.value = true
  try {
    const response = await request.get('/seeker/resume-templates')
    if (response.code === 200) {
      templateList.value = response.data || []
    }
  } catch (error: any) {
    showToast('加载模板失败', 'error')
  } finally {
    templateLoading.value = false
  }
}

// 显示模板选择弹窗
const showTemplateDialog = () => {
  templateDialogVisible.value = true
  if (templateList.value.length === 0) {
    loadTemplates()
  }
}

// 创建空白简历
const handleCreateBlank = () => {
  templateDialogVisible.value = false
  router.push('/seeker/resume/edit/new')
}

// 使用模板创建简历
const handleUseTemplate = async (template: any) => {
  try {
    await request.post(`/seeker/resume-templates/${template.id}/use`)
    templateDialogVisible.value = false
    router.push(`/seeker/resume/edit/new?templateId=${template.id}`)
  } catch (error) {
    templateDialogVisible.value = false
    router.push(`/seeker/resume/edit/new?templateId=${template.id}`)
  }
}

// 编辑简历
const handleEdit = (resume: any) => {
  router.push(`/seeker/resume/edit/${resume.id}`)
}

// 上传PDF简历
const handleUploadPdf = () => {
  pdfInputRef.value?.click()
}

// 处理PDF文件选择
const handlePdfFileChange = async (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  
  // 重置input
  input.value = ''
  
  // 验证文件格式
  if (!file.name.toLowerCase().endsWith('.pdf')) {
    showToast('请选择PDF格式的文件', 'error')
    return
  }
  
  // 验证文件大小 (10MB)
  if (file.size > 10 * 1024 * 1024) {
    showToast('文件大小不能超过10MB', 'error')
    return
  }
  
  parsing.value = true
  showToast('正在解析PDF...')
  
  try {
    const res = await parseResumePdf(file)
    if (res.code === 200 && res.data) {
      // 将解析数据存储到sessionStorage，然后跳转到编辑页面
      sessionStorage.setItem('parsedResumeData', JSON.stringify(res.data))
      router.push('/seeker/resume/edit/new?fromPdf=true')
    } else {
      showToast(res.msg || '解析失败', 'error')
    }
  } catch (error: any) {
    showToast(error.message || '解析失败，请检查PDF文件', 'error')
  } finally {
    parsing.value = false
  }
}

// 下载简历PDF
const handleDownload = async (resume: any) => {
  try {
    showToast('正在生成PDF...')
    await downloadResumePdf(resume.id, resume.resumeName || '简历')
    showToast('下载成功')
  } catch (error: any) {
    showToast(error.message || '下载失败', 'error')
  }
}

// AI点评简历
const handleAiReview = async (resume: any) => {
  currentReviewResume.value = resume
  reviewing.value = true
  reviewContent.value = ''
  reviewDialogVisible.value = true
  
  try {
    const res = await aiReviewResume(resume.id)
    if (res.code === 200 && res.data) {
      reviewContent.value = res.data
    } else {
      reviewContent.value = '点评失败：' + (res.msg || '未知错误')
    }
  } catch (error: any) {
    reviewContent.value = '点评失败：' + (error.message || '请稍后重试')
  } finally {
    reviewing.value = false
  }
}

// 设为默认
const handleSetDefault = async (id: number) => {
  try {
    const response = await request.put(`/seeker/resumes/${id}/default`)
    if (response.code === 200) {
      showToast('设置成功')
      loadResumeList()
    }
  } catch (error: any) {
    showToast(error.response?.data?.message || '设置失败', 'error')
  }
}

// 删除简历
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这份简历吗？删除后无法恢复', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      draggable: true
    })
    const response = await request.delete(`/seeker/resumes/${id}`)
    if (response.code === 200) {
      showToast('删除成功')
      loadResumeList()
    }
  } catch (error: any) {
    // 用户点击取消时不显示错误
    if (error === 'cancel') return
    showToast(error.response?.data?.message || '删除失败', 'error')
  }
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

// 简单的Markdown渲染
const renderMarkdown = (text: string) => {
  if (!text) return ''
  return text
    // 标题
    .replace(/^### (.+)$/gm, '<h4>$1</h4>')
    .replace(/^## (.+)$/gm, '<h3>$1</h3>')
    .replace(/^# (.+)$/gm, '<h2>$1</h2>')
    // 粗体
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    // 列表
    .replace(/^- (.+)$/gm, '<li>$1</li>')
    .replace(/^(\d+)\. (.+)$/gm, '<li>$2</li>')
    // 段落
    .replace(/\n\n/g, '</p><p>')
    .replace(/\n/g, '<br>')
    // 包装
    .replace(/^/, '<p>')
    .replace(/$/, '</p>')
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
    
    .header-actions {
      display: flex;
      gap: 12px;
    }
  }
  
  .upload-btn {
    background: #409EFF;
    color: #fff;
    border: none;
    padding: 12px 24px;
    font-size: 16px;
    border-radius: 8px;
    cursor: pointer;
    display: flex;
    align-items: center;
    gap: 8px;
    transition: background 0.3s;
    
    &:hover { background: #66B1FF; }
    &:disabled { background: #a0cfff; cursor: not-allowed; }
    .btn-icon { font-size: 18px; }
  }
  
  .create-btn {
    background: #67C23A;
    color: #fff;
    border: none;
    padding: 12px 24px;
    font-size: 16px;
    border-radius: 8px;
    cursor: pointer;
    display: flex;
    align-items: center;
    gap: 8px;
    transition: background 0.3s;
    
    &:hover { background: #85CE61; }
    .btn-icon { font-size: 20px; }
  }
  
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
      border: 1px solid transparent;
      
      &:hover {
        box-shadow: 0 4px 20px rgba(103, 194, 58, 0.15);
        border-color: #67C23A;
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
          
          .resume-icon { font-size: 24px; }
          .default-tag {
            background: #67C23A;
            color: #fff;
            font-size: 12px;
            padding: 2px 8px;
            border-radius: 4px;
            margin-left: 8px;
          }
        }
        
        .resume-status {
          display: flex;
          align-items: center;
          gap: 8px;
          
          .completeness { font-size: 12px; color: #909399; }
          .progress-bar {
            width: 80px;
            height: 6px;
            background: #e4e7ed;
            border-radius: 3px;
            overflow: hidden;
            
            .progress-fill {
              height: 100%;
              background: #67C23A;
              border-radius: 3px;
              transition: width 0.3s;
            }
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
          
          .stat-icon { font-size: 20px; }
          .stat-label { font-size: 12px; color: #909399; }
          .stat-value { font-size: 16px; font-weight: 600; color: #1a1a2e; }
        }
      }
      
      .card-actions {
        display: flex;
        gap: 12px;
        
        .action-btn {
          flex: 1;
          padding: 10px 16px;
          border: 1px solid #dcdfe6;
          background: #fff;
          border-radius: 6px;
          cursor: pointer;
          font-size: 14px;
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 4px;
          transition: all 0.3s;
          
          &:hover { border-color: #67C23A; color: #67C23A; }
          &.primary {
            background: #67C23A;
            border-color: #67C23A;
            color: #fff;
            &:hover { background: #85CE61; }
          }
          &.ai-review {
            border-color: #409EFF;
            color: #409EFF;
            &:hover { 
              background: #409EFF; 
              color: #fff;
            }
          }
          &.danger:hover { border-color: #f56c6c; color: #f56c6c; }
        }
      }
    }
    
    .empty-state {
      grid-column: 1 / -1;
      text-align: center;
      padding: 80px 20px;
      background: #fff;
      border-radius: 12px;
      
      .empty-icon { font-size: 80px; margin-bottom: 20px; }
      .empty-text { font-size: 18px; color: #606266; margin: 0 0 8px 0; }
      .empty-hint { font-size: 14px; color: #909399; margin: 0 0 24px 0; }
      .empty-actions {
        display: flex;
        justify-content: center;
        gap: 16px;
      }
    }
  }
}

// 模板选择弹窗
.template-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  
  .template-dialog {
    background: #fff;
    border-radius: 12px;
    width: 90%;
    max-width: 900px;
    max-height: 80vh;
    display: flex;
    flex-direction: column;
    
    .dialog-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20px 24px;
      border-bottom: 1px solid #ebeef5;
      
      h3 { margin: 0; font-size: 18px; color: #303133; }
      .close-btn {
        background: none;
        border: none;
        font-size: 24px;
        color: #909399;
        cursor: pointer;
        &:hover { color: #606266; }
      }
    }
    
    .dialog-body {
      padding: 20px 24px;
      overflow-y: auto;
      position: relative;
      
      .template-tabs {
        display: flex;
        gap: 10px;
        margin-bottom: 20px;
        flex-wrap: wrap;
        
        .tab-btn {
          padding: 8px 16px;
          border: 1px solid #dcdfe6;
          background: #fff;
          border-radius: 20px;
          cursor: pointer;
          font-size: 14px;
          transition: all 0.3s;
          
          &:hover { border-color: #67C23A; color: #67C23A; }
          &.active {
            background: #67C23A;
            border-color: #67C23A;
            color: #fff;
          }
        }
      }
      
      .template-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
        gap: 20px;
        
        .template-card {
          border: 2px solid #ebeef5;
          border-radius: 8px;
          overflow: hidden;
          cursor: pointer;
          transition: all 0.3s;
          
          &:hover {
            border-color: #67C23A;
            box-shadow: 0 4px 12px rgba(103, 194, 58, 0.2);
          }
          
          &.blank {
            .template-preview {
              display: flex;
              align-items: center;
              justify-content: center;
              
              .blank-icon {
                font-size: 48px;
                color: #c0c4cc;
              }
            }
          }
          
          .template-preview {
            height: 150px;
            background: #f5f7fa;
            padding: 20px;
            
            .preview-content {
              .preview-header {
                width: 60%;
                height: 12px;
                background: #dcdfe6;
                border-radius: 2px;
                margin-bottom: 15px;
              }
              .preview-line {
                width: 100%;
                height: 8px;
                background: #e4e7ed;
                border-radius: 2px;
                margin-bottom: 8px;
                
                &.short { width: 70%; }
              }
            }
          }
          
          .template-info {
            padding: 12px;
            
            h4 {
              margin: 0 0 4px 0;
              font-size: 14px;
              color: #303133;
            }
            p {
              margin: 0;
              font-size: 12px;
              color: #909399;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }
            .use-count {
              display: inline-block;
              margin-top: 8px;
              font-size: 12px;
              color: #67C23A;
            }
          }
        }
      }
      
      .loading-mask {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(255, 255, 255, 0.8);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 14px;
        color: #909399;
      }
    }
  }
}

// Toast
.toast {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  z-index: 2000;
  animation: fadeIn 0.3s;
  
  &.success { background: #67C23A; }
  &.error { background: #f56c6c; }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateX(-50%) translateY(-10px); }
  to { opacity: 1; transform: translateX(-50%) translateY(0); }
}

// AI点评弹窗
.review-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  
  .review-dialog {
    background: #fff;
    border-radius: 12px;
    width: 90%;
    max-width: 800px;
    max-height: 85vh;
    display: flex;
    flex-direction: column;
    
    .dialog-header {
      display: flex;
      align-items: center;
      padding: 20px 24px;
      border-bottom: 1px solid #ebeef5;
      
      h3 { 
        margin: 0; 
        font-size: 18px; 
        color: #303133;
      }
      .resume-name {
        margin-left: 12px;
        padding: 4px 12px;
        background: #f0f9eb;
        color: #67C23A;
        border-radius: 4px;
        font-size: 14px;
      }
      .close-btn {
        margin-left: auto;
        background: none;
        border: none;
        font-size: 24px;
        color: #909399;
        cursor: pointer;
        &:hover { color: #606266; }
      }
    }
    
    .dialog-body {
      padding: 24px;
      overflow-y: auto;
      flex: 1;
      
      .loading-state {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 60px 20px;
        
        .loading-spinner {
          width: 48px;
          height: 48px;
          border: 4px solid #e4e7ed;
          border-top-color: #67C23A;
          border-radius: 50%;
          animation: spin 1s linear infinite;
        }
        
        p {
          margin-top: 20px;
          color: #909399;
          font-size: 14px;
        }
      }
      
      .review-content {
        line-height: 1.8;
        color: #303133;
        
        h2 {
          font-size: 20px;
          color: #1a1a2e;
          margin: 24px 0 12px;
          padding-bottom: 8px;
          border-bottom: 2px solid #67C23A;
        }
        
        h3 {
          font-size: 17px;
          color: #303133;
          margin: 20px 0 10px;
        }
        
        h4 {
          font-size: 15px;
          color: #606266;
          margin: 16px 0 8px;
        }
        
        li {
          margin: 8px 0;
          padding-left: 8px;
          list-style-position: inside;
        }
        
        strong {
          color: #67C23A;
        }
        
        p {
          margin: 12px 0;
        }
      }
    }
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .resume-page {
    .page-header {
      flex-direction: column;
      text-align: center;
      gap: 20px;
    }
    .resume-list { grid-template-columns: 1fr; }
  }
  .template-dialog-overlay .template-dialog {
    width: 95%;
    max-height: 90vh;
  }
}
</style>
