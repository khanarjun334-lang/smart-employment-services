<template>
  <div class="announcement-edit">
    <el-card class="edit-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">{{ isEdit ? '编辑资讯' : '发布资讯' }}</span>
          <el-button @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            返回列表
          </el-button>
        </div>
      </template>

      <el-form 
        ref="formRef" 
        :model="formData" 
        :rules="formRules" 
        label-width="100px"
        class="edit-form"
      >
        <el-form-item label="标题" prop="title">
          <el-input 
            v-model="formData.title" 
            placeholder="请输入资讯标题" 
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择类型" style="width: 100%;">
            <el-option 
              v-for="item in AnnouncementTypeOptions" 
              :key="item.value" 
              :label="item.label" 
              :value="item.value" 
            />
          </el-select>
        </el-form-item>

        <el-form-item label="封面图">
          <div class="cover-upload">
            <el-upload
              class="cover-uploader"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              :before-upload="beforeUpload"
              accept="image/*"
            >
              <div v-if="formData.coverImage" class="cover-preview">
                <img :src="getImageUrl(formData.coverImage)" alt="封面图" />
                <div class="cover-actions">
                  <el-icon @click.stop="removeCover"><Delete /></el-icon>
                </div>
              </div>
              <div v-else class="cover-placeholder">
                <el-icon><Plus /></el-icon>
                <span>上传封面图</span>
              </div>
            </el-upload>
            <div class="upload-tip">建议尺寸: 800x400，支持 jpg/png 格式，大小不超过5MB</div>
          </div>
        </el-form-item>

        <el-form-item label="来源">
          <el-input 
            v-model="formData.source" 
            placeholder="请输入来源（可选）" 
            maxlength="50"
          />
        </el-form-item>

        <el-form-item label="作者">
          <el-input 
            v-model="formData.author" 
            placeholder="请输入作者（可选）" 
            maxlength="50"
          />
        </el-form-item>

        <el-form-item label="置顶">
          <el-switch 
            v-model="formData.isTop" 
            :active-value="1" 
            :inactive-value="0"
            active-text="是"
            inactive-text="否"
          />
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <div class="content-editor">
            <div class="editor-toolbar">
              <el-button-group>
                <el-button size="small" @click="insertFormat('bold')">
                  <strong>B</strong>
                </el-button>
                <el-button size="small" @click="insertFormat('italic')">
                  <em>I</em>
                </el-button>
                <el-button size="small" @click="insertFormat('heading')">
                  H
                </el-button>
                <el-button size="small" @click="insertFormat('list')">
                  列表
                </el-button>
                <el-button size="small" @click="insertFormat('link')">
                  链接
                </el-button>
              </el-button-group>
              <span class="editor-tip">支持HTML格式</span>
            </div>
            <el-input 
              ref="contentRef"
              v-model="formData.content" 
              type="textarea" 
              :rows="15" 
              placeholder="请输入资讯内容，支持HTML格式"
              resize="vertical"
            />
          </div>
        </el-form-item>

        <el-form-item label="内容预览">
          <div class="content-preview" v-html="formData.content || '<p style=&quot;color: #999;&quot;>暂无内容</p>'"></div>
        </el-form-item>

        <el-form-item>
          <div class="form-actions">
            <el-button type="primary" @click="handleSubmit(false)" :loading="submitting">
              {{ isEdit ? '保存修改' : '保存草稿' }}
            </el-button>
            <el-button type="success" @click="handleSubmit(true)" :loading="submitting">
              {{ isEdit ? '保存并发布' : '立即发布' }}
            </el-button>
            <el-button @click="handleBack">取消</el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { ArrowLeft, Plus, Delete } from '@element-plus/icons-vue'
import {
  getAnnouncementDetail,
  createAnnouncement,
  updateAnnouncement,
  AnnouncementTypeOptions,
  AnnouncementStatus,
  type Announcement
} from '@/api/university/announcement'

const route = useRoute()
const router = useRouter()

// 是否编辑模式
const isEdit = computed(() => !!route.params.id)
const announcementId = computed(() => route.params.id ? Number(route.params.id) : null)

// 上传相关
const uploadUrl = 'http://localhost:8080/api/upload/image'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

// 表单引用
const formRef = ref<FormInstance>()
const contentRef = ref()
const submitting = ref(false)

// 表单数据
const formData = reactive<Announcement>({
  title: '',
  content: '',
  type: undefined as unknown as number,
  coverImage: '',
  source: '',
  author: '',
  isTop: 0,
  status: AnnouncementStatus.DRAFT
})

// 表单验证规则
const formRules: FormRules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在2-100个字符之间', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 10, message: '内容至少10个字符', trigger: 'blur' }
  ]
}

// 获取图片完整URL
const getImageUrl = (url: string) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

// 上传前校验
const beforeUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

