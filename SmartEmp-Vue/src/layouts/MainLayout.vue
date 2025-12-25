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
        background-color="#2C3E50"
        text-color="#B8C5D6"
        active-text-color="#67C23A"
      >
        <!-- 管理员菜单 -->
        <template v-if="userType === 4">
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
          </el-sub-menu>

          <el-sub-menu index="3">
            <template #title>
              <el-icon><OfficeBuilding /></el-icon>
              <span>企业管理</span>
            </template>
            <el-menu-item index="/admin/company/list">企业列表</el-menu-item>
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
            <el-menu-item index="/admin/university/employment">就业统计</el-menu-item>
          </el-sub-menu>
        </template>

        <!-- 求职者菜单 -->
        <template v-else-if="userType === 1">
          <el-menu-item index="/seeker/jobs">
            <el-icon><Briefcase /></el-icon>
            <span>职位搜索</span>
          </el-menu-item>
          <el-menu-item index="/seeker/resume-manage">
            <el-icon><Document /></el-icon>
            <span>我的简历</span>
          </el-menu-item>
          <el-menu-item index="/seeker/applications">
            <el-icon><Postcard /></el-icon>
            <span>我的投递</span>
          </el-menu-item>
        </template>

        <!-- 企业菜单 -->
        <template v-else-if="userType === 2">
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

        <!-- 高校菜单(待开发) -->
        <template v-else-if="userType === 3">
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
              <el-icon><Avatar /></el-icon>
              {{ username }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Setting, User, OfficeBuilding, Briefcase, School, Avatar, Document, Position, Postcard } from '@element-plus/icons-vue'

const router = useRouter()
const username = ref('')
const userType = ref(0)

// 用户角色枚举
enum UserType {
  SEEKER = 1,
  COMPANY = 2,
  UNIVERSITY = 3,
  ADMIN = 4
}

onMounted(() => {
  // 从 localStorage 获取用户信息
  username.value = localStorage.getItem('username') || '用户'
  userType.value = parseInt(localStorage.getItem('userType') || '0')
})

// 根据角色计算标题
const systemTitle = computed(() => {
  switch (userType.value) {
    case UserType.ADMIN:
      return '后台管理系统'
    case UserType.SEEKER:
      return '求职者平台'
    case UserType.COMPANY:
      return '企业招聘平台'
    case UserType.UNIVERSITY:
      return '高校就业平台'
    default:
      return '智慧就业平台'
  }
})

// 根据角色计算Logo文字
const logoText = computed(() => {
  switch (userType.value) {
    case UserType.ADMIN:
      return '智慧就业管理'
    case UserType.SEEKER:
      return '求职者中心'
    case UserType.COMPANY:
      return '企业招聘'
    case UserType.UNIVERSITY:
      return '高校就业'
    default:
      return '智慧就业'
  }
})

const handleCommand = (command: string) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      // 清除本地存储
      localStorage.clear()
      ElMessage.success('已退出登录')
      // 跳转到登录页
      router.push('/login')
    })
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #2C3E50;
  color: #fff;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #253544;
  color: #67C23A;
  font-size: 18px;
}

.logo h2 {
  margin: 0;
  font-size: 18px;
}

.header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
}

.title {
  font-size: 18px;
  font-weight: 500;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
}

.el-menu-vertical {
  border: none;
}
</style>
