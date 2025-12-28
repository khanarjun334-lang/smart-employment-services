<template>
  <div class="personal-center">
    <el-row :gutter="24">
      <!-- 左侧个人信息卡片 -->
      <el-col :span="8">
        <el-card class="profile-card">
          <div class="profile-header">
            <el-avatar :size="100" :src="avatarFullUrl">
              <el-icon><UserFilled /></el-icon>
            </el-avatar>
            <el-upload
              class="avatar-uploader"
              action="http://localhost:8080/api/upload/image"
              :headers="uploadHeaders"
              name="file"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :on-error="handleAvatarError"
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
            <div class="action-item" @click="$router.push('/seeker/resume')">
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
                <el-option label="1年以内" value="1年以内" />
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
                <el-option label="武汉" value="武汉" />
                <el-option label="南京" value="南京" />
                <el-option label="西安" value="西安" />
                <el-option label="苏州" value="苏州" />
                <el-option label="天津" value="天津" />
                <el-option label="重庆" value="重庆" />
                <el-option label="长沙" value="长沙" />
                <el-option label="郑州" value="郑州" />
                <el-option label="青岛" value="青岛" />
                <el-option label="大连" value="大连" />
                <el-option label="厦门" value="厦门" />
                <el-option label="宁波" value="宁波" />
                <el-option label="东莞" value="东莞" />
                <el-option label="佛山" value="佛山" />
                <el-option label="合肥" value="合肥" />
                <el-option label="福州" value="福州" />
                <el-option label="济南" value="济南" />
                <el-option label="沈阳" value="沈阳" />
                <el-option label="哈尔滨" value="哈尔滨" />
                <el-option label="长春" value="长春" />
                <el-option label="昆明" value="昆明" />
                <el-option label="南宁" value="南宁" />
                <el-option label="贵阳" value="贵阳" />
                <el-option label="海口" value="海口" />
                <el-option label="珠海" value="珠海" />
                <el-option label="无锡" value="无锡" />
                <el-option label="常州" value="常州" />
                <el-option label="温州" value="温州" />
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { UserFilled, Document, Postcard, Search, ArrowRight } from '@element-plus/icons-vue'
import request from '@/utils/request'

const formRef = ref<FormInstance>()
const loading = ref(false)

// 上传头像需要的 headers (携带 token)
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