// 上传成功
const handleUploadSuccess = (response: any) => {
  if (response.code === 200) {
    formData.coverImage = response.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

// 上传失败
const handleUploadError = () => {
  ElMessage.error('上传失败，请重试')
}

// 移除封面图
const removeCover = () => {
  formData.coverImage = ''
}

// 插入格式
const insertFormat = (type: string) => {
  const textarea = contentRef.value?.$el?.querySelector('textarea')
  if (!textarea) return

  const start = textarea.selectionStart
  const end = textarea.selectionEnd
  const selectedText = formData.content.substring(start, end)
  let insertText = ''

  switch (type) {
    case 'bold':
      insertText = `<strong>${selectedText || '粗体文字'}</strong>`
      break
    case 'italic':
      insertText = `<em>${selectedText || '斜体文字'}</em>`
      break
    case 'heading':
      insertText = `<h3>${selectedText || '标题'}</h3>`
      break
    case 'list':
      insertText = `<ul>\n  <li>${selectedText || '列表项1'}</li>\n  <li>列表项2</li>\n</ul>`
      break
    case 'link':
      insertText = `<a href="链接地址">${selectedText || '链接文字'}</a>`
      break
  }

  formData.content = formData.content.substring(0, start) + insertText + formData.content.substring(end)
}

// 加载详情
const loadDetail = async () => {
  if (!announcementId.value) return

  try {
    const res = await getAnnouncementDetail(announcementId.value)
    if (res.code === 200 && res.data) {
      Object.assign(formData, {
        title: res.data.title,
        content: res.data.content,
        type: res.data.type,
        coverImage: res.data.coverImage || '',
        source: res.data.source || '',
        author: res.data.author || '',
        isTop: res.data.isTop || 0,
        status: res.data.status
      })
    }
  } catch (error) {
    console.error('加载详情失败:', error)
    ElMessage.error('加载详情失败')
  }
}

// 提交表单
const handleSubmit = async (publish: boolean) => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const submitData: Announcement = {
        ...formData,
        status: publish ? AnnouncementStatus.PUBLISHED : AnnouncementStatus.DRAFT,
        publishTime: publish ? new Date().toISOString() : undefined
      }

      if (isEdit.value && announcementId.value) {
        await updateAnnouncement(announcementId.value, submitData)
        ElMessage.success(publish ? '保存并发布成功' : '保存成功')
      } else {
        await createAnnouncement(submitData)
        ElMessage.success(publish ? '发布成功' : '保存草稿成功')
      }
      
      router.push('/university/announcements')
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error('提交失败')
    } finally {
      submitting.value = false
    }
  })
}

// 返回列表
const handleBack = () => {
  router.push('/university/announcements')
}

onMounted(() => {
  if (isEdit.value) {
    loadDetail()
  }
})
</script>


<style scoped lang="scss">
.announcement-edit {
  .edit-card {
    max-width: 900px;
    margin: 0 auto;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .card-title {
        font-size: 18px;
        font-weight: 600;
        color: #1a1a2e;
      }
    }
  }
  
  .edit-form {
    padding: 20px 0;
  }
  
  .cover-upload {
    .cover-uploader {
      :deep(.el-upload) {
        border: 1px dashed #d9d9d9;
        border-radius: 8px;
        cursor: pointer;
        position: relative;
        overflow: hidden;
        transition: border-color 0.3s;
        
        &:hover {
          border-color: #67c23a;
        }
      }
    }
    
    .cover-preview {
      width: 240px;
      height: 120px;
      position: relative;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        border-radius: 8px;
      }
      
      .cover-actions {
        position: absolute;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0, 0, 0, 0.5);
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.3s;
        border-radius: 8px;
        
        .el-icon {
          font-size: 28px;
          color: #fff;
          cursor: pointer;
          
          &:hover {
            color: #f56c6c;
          }
        }
      }
      
      &:hover .cover-actions {
        opacity: 1;
      }
    }
    
    .cover-placeholder {
      width: 240px;
      height: 120px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #8c939d;
      background: #fafafa;
      border-radius: 8px;
      
      .el-icon {
        font-size: 32px;
        margin-bottom: 8px;
      }
      
      span {
        font-size: 14px;
      }
    }
    
    .upload-tip {
      font-size: 12px;
      color: #909399;
      margin-top: 8px;
    }
  }
  
  .content-editor {
    width: 100%;
    
    .editor-toolbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 8px;
      padding: 8px 12px;
      background: #f5f7fa;
      border-radius: 4px;
      
      .editor-tip {
        font-size: 12px;
        color: #909399;
      }
    }
    
    :deep(.el-textarea__inner) {
      font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
      font-size: 14px;
      line-height: 1.6;
    }
  }
  
  .content-preview {
    width: 100%;
    min-height: 200px;
    max-height: 400px;
    overflow-y: auto;
    padding: 16px;
    background: #fafafa;
    border: 1px solid #e4e7ed;
    border-radius: 4px;
    line-height: 1.8;
    
    :deep(h1), :deep(h2), :deep(h3), :deep(h4) {
      margin: 16px 0 8px;
      color: #1a1a2e;
    }
    
    :deep(p) {
      margin: 8px 0;
    }
    
    :deep(ul), :deep(ol) {
      padding-left: 24px;
      margin: 8px 0;
    }
    
    :deep(a) {
      color: #67c23a;
      text-decoration: none;
      
      &:hover {
        text-decoration: underline;
      }
    }
    
    :deep(strong) {
      font-weight: 600;
    }
    
    :deep(em) {
      font-style: italic;
    }
  }
  
  .form-actions {
    display: flex;
    gap: 12px;
    padding-top: 20px;
    border-top: 1px solid #e4e7ed;
  }
}
</style>
