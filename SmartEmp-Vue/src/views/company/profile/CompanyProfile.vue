<template>
  <div class="profile-page">
    <!-- Toast 提示 -->
    <transition name="toast">
      <div v-if="toast.show" class="toast-message" :class="toast.type">
        <span class="toast-icon">{{ toast.type === 'success' ? '✓' : toast.type === 'error' ? '✕' : '!' }}</span>
        {{ toast.message }}
      </div>
    </transition>

    <div class="page-card">
      <div class="card-header">
        <h2>企业信息</h2>
        <span class="verify-tag" :class="getVerifyClass(companyInfo.verifyStatus)">
          {{ getVerifyText(companyInfo.verifyStatus) }}
        </span>
      </div>

      <form class="profile-form" @submit.prevent="handleSave">
        <div class="form-layout">
          <!-- 左侧栏 -->
          <div class="form-column">
            <!-- 基本信息 -->
            <div class="form-section" :class="{ collapsed: sections.basic }">
              <div class="section-header" @click="toggleSection('basic')">
                <span class="section-title">📋 基本信息</span>
                <span class="toggle-icon">{{ sections.basic ? '▶' : '▼' }}</span>
              </div>
              <div class="section-content">
                <div class="form-group">
                  <label class="required">企业名称</label>
                  <input v-model="companyInfo.companyName" type="text" placeholder="请输入企业全称" />
                </div>
                <div class="form-group">
                  <label>企业类型</label>
                  <select v-model="companyInfo.companyType">
                    <option value="">请选择</option>
                    <option value="国企">国企</option>
                    <option value="私企">私企</option>
                    <option value="外企">外企</option>
                    <option value="合资">合资</option>
                  </select>
                </div>
                <div class="form-group">
                  <label>企业规模</label>
                  <select v-model="companyInfo.scale">
                    <option value="">请选择</option>
                    <option value="0-20人">0-20人</option>
                    <option value="20-99人">20-99人</option>
                    <option value="100-499人">100-499人</option>
                    <option value="500-999人">500-999人</option>
                    <option value="1000人以上">1000人以上</option>
                  </select>
                </div>
                <div class="form-group">
                  <label>法人代表</label>
                  <input v-model="companyInfo.legalPerson" type="text" placeholder="请输入法人姓名" />
                </div>
              </div>
            </div>

            <!-- 联系信息 -->
            <div class="form-section" :class="{ collapsed: sections.contact }">
              <div class="section-header" @click="toggleSection('contact')">
                <span class="section-title">📍 联系信息</span>
                <span class="toggle-icon">{{ sections.contact ? '▶' : '▼' }}</span>
              </div>
              <div class="section-content">
                <div class="form-group">
                  <label>所在城市</label>
                  <select v-model="companyInfo.city">
                    <option value="">请选择</option>
                    <option v-for="city in cityOptions" :key="city" :value="city">{{ city }}</option>
                  </select>
                </div>
                <div class="form-group">
                  <label>企业地址</label>
                  <input v-model="companyInfo.address" type="text" placeholder="请输入详细地址" />
                </div>
                <div class="form-group">
                  <label>联系人</label>
                  <input v-model="companyInfo.contactPerson" type="text" placeholder="请输入联系人姓名" />
                </div>
                <div class="form-group">
                  <label>联系电话</label>
                  <input v-model="companyInfo.contactPhone" type="text" placeholder="请输入联系电话" />
                </div>
                <div class="form-group">
                  <label>联系邮箱</label>
                  <input v-model="companyInfo.contactEmail" type="email" placeholder="请输入联系邮箱" />
                </div>
              </div>
            </div>

            <!-- 详细信息 -->
            <div class="form-section" :class="{ collapsed: sections.detail }">
              <div class="section-header" @click="toggleSection('detail')">
                <span class="section-title">✨ 详细信息</span>
                <span class="toggle-icon">{{ sections.detail ? '▶' : '▼' }}</span>
              </div>
              <div class="section-content">
                <div class="form-group">
                  <label>企业简介</label>
                  <textarea v-model="companyInfo.description" rows="5" placeholder="请简要介绍企业情况"></textarea>
                </div>
                <div class="form-group">
                  <label>企业福利</label>
                  <textarea v-model="companyInfo.welfare" rows="3" placeholder="例如: 五险一金、带薪年假、员工旅游等"></textarea>
                </div>
              </div>
            </div>
          </div>

          <!-- 右侧栏 -->
          <div class="form-column">
            <!-- 行业信息 -->
            <div class="form-section" :class="{ collapsed: sections.industry }">
              <div class="section-header" @click="toggleSection('industry')">
                <span class="section-title">🏭 行业信息</span>
                <span class="toggle-icon">{{ sections.industry ? '▶' : '▼' }}</span>
              </div>
              <div class="section-content">
                <div class="form-group">
                  <label>所属行业</label>
                  <select v-model="companyInfo.industry">
                    <option value="">请选择</option>
                    <option value="互联网/IT">互联网/IT</option>
                    <option value="金融">金融</option>
                    <option value="教育">教育</option>
                    <option value="制造业">制造业</option>
                    <option value="服务业">服务业</option>
                    <option value="其他">其他</option>
                  </select>
                </div>
                <div class="form-group">
                  <label>注册资本</label>
                  <input v-model="companyInfo.registeredCapital" type="text" placeholder="例如: 500万" />
                </div>
                <div class="form-group">
                  <label>成立日期</label>
                  <input v-model="companyInfo.establishDate" type="date" />
                </div>
                <div class="form-group">
                  <label>企业官网</label>
                  <input v-model="companyInfo.website" type="text" placeholder="请输入官网地址" />
                </div>
              </div>
            </div>

            <!-- 认证信息 -->
            <div class="form-section" :class="{ collapsed: sections.verify }">
              <div class="section-header" @click="toggleSection('verify')">
                <span class="section-title">🏢 认证信息</span>
                <span class="toggle-icon">{{ sections.verify ? '▶' : '▼' }}</span>
              </div>
              <div class="section-content">
                <div class="form-group">
                  <label>企业Logo</label>
                  <div class="upload-area">
                    <div v-if="companyInfo.companyLogo" class="preview-img">
                      <img :src="getFileUrl(companyInfo.companyLogo)" alt="logo" />
                      <button type="button" class="remove-btn" @click="companyInfo.companyLogo = ''">✕</button>
                    </div>
                    <div v-else class="upload-box" @click="triggerUpload('logo')">
                      <span class="upload-icon">📷</span>
                      <span>点击上传</span>
                    </div>
                    <input ref="logoInput" type="file" accept="image/*" style="display:none" @change="handleLogoUpload" />
                  </div>
                </div>
                <div class="form-group">
                  <label>营业执照</label>
                  <div class="upload-area">
                    <div v-if="companyInfo.businessLicense" class="preview-file">
                      <span class="file-icon">📄</span>
                      <span class="file-name">{{ getFileName(companyInfo.businessLicense) }}</span>
                      <button type="button" class="remove-btn small" @click="companyInfo.businessLicense = ''">✕</button>
                    </div>
                    <div v-else class="upload-box" @click="triggerUpload('license')">
                      <span class="upload-icon">📎</span>
                      <span>点击上传</span>
                    </div>
                    <input ref="licenseInput" type="file" accept="image/*,.pdf" style="display:none" @change="handleLicenseUpload" />
                  </div>
                  <p class="upload-tip">支持jpg/png/pdf格式</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="form-actions">
          <button type="submit" class="btn-primary" :disabled="saving">
            {{ saving ? '保存中...' : '💾 保存信息' }}
          </button>
          <button 
            v-if="companyInfo.verifyStatus === 0 || companyInfo.verifyStatus === 3"
            type="button" 
            class="btn-success"
            :disabled="submitting"
            @click="handleSubmitVerify"
          >
            {{ submitting ? '提交中...' : '✅ 提交认证' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { cityOptions } from '@/utils/dict'

const logoInput = ref<HTMLInputElement>()
const licenseInput = ref<HTMLInputElement>()
const saving = ref(false)
const submitting = ref(false)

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

// 折叠状态
const sections = reactive({
  basic: false,
  contact: false,
  detail: false,
  industry: false,
  verify: false
})

const toggleSection = (key: keyof typeof sections) => {
  sections[key] = !sections[key]
}

const companyInfo = reactive({
  companyName: '',
  companyLogo: '',
  companyType: '',
  industry: '',
  scale: '',
  registeredCapital: '',
  legalPerson: '',
  establishDate: '',
  city: '',
  website: '',
  address: '',
  description: '',
  welfare: '',
  businessLicense: '',
  verifyStatus: 0,
  contactPerson: '',
  contactPhone: '',
  contactEmail: ''
})

const getVerifyText = (status: number) => {
  const texts: Record<number, string> = { 0: '未认证', 1: '认证中', 2: '已认证', 3: '认证失败' }
  return texts[status] || '未认证'
}

const getVerifyClass = (status: number) => {
  const classes: Record<number, string> = { 0: 'tag-info', 1: 'tag-warning', 2: 'tag-success', 3: 'tag-danger' }
  return classes[status] || 'tag-info'
}

const getFileUrl = (url: string) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

const getFileName = (url: string) => {
  if (!url) return ''
  return url.split('/').pop() || '已上传文件'
}

const triggerUpload = (type: string) => {
  if (type === 'logo') logoInput.value?.click()
  else licenseInput.value?.click()
}

const handleLogoUpload = async (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (file) await uploadFile(file, 'logo')
}

const handleLicenseUpload = async (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (file) await uploadFile(file, 'license')
}

const uploadFile = async (file: File, type: string) => {
  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await request.post('/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
    if (res.code === 200) {
      if (type === 'logo') companyInfo.companyLogo = res.data.url || res.data
      else companyInfo.businessLicense = res.data.url || res.data
      showToast('上传成功', 'success')
    }
  } catch { showToast('上传失败', 'error') }
}

const loadCompanyInfo = async () => {
  try {
    const res = await request.get('/company/profile')
    if (res.code === 200 && res.data) Object.assign(companyInfo, res.data)
  } catch (e) { console.error('加载失败', e) }
}

const handleSave = async () => {
  if (!companyInfo.companyName) { showToast('请输入企业名称', 'warning'); return }
  saving.value = true
  try {
    const res = await request.post('/company/profile', companyInfo)
    if (res.code === 200) { showToast('保存成功', 'success'); loadCompanyInfo() }
    else showToast(res.message || '保存失败', 'error')
  } catch { showToast('保存失败', 'error') }
  finally { saving.value = false }
}

const handleSubmitVerify = async () => {
  if (!companyInfo.companyName) { showToast('请先填写企业名称', 'warning'); return }
  submitting.value = true
  try {
    const res = await request.post('/company/profile/verify')
    if (res.code === 200) { showToast('认证提交成功，等待审核', 'success'); loadCompanyInfo() }
    else showToast(res.message || '提交失败', 'error')
  } catch { showToast('提交失败', 'error') }
  finally { submitting.value = false }
}

onMounted(() => loadCompanyInfo())
</script>


<style scoped lang="scss">
.profile-page {
  padding: 20px;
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

.page-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  
  h2 {
    margin: 0;
    font-size: 20px;
    color: #1a1a2e;
  }
}

.verify-tag {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  
  &.tag-info { background: #f0f0f0; color: #909399; }
  &.tag-warning { background: #fdf6ec; color: #e6a23c; }
  &.tag-success { background: #f0f9eb; color: #67c23a; }
  &.tag-danger { background: #fef0f0; color: #f56c6c; }
}

.profile-form {
  padding: 24px;
}

.form-layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.form-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-section {
  border: 1px solid #e0e0e0;
  border-radius: 10px;
  overflow: hidden;
  transition: all 0.3s;
  
  &.collapsed .section-content {
    display: none;
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 18px;
  background: linear-gradient(135deg, #f8f9fa 0%, #fff 100%);
  border-bottom: 1px solid #e0e0e0;
  cursor: pointer;
  user-select: none;
  transition: background 0.2s;
  
  &:hover {
    background: #f0f9eb;
  }
  
  .section-title {
    font-size: 15px;
    font-weight: 600;
    color: #1a1a2e;
  }
  
  .toggle-icon {
    font-size: 12px;
    color: #909399;
    transition: transform 0.2s;
  }
}

.collapsed .section-header {
  border-bottom: none;
  
  .toggle-icon {
    color: #67c23a;
  }
}

.section-content {
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  label {
    display: block;
    margin-bottom: 8px;
    font-size: 14px;
    color: #606266;
    font-weight: 500;
    
    &.required::before {
      content: '*';
      color: #f56c6c;
      margin-right: 4px;
    }
  }
  
  input, select, textarea {
    width: 100%;
    padding: 11px 14px;
    border: 1px solid #dcdfe6;
    border-radius: 6px;
    font-size: 14px;
    color: #303133;
    background: #fff;
    transition: all 0.2s;
    box-sizing: border-box;
    
    &:focus {
      outline: none;
      border-color: #67c23a;
      box-shadow: 0 0 0 2px rgba(103, 194, 58, 0.1);
    }
    
    &::placeholder {
      color: #c0c4cc;
    }
  }
  
  select {
    appearance: none;
    background: #fff url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23909399' d='M2 4l4 4 4-4z'/%3E%3C/svg%3E") no-repeat right 12px center;
    cursor: pointer;
  }
  
  textarea {
    resize: vertical;
    min-height: 80px;
    line-height: 1.6;
  }
}

.upload-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.upload-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100px;
  height: 80px;
  border: 2px dashed #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  
  &:hover {
    border-color: #67c23a;
    background: #f0f9eb;
  }
  
  .upload-icon {
    font-size: 22px;
    margin-bottom: 4px;
  }
  
  span {
    font-size: 12px;
    color: #909399;
  }
}

.preview-img {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #e0e0e0;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.preview-file {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 12px;
  background: #f5f7fa;
  border-radius: 6px;
  
  .file-icon { font-size: 18px; }
  .file-name {
    font-size: 13px;
    color: #606266;
    max-width: 120px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.remove-btn {
  position: absolute;
  top: 2px;
  right: 2px;
  width: 18px;
  height: 18px;
  border: none;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  border-radius: 50%;
  font-size: 10px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &.small {
    position: static;
    background: #f56c6c;
    width: 20px;
    height: 20px;
  }
}

.upload-tip {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
}

.form-actions {
  display: flex;
  gap: 16px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
  margin-top: 24px;
}

.btn-primary, .btn-success {
  padding: 12px 32px;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  
  &:disabled { opacity: 0.6; cursor: not-allowed; }
}

.btn-primary {
  background: linear-gradient(135deg, #67c23a, #4a9c2d);
  color: #fff;
  
  &:hover:not(:disabled) {
    box-shadow: 0 4px 12px rgba(103, 194, 58, 0.4);
  }
}

.btn-success {
  background: linear-gradient(135deg, #409eff, #337ecc);
  color: #fff;
  
  &:hover:not(:disabled) {
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
  }
}

@media (max-width: 900px) {
  .form-layout {
    grid-template-columns: 1fr;
  }
}
</style>
