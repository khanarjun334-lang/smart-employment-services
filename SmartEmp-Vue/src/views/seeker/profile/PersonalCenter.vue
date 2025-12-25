<template>
  <div class="personal-center">
    <el-row :gutter="24">
      <!-- 左侧个人信息卡片 -->
      <el-col :span="8">
        <el-card class="profile-card">
          <div class="profile-header">
            <el-avatar :size="100" :src="userInfo.avatar">
              <el-icon><UserFilled /></el-icon>
            </el-avatar>
            <el-upload
              class="avatar-uploader"
              action="http://localhost:8090/api/upload"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
            >
              <el-button size="small" type="primary">更换头像</el-button>
            </el-upload>
          </div>
          
          <div class="profile-info">
            <h3>{{ userInfo.realName || '未设置姓名' }}</h3>
            <p class="username">@{{ userInfo.username }}</p>
          </div>
          
          <el-divider />
          
          <div class="profile-stats">
            <div class="stat-item">
              <div class="stat-value">{{ stats.resumeCount }}</div>
              <div class="stat-label">简历数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ stats.applicationCount }}</div>
              <div class="stat-label">投递记录</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ stats.interviewCount }}</div>
              <div class="stat-label">面试邀请</div>
            </div>
          </div>
        </el-card>
        
        <!-- 快捷入口 -->
        <el-card class="quick-actions" style="margin-top: 20px;">
          <template #header>
            <span>快捷入口</span>
          </template>
          <div class="action-list">
            <div class="action-item" @click="$router.push('/seeker/resume-manage')">
              <el-icon><Document /></el-icon>
              <span>我的简历</span>
              <el-icon class="arrow"><ArrowRight /></el-icon>
            </div>
            <div class="action-item" @click="$router.push('/seeker/applications')">
              <el-icon><Postcard /></el-icon>
              <span>投递记录</span>
              <el-icon class="arrow"><ArrowRight /></el-icon>
            </div>
            <div class="action-item" @click="$router.push('/seeker/jobs')">
              <el-icon><Search /></el-icon>
              <span>职位搜索</span>
              <el-icon class="arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧个人信息编辑 -->
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>个人信息</span>
          </template>
          
          <el-form 
            ref="formRef" 
            :model="form" 
            :rules="rules" 
            label-width="100px"
            class="info-form"
          >
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="form.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker 
                v-model="form.birthDate" 
                type="date" 
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
            
            <el-form-item label="手机号码" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号码" />
            </el-form-item>
            
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
            
            <el-form-item label="最高学历" prop="education">
              <el-select v-model="form.education" placeholder="请选择学历">
                <el-option label="高中" value="高中" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="工作年限" prop="workYears">
              <el-select v-model="form.workYears" placeholder="请选择工作年限">
                <el-option label="应届生" value="应届生" />
                <el-option label="1年以下" value="1年以下" />
                <el-option label="1-3年" value="1-3年" />
                <el-option label="3-5年" value="3-5年" />
                <el-option label="5-10年" value="5-10年" />
                <el-option label="10年以上" value="10年以上" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="求职状态" prop="jobStatus">
              <el-select v-model="form.jobStatus" placeholder="请选择求职状态">
                <el-option label="在职-考虑机会" :value="1" />
                <el-option label="在职-暂不考虑" :value="2" />
                <el-option label="离职-随时到岗" :value="3" />
                <el-option label="应届毕业生" :value="4" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="期望城市" prop="expectedCity">
              <el-select v-model="form.expectedCity" placeholder="请选择期望城市" multiple>
                <el-option label="北京" value="北京" />
                <el-option label="上海" value="上海" />
                <el-option label="广州" value="广州" />
                <el-option label="深圳" value="深圳" />
                <el-option label="杭州" value="杭州" />
                <el-option label="成都" value="成都" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="期望薪资" prop="expectedSalary">
              <el-input v-model="form.expectedSalary" placeholder="例如: 10k-15k" />
            </el-form-item>
            
            <el-form-item label="个人优势" prop="advantage">
              <el-input 
                v-model="form.advantage" 
                type="textarea" 
                :rows="4"
                placeholder="请简要描述您的个人优势、技能特长等"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleSubmit" :loading="loading">
                保存信息
              </el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { UserFilled, Document, Postcard, Search, ArrowRight } from '@element-plus/icons-vue'
import axios from 'axios'

const formRef = ref<FormInstance>()
const loading = ref(false)

// 用户基本信息
const userInfo = reactive({
  username: '',
  realName: '',
  avatar: ''
})

// 统计数据
const stats = reactive({
  resumeCount: 0,
  applicationCount: 0,
  interviewCount: 0
})

// 表单数据
const form = reactive({
  realName: '',
  gender: 1,
  birthDate: '',
  phone: '',
  email: '',
  education: '',
  workYears: '',
  jobStatus: 1,
  expectedCity: [] as string[],
  expectedSalary: '',
  advantage: ''
})

// 表单验证规则
const rules: FormRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const userId = localStorage.getItem('userId')
    const response = await axios.get(`http://localhost:8090/api/seeker/profile/${userId}`)
    
    if (response.data.code === 200) {
      const data = response.data.data
      Object.assign(userInfo, data)
      Object.assign(form, data)
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const userId = localStorage.getItem('userId')
    const response = await axios.get(`http://localhost:8090/api/seeker/stats/${userId}`)
    
    if (response.data.code === 200) {
      Object.assign(stats, response.data.data)
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 头像上传成功
const handleAvatarSuccess = (response: any) => {
  if (response.code === 200) {
    userInfo.avatar = response.data.url
    ElMessage.success('头像更新成功')
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const userId = localStorage.getItem('userId')
        const response = await axios.put(`http://localhost:8090/api/seeker/profile/${userId}`, form)
        
        if (response.data.code === 200) {
          ElMessage.success('保存成功')
          loadUserInfo()
        }
      } catch (error) {
        console.error('保存失败:', error)
        ElMessage.error('保存失败')
      } finally {
        loading.value = false
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
  loadUserInfo()
}

onMounted(() => {
  userInfo.username = localStorage.getItem('username') || ''
  loadUserInfo()
  loadStats()
})
</script>

<style scoped lang="scss">
.personal-center {
  .profile-card {
    .profile-header {
      text-align: center;
      
      .avatar-uploader {
        margin-top: 16px;
      }
    }
    
    .profile-info {
      text-align: center;
      margin-top: 16px;
      
      h3 {
        margin: 0 0 8px 0;
        font-size: 20px;
        color: #303133;
      }
      
      .username {
        margin: 0;
        font-size: 14px;
        color: #909399;
      }
    }
    
    .profile-stats {
      display: flex;
      justify-content: space-around;
      
      .stat-item {
        text-align: center;
        
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #409eff;
          margin-bottom: 8px;
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }
  
  .quick-actions {
    .action-list {
      .action-item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          background-color: #f5f7fa;
        }
        
        &:not(:last-child) {
          margin-bottom: 8px;
        }
        
        span {
          flex: 1;
          font-size: 14px;
          color: #606266;
        }
        
        .arrow {
          color: #c0c4cc;
        }
      }
    }
  }
  
  .info-form {
    max-width: 600px;
  }
}
</style>
