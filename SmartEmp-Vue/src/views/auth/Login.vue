<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h1>智慧就业服务平台</h1>
        <p>Smart Employment Services</p>
      </div>

      <el-tabs v-model="activeTab" class="login-tabs">
        <!-- 登录标签页 -->
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" class="login-form">
            <el-form-item prop="username">
              <el-input 
                v-model="loginForm.username" 
                placeholder="请输入用户名"
                prefix-icon="User"
                size="large"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input 
                v-model="loginForm.password" 
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                size="large"
                show-password
              />
            </el-form-item>
            <el-form-item>
              <el-button 
                type="primary" 
                size="large" 
                class="login-button"
                :loading="loginLoading"
                @click="handleLogin"
              >
                登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 注册标签页 -->
        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" class="login-form">
            <el-form-item prop="username">
              <el-input 
                v-model="registerForm.username" 
                placeholder="请输入用户名"
                prefix-icon="User"
                size="large"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input 
                v-model="registerForm.password" 
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                size="large"
                show-password
              />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input 
                v-model="registerForm.confirmPassword" 
                type="password"
                placeholder="请确认密码"
                prefix-icon="Lock"
                size="large"
                show-password
              />
            </el-form-item>
            <el-form-item prop="email">
              <el-input 
                v-model="registerForm.email" 
                placeholder="请输入邮箱"
                prefix-icon="Message"
                size="large"
              />
            </el-form-item>
            <el-form-item prop="phone">
              <el-input 
                v-model="registerForm.phone" 
                placeholder="请输入手机号"
                prefix-icon="Phone"
                size="large"
              />
            </el-form-item>
            <el-form-item prop="registerCode">
              <el-input 
                v-model="registerForm.registerCode" 
                placeholder="请输入注册码（可选）"
                prefix-icon="Key"
                size="large"
              />
              <div class="register-code-tips">
                <p>注册码说明：</p>
                <p>• 求职者：SEEKER-XXX 或留空</p>
                <p>• 企业：COMPANY-XXX</p>
                <p>• 高校：UNIV-XXX</p>
                <p>• 管理员：ADMIN-XXX</p>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button 
                type="success" 
                size="large" 
                class="login-button"
                :loading="registerLoading"
                @click="handleRegister"
              >
                注册
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const activeTab = ref('login')
const loginLoading = ref(false)
const registerLoading = ref(false)
const loginFormRef = ref<FormInstance>()
const registerFormRef = ref<FormInstance>()

// 登录表单
const loginForm = reactive({
  username: '',
  password: ''
})

// 注册表单
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  phone: '',
  registerCode: ''
})

// 登录表单验证规则
const loginRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 注册表单验证规则
const registerRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

// 登录
const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loginLoading.value = true
      try {
        const response = await axios.post('http://localhost:8080/api/auth/login', loginForm)
        
        if (response.data.code === 200) {
          const { token, userId, username, userType } = response.data.data
          
          // 保存登录信息到 localStorage
          localStorage.setItem('token', token)
          localStorage.setItem('userId', userId)
          localStorage.setItem('username', username)
          localStorage.setItem('userType', userType)
          
          ElMessage.success('登录成功')
          
          // 根据用户类型跳转到对应页面
          // 1: 求职者, 2: 企业, 3: 高校, 4: 管理员
          switch (userType) {
            case 4: // 管理员
              router.push('/admin/system/user')
              break
            case 1: // 求职者
              router.push('/seeker/jobs')
              break
            case 2: // 企业
              router.push('/company/positions')
              break
            case 3: // 高校
              router.push('/university/dashboard')
              break
            default:
              router.push('/')
          }
        } else {
          ElMessage.error(response.data.message || '登录失败')
        }
      } catch (error: any) {
        console.error('登录失败：', error)
        ElMessage.error(error.response?.data?.message || '登录失败，请检查用户名和密码')
      } finally {
        loginLoading.value = false
      }
    }
  })
}

// 注册
const handleRegister = async () => {
  if (!registerFormRef.value) return

  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      registerLoading.value = true
      try {
        const response = await axios.post('http://localhost:8080/api/auth/register', {
          username: registerForm.username,
          password: registerForm.password,
          email: registerForm.email,
          phone: registerForm.phone,
          registerCode: registerForm.registerCode || undefined
        })
        
        if (response.data.code === 200) {
          ElMessage.success('注册成功，请登录')
          activeTab.value = 'login'
          // 清空注册表单
          registerFormRef.value?.resetFields()
        } else {
          ElMessage.error(response.data.message || '注册失败')
        }
      } catch (error: any) {
        console.error('注册失败：', error)
        ElMessage.error(error.response?.data?.message || '注册失败')
      } finally {
        registerLoading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #1a1a2e;
  position: relative;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(103, 194, 58, 0.15) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(103, 194, 58, 0.1) 0%, transparent 50%);
  pointer-events: none;
}

.login-box {
  width: 450px;
  background: white;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 1;
  border-top: 4px solid #67C23A;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h1 {
  font-size: 28px;
  color: #1a1a2e;
  margin-bottom: 10px;
  font-weight: 600;
}

.login-header p {
  font-size: 14px;
  color: #67C23A;
  font-weight: 500;
  letter-spacing: 1px;
}

.login-tabs {
  margin-bottom: 20px;
}

.login-form {
  margin-top: 20px;
}

.login-button {
  width: 100%;
  margin-top: 10px;
  height: 44px;
  font-size: 16px;
}

.register-code-tips {
  margin-top: 8px;
  padding: 10px;
  background: rgba(103, 194, 58, 0.08);
  border-radius: 6px;
  font-size: 12px;
  color: #606266;
  border-left: 3px solid #67C23A;
}

.register-code-tips p {
  margin: 4px 0;
}

.register-code-tips p:first-child {
  font-weight: bold;
  margin-bottom: 6px;
  color: #1a1a2e;
}

:deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 500;
}

:deep(.el-tabs__item.is-active) {
  color: #67C23A;
}

:deep(.el-tabs__active-bar) {
  background-color: #67C23A;
}

:deep(.el-input__wrapper) {
  border-radius: 6px;
}

:deep(.el-input__wrapper:focus-within) {
  box-shadow: 0 0 0 1px #67C23A inset !important;
}

:deep(.el-button--primary) {
  background-color: #67C23A;
  border-color: #67C23A;
}

:deep(.el-button--primary:hover) {
  background-color: #85CE61;
  border-color: #85CE61;
}

:deep(.el-button--success) {
  background-color: #67C23A;
  border-color: #67C23A;
}

:deep(.el-button--success:hover) {
  background-color: #85CE61;
  border-color: #85CE61;
}
</style>
