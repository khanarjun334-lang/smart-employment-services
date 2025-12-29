<template>
  <div class="university-profile">
    <!-- 认证状态提示 -->
    <el-alert 
      v-if="formData.verifyStatus === 0" 
      type="warning" 
      title="您的高校尚未认证，请完善信息后提交认证申请"
      :closable="false"
      show-icon
      class="verify-alert"
    />
    <el-alert 
      v-else-if="formData.verifyStatus === 1" 
      type="info" 
      title="认证申请已提交，请等待管理员审核"
      :closable="false"
      show-icon
      class="verify-alert"
    />
    <el-alert 
      v-else-if="formData.verifyStatus === 3" 
      type="error" 
      :title="`认证未通过：${formData.verifyRemark || '请检查提交的信息是否正确'}`"
      :closable="false"
      show-icon
      class="verify-alert"
    />

    <el-card shadow="never" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>高校信息</span>
          <div class="header-actions">
            <el-tag :type="getVerifyStatusType(formData.verifyStatus)" size="large">
              {{ getVerifyStatusName(formData.verifyStatus) }}
            </el-tag>
            <el-button v-if="!editing && formData.verifyStatus !== 1" type="primary" @click="editing = true">
              编辑信息
            </el-button>
            <template v-if="editing">
              <el-button @click="cancelEdit">取消</el-button>
              <el-button type="primary" @click="saveProfile">保存</el-button>
            </template>
          </div>
        </div>
      </template>

      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px" :disabled="!editing">
        <!-- 基本信息 -->
        <div class="section-title">基本信息</div>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="学校名称" prop="universityName">
              <el-input v-model="formData.universityName" placeholder="请输入学校名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学校代码" prop="universityCode">
              <el-input v-model="formData.universityCode" placeholder="请输入学校代码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学校类型" prop="universityType">
              <el-select v-model="formData.universityType" placeholder="请选择" style="width: 100%">
                <el-option label="985高校" value="985" />
                <el-option label="211高校" value="211" />
                <el-option label="普通本科" value="普通本科" />
                <el-option label="专科院校" value="专科" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在省份">
              <el-input v-model="formData.province" placeholder="请输入省份" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在城市">
              <el-input v-model="formData.city" placeholder="请输入城市" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学校官网">
              <el-input v-model="formData.website" placeholder="请输入官网地址" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="学校地址">
              <el-input v-model="formData.address" placeholder="请输入详细地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 联系信息 -->
        <div class="section-title">联系信息</div>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="formData.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="学校简介">
              <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入学校简介" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 认证材料 -->
        <div class="section-title">认证材料</div>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="学校Logo">
              <div class="upload-wrapper">
                <el-upload
                  class="avatar-uploader"
                  action="http://localhost:8080/api/upload/image"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :on-success="(res: any) => handleUploadSuccess(res, 'logo')"
                  :disabled="!editing"
                  accept="image/*"
                >
                  <img v-if="formData.logo" :src="getFileUrl(formData.logo)" class="upload-preview" />
                  <div v-else class="upload-placeholder">
                    <el-icon><Plus /></el-icon>
                    <span>上传Logo</span>
                  </div>
                </el-upload>
                <el-button v-if="formData.logo && editing" type="danger" link size="small" @click="formData.logo = ''">删除</el-button>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="办学许可证" prop="licenseCert">
              <div class="upload-wrapper">
                <el-upload
                  class="avatar-uploader"
                  action="http://localhost:8080/api/upload/image"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :on-success="(res: any) => handleUploadSuccess(res, 'licenseCert')"
                  :disabled="!editing"
                  accept="image/*"
                >
                  <img v-if="formData.licenseCert" :src="getFileUrl(formData.licenseCert)" class="upload-preview" />
                  <div v-else class="upload-placeholder">
                    <el-icon><Plus /></el-icon>
                    <span>上传许可证</span>
                  </div>
                </el-upload>
                <el-button v-if="formData.licenseCert && editing" type="danger" link size="small" @click="formData.licenseCert = ''">删除</el-button>
              </div>
              <div class="upload-tip">请上传办学许可证或相关资质证明</div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <!-- 提交认证按钮 -->
      <div class="submit-section" v-if="formData.verifyStatus === 0 || formData.verifyStatus === 3">
        <el-divider />
        <el-button type="success" size="large" @click="submitVerify" :loading="submitting">
          <el-icon><Check /></el-icon>
          提交认证申请
        </el-button>
        <p class="submit-tip">提交后请等待管理员审核，审核通过后即可使用学生管理等功能</p>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Check } from '@element-plus/icons-vue'
