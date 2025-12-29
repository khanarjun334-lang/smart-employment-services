<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <el-icon :size="28" color="#67C23A"><School /></el-icon>
        <h2>高校就业服务</h2>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        class="el-menu-vertical"
        background-color="#1a1a2e"
        text-color="#B8C5D6"
        active-text-color="#67C23A"
      >
        <el-menu-item index="/university/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据看板</span>
        </el-menu-item>

        <el-menu-item index="/university/students">
          <el-icon><User /></el-icon>
          <span>学生管理</span>
        </el-menu-item>

        <el-menu-item index="/university/monitor">
          <el-icon><Monitor /></el-icon>
          <span>求职监控</span>
        </el-menu-item>

        <el-menu-item index="/university/cooperation">
          <el-icon><OfficeBuilding /></el-icon>
          <span>校企合作</span>
        </el-menu-item>

        <el-menu-item index="/university/announcements">
          <el-icon><Notification /></el-icon>
          <span>资讯发布</span>
        </el-menu-item>

        <el-menu-item index="/university/profile">
          <el-icon><Setting /></el-icon>
          <span>高校信息</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部栏 -->
      <el-header class="header">
        <div class="header-content">
          <span class="title">高校就业服务平台</span>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" class="user-avatar">
                {{ userStore.username.charAt(0).toUpperCase() }}
              </el-avatar>
              <span class="user-name">{{ userStore.username }}</span>
              <span class="user-role">{{ universityName || '高校用户' }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>高校信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { 
  School, DataAnalysis, User, OfficeBuilding, Monitor, Setting,
  ArrowDown, SwitchButton, Notification
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()
const universityName = ref('')

onMounted(async () => {
  userStore.initFromStorage()
  // 加载高校信息
  try {
    const res = await request.get('/university/profile')
    if (res.code === 200 && res.data) {
      universityName.value = res.data.universityName || ''
    }
  } catch (e) {
    console.error('加载高校信息失败', e)
  }
})

const handleCommand = (command: string) => {
  if (command === 'logout') {
    handleLogout()
  } else if (command === 'profile') {
    router.push('/university/profile')
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
    confirmButtonText: '确定退出',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已安全退出')
    router.push('/login')
  }).catch(() => {})
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #1a1a2e;
  color: #fff;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background-color: #16162a;
  border-bottom: 1px solid rgba(103, 194, 58, 0.2);
}

.logo h2 {
  margin: 0;
  font-size: 16px;
  color: #67C23A;
  font-weight: 600;
}

.header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  border-bottom: 2px solid #67C23A;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a2e;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px;
  border-radius: 8px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: rgba(103, 194, 58, 0.1);
}

.user-avatar {
  background-color: #67C23A;
  color: #fff;
  font-weight: 600;
}

.user-name {
  font-weight: 500;
  color: #1a1a2e;
}

.user-role {
  font-size: 12px;
  color: #67C23A;
  background-color: rgba(103, 194, 58, 0.1);
  padding: 2px 8px;
  border-radius: 10px;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-icon {
  color: #909399;
}

.main-content {
  background-color: #f5f7fa;
  padding: 20px;
}

.el-menu-vertical {
  border: none;
}

:deep(.el-menu-item) {
  margin: 4px 8px;
  border-radius: 6px;
}
</style>