// 头像完整URL
const avatarFullUrl = computed(() => {
  if (!userInfo.avatar) return ''
  // 如果已经是完整URL则直接返回
  if (userInfo.avatar.startsWith('http')) return userInfo.avatar
  // 否则拼接后端地址
  return `http://localhost:8080${userInfo.avatar}`
})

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
    const response = await request.get('/seeker/profile')
    
    if (response.code === 200 && response.data) {
      const data = response.data
      // 更新用户信息显示
      userInfo.realName = data.realName || ''
      // 更新表单数据
      form.realName = data.realName || ''
      form.gender = data.gender || 1
      form.birthDate = data.birthday || ''
      form.phone = data.phone || ''
      form.email = data.email || ''
      form.education = data.education || ''
      form.workYears = data.workYears || ''
      form.jobStatus = data.jobStatus || 1
      form.expectedCity = data.expectedCity ? data.expectedCity.split(',') : []
      form.expectedSalary = data.expectedSalaryMin && data.expectedSalaryMax 
        ? `${data.expectedSalaryMin}k-${data.expectedSalaryMax}k` 
        : ''
      form.advantage = data.selfIntroduction || ''
    }
    
    // 加载用户头像
    const userResponse = await request.get('/user/info')
    if (userResponse.code === 200 && userResponse.data) {
      userInfo.avatar = userResponse.data.avatar || ''
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const userId = localStorage.getItem('userId')
    const response = await request.get(`/seeker/stats/${userId}`)
    
    if (response.code === 200) {
      Object.assign(stats, response.data)
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 头像上传成功
const handleAvatarSuccess = async (response: any) => {
  if (response.code === 200 && response.data) {
    const avatarUrl = response.data.url
    userInfo.avatar = avatarUrl
    
    // 更新用户头像到数据库
    try {
      await request.put('/user/info', { avatar: avatarUrl })
      ElMessage.success('头像更新成功')
    } catch (error) {
      console.error('保存头像失败:', error)
      ElMessage.warning('头像已上传，但保存失败')
    }
  } else {
    ElMessage.error(response.message || '头像上传失败')
  }
}

// 头像上传失败
const handleAvatarError = (error: any) => {
  console.error('头像上传错误:', error)
  ElMessage.error('头像上传失败，请重试')
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 解析期望薪资 - 支持多种格式: "20k", "10-15k", "10k-15k", "10000-15000"
        let expectedSalaryMin: number | null = null
        let expectedSalaryMax: number | null = null
        if (form.expectedSalary) {
          const salary = form.expectedSalary.trim()
          // 格式1: 10k-15k 或 10-15k 或 10-15
          const rangeMatch = salary.match(/(\d+)k?\s*-\s*(\d+)k?/i)
          if (rangeMatch) {
            expectedSalaryMin = parseFloat(rangeMatch[1])
            expectedSalaryMax = parseFloat(rangeMatch[2])
          } else {
            // 格式2: 单个数字如 20k 或 20
            const singleMatch = salary.match(/(\d+)k?/i)
            if (singleMatch) {
              expectedSalaryMin = parseFloat(singleMatch[1])
              expectedSalaryMax = parseFloat(singleMatch[1])
            }
          }
        }
        
        console.log('期望薪资:', form.expectedSalary, '解析结果:', expectedSalaryMin, expectedSalaryMax)
        
        const submitData = {
          realName: form.realName,
          gender: form.gender,
          birthday: form.birthDate,
          phone: form.phone,
          email: form.email,
          education: form.education,
          workYears: form.workYears,
          jobStatus: form.jobStatus,
          expectedCity: Array.isArray(form.expectedCity) ? form.expectedCity.join(',') : form.expectedCity,
          expectedSalaryMin: expectedSalaryMin,
          expectedSalaryMax: expectedSalaryMax,
          selfIntroduction: form.advantage
        }
        
        console.log('提交数据:', submitData)
        
        const response = await request.put('/seeker/profile', submitData)
        
        if (response.code === 200) {
          ElMessage.success('保存成功')
          loadUserInfo()
        } else {
          ElMessage.error(response.message || '保存失败')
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
  max-width: 100%;
  
  // 覆盖 el-row 的 gutter
  :deep(.el-row) {
    margin-left: 0 !important;
    margin-right: 0 !important;
  }
  
  :deep(.el-col) {
    padding-left: 12px !important;
    padding-right: 12px !important;
  }
  
  .profile-card {
    border-radius: 12px;
    border: none;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    
    .profile-header {
      text-align: center;
      padding-top: 20px;
      
      :deep(.el-avatar) {
        background-color: #1a1a2e;
        border: 3px solid #67C23A;
      }
      
      .avatar-uploader {
        margin-top: 16px;
        
        :deep(.el-button) {
          background-color: #67C23A;
          border-color: #67C23A;
          color: #fff;
          
          &:hover {
            background-color: #85CE61;
            border-color: #85CE61;
          }
        }
      }
    }
    
    .profile-info {
      text-align: center;
      margin-top: 16px;
      
      h3 {
        margin: 0 0 8px 0;
        font-size: 20px;
        color: #1a1a2e;
        font-weight: 600;
      }
      
      .username {
        margin: 0;
        font-size: 14px;
        color: #909399;
      }
    }
    
    :deep(.el-divider) {
      margin: 20px 0;
    }
    
    .profile-stats {
      display: flex;
      justify-content: space-around;
      padding: 10px 0;
      
      .stat-item {
        text-align: center;
        
        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #67C23A;
          margin-bottom: 8px;
        }
        
        .stat-label {
          font-size: 13px;
          color: #909399;
        }
      }
    }
  }
  
  .quick-actions {
    border-radius: 12px;
    border: none;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    
    :deep(.el-card__header) {
      background-color: #fafafa;
      border-bottom: 1px solid #ebeef5;
      padding: 14px 20px;
      font-weight: 600;
      color: #1a1a2e;
    }
    
    .action-list {
      .action-item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 14px 12px;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;
        
        .el-icon {
          font-size: 18px;
          color: #67C23A;
        }
        
        &:hover {
          background-color: rgba(103, 194, 58, 0.08);
          
          span {
            color: #67C23A;
          }
        }
        
        &:not(:last-child) {
          margin-bottom: 4px;
        }
        
        span {
          flex: 1;
          font-size: 14px;
          color: #606266;
          transition: color 0.3s;
        }
        
        .arrow {
          color: #c0c4cc;
          font-size: 14px;
        }
      }
    }
  }
  
  // 右侧表单卡片
  :deep(.el-card) {
    border-radius: 12px;
    border: none;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    
    .el-card__header {
      background-color: #1a1a2e;
      border-bottom: none;
      padding: 16px 20px;
      color: #fff;
      font-weight: 600;
      font-size: 16px;
      border-radius: 12px 12px 0 0;
    }
    
    .el-card__body {
      padding: 24px;
    }
  }
  
  .info-form {
    max-width: 100%;
    
    :deep(.el-form-item__label) {
      color: #1a1a2e;
      font-weight: 500;
    }
    
    :deep(.el-input__wrapper),
    :deep(.el-textarea__inner) {
      border-radius: 6px;
    }
    
    :deep(.el-select) {
      width: 100%;
    }
    
    :deep(.el-button--primary) {
      background-color: #67C23A;
      border-color: #67C23A;
      
      &:hover {
        background-color: #85CE61;
        border-color: #85CE61;
      }
    }
    
    :deep(.el-button--default) {
      border-color: #dcdfe6;
      
      &:hover {
        color: #67C23A;
        border-color: #67C23A;
        background-color: rgba(103, 194, 58, 0.05);
      }
    }
  }
}
</style>