import request from '@/utils/request'

const editing = ref(false)
const loading = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const originalData = ref<any>({})

const formData = reactive({
  universityName: '',
  universityCode: '',
  universityType: '',
  province: '',
  city: '',
  address: '',
  website: '',
  contactPerson: '',
  contactPhone: '',
  description: '',
  logo: '',
  licenseCert: '',
  verifyStatus: 0,
  verifyRemark: ''
})

const formRules: FormRules = {
  universityName: [{ required: true, message: '请输入学校名称', trigger: 'blur' }],
  universityCode: [{ required: true, message: '请输入学校代码', trigger: 'blur' }],
  universityType: [{ required: true, message: '请选择学校类型', trigger: 'change' }],
  contactPerson: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

const getVerifyStatusName = (s: number) => ({ 0: '未认证', 1: '认证中', 2: '已认证', 3: '认证失败' }[s] || '未知')
const getVerifyStatusType = (s: number) => ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[s] || '')

const getFileUrl = (url: string) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

const handleUploadSuccess = (res: any, field: 'logo' | 'licenseCert') => {
  if (res.code === 200 && res.data) {
    // 上传接口返回 { url: string, name: string }
    (formData as any)[field] = res.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const loadProfile = async () => {
  loading.value = true
  try {
    const res = await request.get('/university/profile')
    if (res.code === 200 && res.data) {
      Object.assign(formData, res.data)
      originalData.value = { ...res.data }
    }
  } catch (e: any) {
    // 错误已由request拦截器处理
  } finally {
    loading.value = false
  }
}

const cancelEdit = () => {
  Object.assign(formData, originalData.value)
  editing.value = false
}

const saveProfile = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await request.put('/university/profile', formData)
      ElMessage.success('保存成功')
      originalData.value = { ...formData }
      editing.value = false
    } catch (e: any) {
      // 错误已由request拦截器处理
    }
  })
}

const submitVerify = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.warning('请先完善必填信息')
      editing.value = true
      return
    }
    
    if (!formData.licenseCert) {
      ElMessage.warning('请上传办学许可证')
      editing.value = true
      return
    }
    
    try {
      await ElMessageBox.confirm(
        '确定要提交认证申请吗？提交后信息将进入审核状态，审核期间无法修改。',
        '提交认证',
        { confirmButtonText: '确定提交', cancelButtonText: '取消', type: 'info' }
      )
      
      submitting.value = true
      await request.put('/university/profile', formData)
      const res = await request.post('/university/submit-verify')
      if (res.code === 200) {
        ElMessage.success('认证申请已提交，请等待审核')
        loadProfile()
      }
    } catch (e: any) {
      // 用户取消或错误已处理
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => loadProfile())
</script>

<style scoped lang="scss">
.university-profile {
  .verify-alert {
    margin-bottom: 16px;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .header-actions {
      display: flex;
      align-items: center;
      gap: 12px;
    }
  }
  
  .section-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin: 16px 0 12px;
    padding-left: 10px;
    border-left: 3px solid #67C23A;
    
    &:first-of-type {
      margin-top: 0;
    }
  }
  
  .upload-wrapper {
    display: inline-flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }
  
  .avatar-uploader {
    :deep(.el-upload) {
      border: 1px dashed #dcdfe6;
      border-radius: 6px;
      cursor: pointer;
      overflow: hidden;
      transition: border-color 0.3s;
      
      &:hover {
        border-color: #67C23A;
      }
    }
  }
  
  .upload-preview {
    width: 120px;
    height: 120px;
    object-fit: contain;
    background: #f5f7fa;
  }
  
  .upload-placeholder {
    width: 120px;
    height: 120px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 6px;
    color: #909399;
    background: #fafafa;
    
    .el-icon {
      font-size: 24px;
    }
    
    span {
      font-size: 12px;
    }
  }
  
  .upload-tip {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }
  
  .submit-section {
    text-align: center;
    padding: 10px 0 0;
    
    .el-divider {
      margin: 16px 0;
    }
    
    .submit-tip {
      margin-top: 10px;
      font-size: 13px;
      color: #909399;
    }
  }
}
</style>
