import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

/**
 * 用户角色类型
 */
export enum UserType {
  SEEKER = 1,     // 求职者
  COMPANY = 2,    // 企业
  UNIVERSITY = 3, // 高校
  ADMIN = 4       // 管理员
}

/**
 * 用户信息接口
 */
export interface UserInfo {
  id: number
  username: string
  userType: UserType
  avatar?: string
  email?: string
  phone?: string
}

/**
 * 获取头像完整URL
 */
export function getAvatarUrl(avatar?: string): string {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return `http://localhost:8080${avatar}`
}

/**
 * 用户状态管理
 */
export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)
  
  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const userType = computed(() => userInfo.value?.userType || parseInt(localStorage.getItem('userType') || '0'))
  const username = computed(() => userInfo.value?.username || localStorage.getItem('username') || '')
  
  // 角色判断
  const isAdmin = computed(() => userType.value === UserType.ADMIN)
  const isSeeker = computed(() => userType.value === UserType.SEEKER)
  const isCompany = computed(() => userType.value === UserType.COMPANY)
  const isUniversity = computed(() => userType.value === UserType.UNIVERSITY)
  
  // 获取角色名称
  const roleName = computed(() => {
    switch (userType.value) {
      case UserType.ADMIN: return '管理员'
      case UserType.SEEKER: return '求职者'
      case UserType.COMPANY: return '企业'
      case UserType.UNIVERSITY: return '高校'
      default: return '未知'
    }
  })
  
  // 获取首页路径
  const homePath = computed(() => {
    switch (userType.value) {
      case UserType.ADMIN: return '/admin/dashboard'
      case UserType.SEEKER: return '/seeker/home'
      case UserType.COMPANY: return '/company/positions'
      case UserType.UNIVERSITY: return '/university/dashboard'
      default: return '/login'
    }
  })

  /**
   * 设置登录信息
   */
  function setLoginInfo(data: { token: string; id: number; username: string; userType: number }) {
    token.value = data.token
    userInfo.value = {
      id: data.id,
      username: data.username,
      userType: data.userType as UserType
    }
    
    // 持久化存储
    localStorage.setItem('token', data.token)
    localStorage.setItem('userId', String(data.id))
    localStorage.setItem('username', data.username)
    localStorage.setItem('userType', String(data.userType))
  }

  /**
   * 更新用户信息
   */
  function setUserInfo(info: Partial<UserInfo>) {
    if (userInfo.value) {
      userInfo.value = { ...userInfo.value, ...info }
    }
  }

  /**
   * 退出登录
   */
  function logout() {
    token.value = ''
    userInfo.value = null
    
    // 清除本地存储
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('userType')
    localStorage.removeItem('avatar')
  }

  /**
   * 初始化用户信息（从localStorage恢复）
   */
  async function initFromStorage() {
    const storedToken = localStorage.getItem('token')
    const storedUserId = localStorage.getItem('userId')
    const storedUsername = localStorage.getItem('username')
    const storedUserType = localStorage.getItem('userType')
    const storedAvatar = localStorage.getItem('avatar')
    
    if (storedToken && storedUserId && storedUsername && storedUserType) {
      token.value = storedToken
      userInfo.value = {
        id: parseInt(storedUserId),
        username: storedUsername,
        userType: parseInt(storedUserType) as UserType,
        avatar: storedAvatar || undefined
      }
      
      // 如果没有缓存头像，从API获取
      if (!storedAvatar) {
        try {
          const res: any = await request.get('/user/info')
          if (res.code === 200 && res.data?.avatar) {
            userInfo.value.avatar = res.data.avatar
            localStorage.setItem('avatar', res.data.avatar)
          }
        } catch (e) {
          console.error('获取用户头像失败', e)
        }
      }
    }
  }

  /**
   * 检查是否有权限访问指定角色的页面
   */
  function hasPermission(allowedRoles: UserType[]): boolean {
    if (!isLoggedIn.value) return false
    return allowedRoles.includes(userType.value)
  }

  return {
    // 状态
    token,
    userInfo,
    // 计算属性
    isLoggedIn,
    userType,
    username,
    isAdmin,
    isSeeker,
    isCompany,
    isUniversity,
    roleName,
    homePath,
    // 方法
    setLoginInfo,
    setUserInfo,
    logout,
    initFromStorage,
    hasPermission
  }
})
