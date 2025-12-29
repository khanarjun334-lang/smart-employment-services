<template>
  <div class="seeker-layout">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-container">
        <div class="logo" @click="router.push('/seeker/home')">
          <h1>智慧就业平台</h1>
          <span class="logo-subtitle">Smart Employment</span>
        </div>
        
        <!-- 导航菜单 -->
        <nav class="nav-menu">
          <router-link to="/seeker/home" class="nav-item">首页</router-link>
          <router-link to="/seeker/jobs" class="nav-item">职位</router-link>
          <router-link to="/seeker/companies" class="nav-item">公司</router-link>
          <router-link to="/seeker/announcements" class="nav-item">招聘公告</router-link>
          <router-link to="/seeker/assessments" class="nav-item">人才测评</router-link>
          <router-link to="/seeker/collections" class="nav-item">我的收藏</router-link>
          <router-link to="/seeker/interviews" class="nav-item">面试邀约</router-link>
          <router-link to="/seeker/chat" class="nav-item message-nav">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
              消息
            </el-badge>
          </router-link>
        </nav>
        
        <!-- 右侧用户信息 -->
        <div class="header-right">
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-info">
              <el-avatar :size="32" class="user-avatar" :src="avatarUrl || undefined">
                <template v-if="!avatarUrl">{{ userStore.username.charAt(0).toUpperCase() }}</template>
              </el-avatar>
              <span class="username">{{ userStore.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="resume">
                  <el-icon><Document /></el-icon>
                  我的简历
                </el-dropdown-item>
                <el-dropdown-item command="applications">
                  <el-icon><Postcard /></el-icon>
                  投递记录
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>
    
    <!-- 主内容区 -->
    <main class="main-content">
      <router-view />
    </main>
    
    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-container">
        <div class="footer-content">
          <div class="footer-section">
            <h3>关于我们</h3>
            <p>智慧就业服务平台致力于为求职者和企业搭建高效的招聘桥梁</p>
          </div>
          <div class="footer-section">
            <h3>联系方式</h3>
            <p>电话: 400-123-4567</p>
            <p>邮箱: service@smartemp.com</p>
          </div>
          <div class="footer-section">
            <h3>帮助中心</h3>
            <p><a href="#">使用指南</a></p>
            <p><a href="#">常见问题</a></p>
          </div>
        </div>
        <div class="footer-bottom">
          <p>&copy; 2025 智慧就业服务平台 版权所有</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, User, Document, Postcard, SwitchButton, ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore, getAvatarUrl } from '@/stores/user'
import { seekerChatApi } from '@/api/chat'

const router = useRouter()
const userStore = useUserStore()
const unreadCount = ref(0)
let unreadTimer: number | null = null

// 计算头像URL
const avatarUrl = computed(() => getAvatarUrl(userStore.userInfo?.avatar))

onMounted(() => {
  userStore.initFromStorage()
  loadUnreadCount()
  // 每30秒刷新一次未读数
  unreadTimer = window.setInterval(loadUnreadCount, 30000)
})

onUnmounted(() => {
  if (unreadTimer) {
    clearInterval(unreadTimer)
  }
})

// 加载未读消息数
const loadUnreadCount = async () => {
  try {
    const res = await seekerChatApi.getUnreadCount()
    if (res.code === 200) {
      unreadCount.value = res.data || 0
    }
  } catch (e) {
    console.error('获取未读数失败', e)
  }
}

const handleCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/seeker/profile')
      break
    case 'resume':
      router.push('/seeker/resume')
      break
    case 'applications':
      router.push('/seeker/applications')
      break
    case 'logout':
      handleLogout()
      break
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
    userStore.logout()
    ElMessage.success('已安全退出')
    router.push('/login')
  }).catch(() => {
    // 取消退出
  })
}
</script>

<style scoped lang="scss">
.seeker-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.header {
  background-color: #1a1a2e;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  position: sticky;
  top: 0;
  z-index: 1000;
  
  .header-container {
    width: 100%;
    padding: 0 40px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 64px;
  }
  
  .logo {
    display: flex;
    align-items: baseline;
    gap: 12px;
    cursor: pointer;
    transition: opacity 0.3s;
    
    &:hover {
      opacity: 0.9;
    }
    
    h1 {
      margin: 0;
      font-size: 24px;
      color: #67c23a;
      font-weight: bold;
    }
    
    .logo-subtitle {
      font-size: 12px;
      color: #95a5a6;
    }
  }
  
  .nav-menu {
    display: flex;
    gap: 8px;
    
    .nav-item {
      padding: 8px 20px;
      color: #B8C5D6;
      text-decoration: none;
      border-radius: 4px;
      transition: all 0.3s;
      font-size: 16px;
      
      &:hover {
        background-color: rgba(103, 194, 58, 0.1);
        color: #67c23a;
      }
      
      &.router-link-active {
        background-color: #67c23a;
        color: white;
      }
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 8px 16px;
      border-radius: 20px;
      cursor: pointer;
      transition: all 0.3s;
      color: #B8C5D6;
      
      &:hover {
        background-color: rgba(103, 194, 58, 0.1);
        color: #67c23a;
      }
      
      .user-avatar {
        background-color: #67c23a;
        color: #fff;
        font-weight: 600;
      }
      
      .username {
        font-size: 14px;
      }
    }
  }
}

.main-content {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 24px 20px;
}

.footer {
  background-color: #1a1a2e;
  color: #B8C5D6;
  margin-top: 60px;
  
  .footer-container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 40px 20px 20px;
  }
  
  .footer-content {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 40px;
    margin-bottom: 30px;
    
    .footer-section {
      h3 {
        font-size: 16px;
        margin-bottom: 16px;
        color: #67c23a;
      }
      
      p {
        margin: 8px 0;
        font-size: 14px;
        color: #95a5a6;
        line-height: 1.6;
      }
      
      a {
        color: #95a5a6;
        text-decoration: none;
        transition: color 0.3s;
        
        &:hover {
          color: #67c23a;
        }
      }
    }
  }
  
  .footer-bottom {
    border-top: 1px solid #2C3E50;
    padding-top: 20px;
    text-align: center;
    
    p {
      margin: 0;
      font-size: 14px;
      color: #7f8c8d;
    }
  }
}

@media (max-width: 768px) {
  .header-container {
    flex-wrap: wrap;
    height: auto;
    padding: 12px 20px;
  }
  
  .nav-menu {
    order: 3;
    width: 100%;
    margin-top: 12px;
    justify-content: space-around;
  }
  
  .footer-content {
    grid-template-columns: 1fr;
    gap: 24px;
  }
}
</style>
