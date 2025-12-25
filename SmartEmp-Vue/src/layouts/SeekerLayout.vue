<template>
  <div class="seeker-layout">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-container">
        <div class="logo">
          <h1>智慧就业平台</h1>
          <span class="logo-subtitle">Smart Employment</span>
        </div>
        
        <!-- 导航菜单 -->
        <nav class="nav-menu">
          <router-link to="/seeker/home" class="nav-item">首页</router-link>
          <router-link to="/seeker/jobs" class="nav-item">职位</router-link>
          <router-link to="/seeker/companies" class="nav-item">公司</router-link>
          <router-link to="/seeker/announcements" class="nav-item">招聘公告</router-link>
        </nav>
        
        <!-- 右侧用户信息 -->
        <div class="header-right">
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-info">
              <el-avatar :size="32" :icon="UserFilled" />
              <span class="username">{{ username }}</span>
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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UserFilled, ArrowDown, User, Document, Postcard, SwitchButton } from '@element-plus/icons-vue'

const router = useRouter()
const username = ref('')

onMounted(() => {
  username.value = localStorage.getItem('username') || '求职者'
})

const handleCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/seeker/profile')
      break
    case 'resume':
      router.push('/seeker/resume-manage')
      break
    case 'applications':
      router.push('/seeker/applications')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.clear()
        ElMessage.success('已退出登录')
        router.push('/login')
      })
      break
  }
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
  background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
  
  .header-container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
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
      color: #ecf0f1;
      text-decoration: none;
      border-radius: 4px;
      transition: all 0.3s;
      font-size: 16px;
      
      &:hover {
        background-color: rgba(255, 255, 255, 0.1);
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
      gap: 8px;
      padding: 8px 16px;
      border-radius: 20px;
      cursor: pointer;
      transition: all 0.3s;
      color: #ecf0f1;
      
      &:hover {
        background-color: rgba(255, 255, 255, 0.1);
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
  background-color: #2c3e50;
  color: #ecf0f1;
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
        
        &:hover {
          color: #67c23a;
        }
      }
    }
  }
  
  .footer-bottom {
    border-top: 1px solid #34495e;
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
