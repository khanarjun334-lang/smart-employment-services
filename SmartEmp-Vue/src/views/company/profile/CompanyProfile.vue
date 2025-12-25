<template>
  <div class="company-profile-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>企业信息</span>
          <el-tag v-if="companyInfo.verifyStatus === 0" type="info">未认证</el-tag>
          <el-tag v-else-if="companyInfo.verifyStatus === 1" type="warning">认证中</el-tag>
          <el-tag v-else-if="companyInfo.verifyStatus === 2" type="success">已认证</el-tag>
          <el-tag v-else-if="companyInfo.verifyStatus === 3" type="danger">认证失败</el-tag>
        </div>
      </template>

      <el-form :model="companyInfo" :rules="rules" ref="formRef" label-width="120px">
        <el-divider content-position="left">基本信息</el-divider>
        
        <el-form-item label="企业名称" prop="companyName">
          <el-input v-model="companyInfo.companyName" placeholder="请输入企业全称" />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="企业类型">
              <el-select v-model="companyInfo.companyType" placeholder="请选择" style="width: 100%">
                <el-option label="国企" value="国企" />
                <el-option label="私企" value="私企" />
                <el-option label="外企" value="外企" />
                <el-option label="合资" value="合资" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属行业">
              <el-select v-model="companyInfo.industry" placeholder="请选择" style="width: 100%">
                <el-option label="互联网/IT" value="互联网/IT" />
                <el-option label="金融" value="金融" />
                <el-option label="教育" value="教育" />
                <el-option label="制造业" value="制造业" />
                <el-option label="服务业" value="服务业" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="企业规模">
              <el-select v-model="companyInfo.scale" placeholder="请选择" style="width: 100%">
                <el-option label="0-20人" value="0-20人" />
                <el-option label="20-99人" value="20-99人" />
                <el-option label="100-499人" value="100-499人" />
                <el-option label="500-999人" value="500-999人" />
                <el-option label="1000人以上" value="1000人以上" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="注册资本">
              <el-input v-model="companyInfo.registeredCapital" placeholder="例如: 500万" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="法人代表">
              <el-input v-model="companyInfo.legalPerson" placeholder="请输入法人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="成立日期">
              <el-date-picker
                v-model="companyInfo.establishDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider content-position="left">联系信息</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所在城市">
              <el-select v-model="companyInfo.city" placeholder="请选择" style="width: 100%">
                <el-option label="北京" value="北京" />
                <el-option label="上海" value="上海" />
                <el-option label="广州" value="广州" />
                <el-option label="深圳" value="深圳" />
                <el-option label="杭州" value="杭州" />
                <el-option label="成都" value="成都" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="企业官网">
              <el-input v-model="companyInfo.website" placeholder="请输入官网地址" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="企业地址">
          <el-input v-model="companyInfo.address" placeholder="请输入详细地址" />
        </el-form-item>
        
        <el-divider content-position="left">详细信息</el-divider>
        
        <el-form-item label="企业简介">
          <el-input 
            v-model="companyInfo.description" 
            type="textarea"
            :rows="5"
            placeholder="请简要介绍企业情况"
          />
        </el-form-item>
        
        <el-form-item label="企业福利">
          <el-input 
            v-model="companyInfo.welfare" 
            type="textarea"
            :rows="3"
            placeholder="例如: 五险一金、带薪年假、员工旅游等"
          />
        </el-form-item>
        
        <el-divider content-position="left">认证信息</el-divider>
        
        <el-form-item label="营业执照">
          <el-upload
            class="upload-demo"
            action="http://localhost:8090/api/upload"
            :on-success="handleUploadSuccess"
            :limit="1"
          >
            <el-button size="small" type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">只能上传jpg/png文件,且不超过5MB</div>
            </template>
          </el-upload>
          <div v-if="companyInfo.businessLicense" class="uploaded-file">
            <span>{{ companyInfo.businessLicense }}</span>
          </div>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存信息</el-button>
          <el-button 
            v-if="companyInfo.verifyStatus === 0 || companyInfo.verifyStatus === 3"
            type="success" 
            @click="handleSubmitVerify"
          >
            提交认证
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const formRef = ref()
const companyInfo = reactive({
  companyName: '',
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
  verifyStatus: 0
})

const rules = {
  companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }]
}

// 加载企业信息
const loadCompanyInfo = async () => {
  try {
    const response = await axios.get('http://localhost:8090/api/company/profile')
    
    if (response.data.code === 200 && response.data.data) {
      Object.assign(companyInfo, response.data.data)
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '加载失败')
  }
}

// 保存信息
const handleSave = async () => {
  await formRef.value.validate()
  
  try {
    const response = await axios.post('http://localhost:8090/api/company/profile', companyInfo)
    
    if (response.data.code === 200) {
      ElMessage.success('保存成功')
      loadCompanyInfo()
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '保存失败')
  }
}

// 提交认证
const handleSubmitVerify = async () => {
  await formRef.value.validate()
  
  try {
    const response = await axios.post('http://localhost:8090/api/company/profile/verify')
    
    if (response.data.code === 200) {
      ElMessage.success('认证提交成功,等待审核')
      loadCompanyInfo()
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '提交失败')
  }
}

// 上传成功
const handleUploadSuccess = (response: any) => {
  if (response.code === 200) {
    companyInfo.businessLicense = response.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error('上传失败')
  }
}

onMounted(() => {
  loadCompanyInfo()
})
</script>

<style scoped lang="scss">
.company-profile-page {
  padding: 20px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .uploaded-file {
    margin-top: 8px;
    color: #606266;
  }
}
</style>
