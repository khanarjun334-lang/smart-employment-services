<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside width="200px" class="sidebar">
      <div class="logo">
        <h2>{{ logoText }}</h2>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        class="el-menu-vertical"
        background-color="#1a1a2e"
        text-color="#B8C5D6"
        active-text-color="#67C23A"
      >
        <!-- 管理员菜单 -->
        <template v-if="userStore.isAdmin">
          <!-- 仪表盘 -->
          <el-menu-item index="/admin/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据看板</span>
          </el-menu-item>
          
          <el-sub-menu index="1">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/admin/system/user">用户管理</el-menu-item>
            <el-menu-item index="/admin/system/role">角色管理</el-menu-item>
            <el-menu-item index="/admin/system/permission">权限管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="2">
            <template #title>
              <el-icon><User /></el-icon>
              <span>求职者管理</span>
            </template>
            <el-menu-item index="/admin/seeker/list">求职者列表</el-menu-item>
            <el-menu-item index="/admin/seeker/resume">简历管理</el-menu-item>
            <el-menu-item index="/admin/seeker/resume-template">简历模板</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="3">
            <template #title>
              <el-icon><OfficeBuilding /></el-icon>
              <span>企业管理</span>
            </template>
            <el-menu-item index="/admin/company/list">企业列表</el-menu-item>
            <el-menu-item index="/admin/company/verify">认证审核</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="4">
            <template #title>
              <el-icon><Briefcase /></el-icon>
              <span>职位管理</span>
            </template>
            <el-menu-item index="/admin/job/position">职位列表</el-menu-item>
            <el-menu-item index="/admin/job/category">职位分类</el-menu-item>
            <el-menu-item index="/admin/job/application">投递记录</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="5">
            <template #title>
              <el-icon><School /></el-icon>
              <span>高校管理</span>
            </template>
            <el-menu-item index="/admin/university/list">高校列表</el-menu-item>
            <el-menu-item index="/admin/university/verify">高校认证</el-menu-item>
            <el-menu-item index="/admin/university/employment">就业统计</el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/admin/announcement">
            <el-icon><Bell /></el-icon>
            <span>公告管理</span>
          </el-menu-item>
        </template>

        <!-- 求职者菜单 -->
        <template v-else-if="userStore.isSeeker">
          <el-menu-item index="/seeker/jobs">
            <el-icon><Briefcase /></el-icon>
            <span>职位搜索</span>
          </el-menu-item>
          <el-menu-item index="/seeker/resume">
            <el-icon><Document /></el-icon>
            <span>我的简历</span>
          </el-menu-item>
          <el-menu-item index="/seeker/applications">
            <el-icon><Postcard /></el-icon>
            <span>我的投递</span>
          </el-menu-item>
        </template>

        <!-- 企业菜单 -->
        <template v-else-if="userStore.isCompany">
          <el-menu-item index="/company/profile">
            <el-icon><OfficeBuilding /></el-icon>
            <span>企业信息</span>
          </el-menu-item>
          <el-menu-item index="/company/positions">
            <el-icon><Position /></el-icon>
            <span>职位管理</span>
          </el-menu-item>
          <el-menu-item index="/company/applications">
            <el-icon><Document /></el-icon>
            <span>收到的简历</span>
          </el-menu-item>
        </template>

        <!-- 高校菜单 -->
        <template v-else-if="userStore.isUniversity">
          <el-menu-item index="/university/dashboard">
            <el-icon><School /></el-icon>
            <span>数据看板</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部栏 -->
      <el-header class="header">
        <div class="header-content">
          <span class="title">{{ systemTitle }}</span>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" class="user-avatar">
                {{ userStore.username.charAt(0).toUpperCase() }}
              </el-avatar>
              <span class="user-name">{{ userStore.username }}</span>
              <span class="user-role">{{ userStore.roleName }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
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
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { 
  Setting, User, OfficeBuilding, Briefcase, School, 
  Document, Position, Postcard, ArrowDown, SwitchButton, DataAnalysis, Bell
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

onMounted(() => {
  // 初始化用户信息
  userStore.initFromStorage()
})

// 根据角色计算标题
const systemTitle = computed(() => {
  if (userStore.isAdmin) return '智慧就业管理后台'
  if (userStore.isSeeker) return '求职者服务平台'
  if (userStore.isCompany) return '企业招聘平台'
  if (userStore.isUniversity) return '高校就业服务平台'
  return '智慧就业服务平台'
})

// 根据角色计算Logo文字
const logoText = computed(() => {
  if (userStore.isAdmin) return '智慧就业管理'
  if (userStore.isSeeker) return '求职者中心'
  if (userStore.isCompany) return '企业招聘'
  if (userStore.isUniversity) return '高校就业'
  return '智慧就业'
})

const handleCommand = (command: string) => {
  if (command === 'logout') {
    handleLogout()
  } else if (command === 'profile') {
    // 根据角色跳转到对应的个人中心
    if (userStore.isAdmin) {
      router.push('/admin/profile')
    } else if (userStore.isSeeker) {
      router.push('/seeker/profile')
    } else if (userStore.isCompany) {
      router.push('/company/profile')
    } else if (userStore.isUniversity) {
      router.push('/university/profile')
    }
  }
}

/**
 * 退出登录
 */
const handleLogout = () => {
  ElMessageBox.confirm(
    '确定要退出登录吗？',
    '退出确认',
    {
      confirmButtonText: '确定退出',
      cancelButtonText: '取消',
      type: 'warning',
      showClose: false  // 不显示右上角关闭按钮
    }
  ).then(() => {
    // 调用store的logout方法
    userStore.logout()
    ElMessage.success('已安全退出')
    // 跳转到登录页
    router.push('/login')
  }).catch(() => {
    // 取消退出
  })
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
  background-color: #16162a;
  border-bottom: 1px solid rgba(103, 194, 58, 0.2);
}

.logo h2 {
  margin: 0;
  font-size: 18px;
  color: #67C23A;
  font-weight: 600;
  letter-spacing: 1px;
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
}

.dropdown-icon {
  color: #909399;
  transition: transform 0.3s;
}

.user-info:hover .dropdown-icon {
  color: #67C23A;
}

.main-content {
  background-color: #f5f7fa;
  padding: 20px;
}

.el-menu-vertical {
  border: none;
}

/* 菜单项样式优化 */
:deep(.el-menu-item) {
  margin: 4px 8px;
  border-radius: 6px;
}

:deep(.el-sub-menu__title) {
  margin: 4px 8px;
  border-radius: 6px;
}
</style>
