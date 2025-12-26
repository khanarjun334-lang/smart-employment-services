<template>
  <div class="admin-profile">
    <el-row :gutter="20">
      <!-- 左侧：用户信息卡片 -->
      <el-col :span="8">
        <el-card class="user-card">
          <div class="user-header">
            <el-avatar :size="80" class="user-avatar">
              {{ userStore.username.charAt(0).toUpperCase() }}
            </el-avatar>
            <h2 class="user-name">{{ userStore.username }}</h2>
            <el-tag class="user-tag">{{ userStore.roleName }}</el-tag>
          </div>
          <div class="user-info-list">
            <div class="info-item">
              <el-icon><Message /></el-icon>
              <span>{{ formData.email || '未设置邮箱' }}</span>
            </div>
            <div class="info-item">
              <el-icon><Phone /></el-icon>
              <span>{{ formData.phone || '未设置手机号' }}</span>
            </div>
            <div class="info-item">
              <el-icon><Calendar /></el-icon>
              <span>注册时间：2025-01-01</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧：编辑表单 -->
      <el-col :span="16">
        <!-- 基本信息 -->
        <el-card class="form-card">
          <template #header>
            <div class="card-header">
              <el-icon><User /></el-icon>
              <span>基本信息</span>
            </div>
          </template>
          
          <el-form 
            ref="formRef"
            :model="formData" 
            :rules="rules"
            label-width="80px" 
            class="profile-form"
          >
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="用户名">
                  <el-input v-model="formData.username" disabled />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="用户类型">
                  <el-input :value="userStore.roleName" disabled />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="formData.email" placeholder="请输入邮箱" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="formData.phone" placeholder="请输入手机号" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button class="save-btn" @click="handleSave" :loading="saving">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <!-- 修改密码 -->
        <el-card class="form-card">
          <template #header>
            <div class="card-header">
              <el-icon><Lock /></el-icon>
              <span>修改密码</span>
            </div>
          </template>
          
          <el-form 
            ref="passwordFormRef"
            :model="passwordData" 
            :rules="passwordRules"
            label-width="80px" 
            class="password-form"
          >
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="当前密码" prop="oldPassword">
                  <el-input 
                    v-model="passwordData.oldPassword" 
                    type="password" 
                    placeholder="请输入当前密码"
                    show-password
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="新密码" prop="newPassword">
                  <el-input 
                    v-model="passwordData.newPassword" 
                    type="password" 
                    placeholder="请输入新密码"
                    show-password
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input 
                    v-model="passwordData.confirmPassword" 
                    type="password" 
                    placeholder="请再次输入新密码"
                    show-password
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button class="save-btn" @click="handleChangePassword" :loading="changingPassword">
                修改密码
              </el-button>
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
import { User, Message, Phone, Calendar, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()

const formRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()
const saving = ref(false)
const changingPassword = ref(false)

// 表单数据
const formData = reactive({
  username: '',
  email: '',
  phone: ''
})

// 密码表单
const passwordData = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 表单验证规则
const rules: FormRules = {
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

// 密码验证规则
const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (value !== passwordData.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const res = await request.get('/auth/current-user')
    if (res.data.code === 200) {
      const data = res.data.data
      formData.username = data.username
      formData.email = data.email || ''
      formData.phone = data.phone || ''
    }
  } catch (error) {
    // 使用本地存储的数据
    formData.username = userStore.username
  }
}

// 保存修改
const handleSave = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true
      try {
        await request.put('/api/admin/profile', {
          email: formData.email,
          phone: formData.phone
        })
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      } finally {
        saving.value = false
      }
    }
  })
}

// 修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      changingPassword.value = true
      try {
        await request.put('/api/auth/change-password', {
          oldPassword: passwordData.oldPassword,
          newPassword: passwordData.newPassword
        })
        ElMessage.success('密码修改成功')
        // 清空表单
        passwordData.oldPassword = ''
        passwordData.newPassword = ''
        passwordData.confirmPassword = ''
      } catch (error) {
        ElMessage.error('密码修改失败')
      } finally {
        changingPassword.value = false
      }
    }
  })
}

onMounted(() => {
  userStore.initFromStorage()
  fetchUserInfo()
})
</script>

<style scoped>
.admin-profile {
  padding: 0;
}

.user-card {
  text-align: center;
}

.user-header {
  padding: 30px 20px;
  border-bottom: 1px solid #ebeef5;
}

.user-avatar {
  background-color: #67C23A;
  color: #fff;
  font-size: 32px;
  font-weight: 600;
}

.user-name {
  margin: 16px 0 12px;
  font-size: 20px;
  color: #1a1a2e;
}

.user-tag {
  background-color: rgba(103, 194, 58, 0.1);
  border-color: rgba(103, 194, 58, 0.2);
  color: #67C23A;
}

.user-info-list {
  padding: 20px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  color: #606266;
  font-size: 14px;
}

.info-item .el-icon {
  color: #909399;
}

.form-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #1a1a2e;
}

.card-header .el-icon {
  color: #67C23A;
}

.profile-form,
.password-form {
  padding: 10px 0;
}

.save-btn {
  background-color: #67C23A;
  border-color: #67C23A;
  color: #fff;
  padding: 10px 32px;
}

.save-btn:hover {
  background-color: #85CE61;
  border-color: #85CE61;
}

.save-btn:active {
  background-color: #529B2E;
  border-color: #529B2E;
}
</style>
