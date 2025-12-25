import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '@/layouts/MainLayout.vue'
import { ElMessage } from 'element-plus'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // 登录页面
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/auth/Login.vue'),
      meta: { title: '登录', requiresAuth: false }
    },
    // 主应用
    {
      path: '/',
      component: MainLayout,
      redirect: '/system/user',
      children: [
        // 系统管理
        {
          path: '/system/user',
          name: 'SystemUser',
          component: () => import('@/views/system/user/index.vue'),
          meta: { title: '用户管理' }
        },
        {
          path: '/system/role',
          name: 'SystemRole',
          component: () => import('@/views/system/role/index.vue'),
          meta: { title: '角色管理' }
        },
        {
          path: '/system/permission',
          name: 'SystemPermission',
          component: () => import('@/views/system/permission/index.vue'),
          meta: { title: '权限管理' }
        },
        // 求职者管理
        {
          path: '/seeker/list',
          name: 'SeekerList',
          component: () => import('@/views/seeker/list/index.vue'),
          meta: { title: '求职者列表' }
        },
        {
          path: '/seeker/resume',
          name: 'SeekerResume',
          component: () => import('@/views/seeker/resume/index.vue'),
          meta: { title: '简历管理' }
        },
        // 企业管理
        {
          path: '/company/list',
          name: 'CompanyList',
          component: () => import('@/views/company/list/index.vue'),
          meta: { title: '企业列表' }
        },
        // 职位管理
        {
          path: '/job/position',
          name: 'JobPosition',
          component: () => import('@/views/job/position/index.vue'),
          meta: { title: '职位列表' }
        },
        {
          path: '/job/category',
          name: 'JobCategory',
          component: () => import('@/views/job/category/index.vue'),
          meta: { title: '职位分类' }
        },
        {
          path: '/job/application',
          name: 'JobApplication',
          component: () => import('@/views/job/application/index.vue'),
          meta: { title: '投递记录' }
        },
        // 高校管理
        {
          path: '/university/list',
          name: 'UniversityList',
          component: () => import('@/views/university/list/index.vue'),
          meta: { title: '高校列表' }
        },
        {
          path: '/university/employment',
          name: 'UniversityEmployment',
          component: () => import('@/views/university/employment/index.vue'),
          meta: { title: '就业统计' }
        }
      ]
    }
  ]
})

// 路由守卫 - 检查登录状态
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  // 如果访问登录页面
  if (to.path === '/login') {
    // 如果已经登录，跳转到主页
    if (token) {
      next('/')
    } else {
      next()
    }
    return
  }
  
  // 其他页面需要登录
  if (!token) {
    ElMessage.warning('请先登录')
    next('/login')
  } else {
    next()
  }
})

export default router
