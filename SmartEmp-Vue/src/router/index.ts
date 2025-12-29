import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '@/layouts/MainLayout.vue'
import SeekerLayout from '@/layouts/SeekerLayout.vue'
import CompanyLayout from '@/layouts/CompanyLayout.vue'
import UniversityLayout from '@/layouts/UniversityLayout.vue'
import { ElMessage } from 'element-plus'

/**
 * 用户角色类型定义
 * 1: 求职者
 * 2: 企业
 * 3: 高校
 * 4: 管理员
 */
export enum UserType {
  SEEKER = 1,
  COMPANY = 2,
  UNIVERSITY = 3,
  ADMIN = 4
}

/**
 * 根据用户类型获取首页路径
 */
export function getHomePathByUserType(userType: number): string {
  switch (userType) {
    case UserType.ADMIN:
      return '/admin/dashboard'
    case UserType.SEEKER:
      return '/seeker/home'
    case UserType.COMPANY:
      return '/company/positions'
    case UserType.UNIVERSITY:
      return '/university/dashboard'
    default:
      return '/login'
  }
}

/**
 * 根据用户类型获取角色名称
 */
export function getRoleNameByUserType(userType: number): string {
  switch (userType) {
    case UserType.ADMIN:
      return '管理员'
    case UserType.SEEKER:
      return '求职者'
    case UserType.COMPANY:
      return '企业'
    case UserType.UNIVERSITY:
      return '高校'
    default:
      return '未知'
  }
}

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // ========== 公开页面 ==========
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/auth/Login.vue'),
      meta: { title: '登录', requiresAuth: false }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/auth/Login.vue'),
      meta: { title: '注册', requiresAuth: false }
    },
    
    // ========== 后台管理系统(仅管理员) ==========
    {
      path: '/admin',
      component: MainLayout,
      redirect: '/admin/dashboard',
      meta: { requiresAuth: true, allowedRoles: [UserType.ADMIN] },
      children: [
        {
          path: 'dashboard',
          name: 'AdminDashboard',
          component: () => import('@/views/admin/dashboard/index.vue'),
          meta: { title: '数据看板', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'profile',
          name: 'AdminProfile',
          component: () => import('@/views/admin/profile/index.vue'),
          meta: { title: '个人中心', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'system/user',
          name: 'SystemUser',
          component: () => import('@/views/system/user/index.vue'),
          meta: { title: '用户管理', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'system/role',
          name: 'SystemRole',
          component: () => import('@/views/system/role/index.vue'),
          meta: { title: '角色管理', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'system/permission',
          name: 'SystemPermission',
          component: () => import('@/views/system/permission/index.vue'),
          meta: { title: '权限管理', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'seeker/list',
          name: 'SeekerList',
          component: () => import('@/views/seeker/list/index.vue'),
          meta: { title: '求职者列表', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'seeker/resume',
          name: 'SeekerResume',
          component: () => import('@/views/seeker/resume/index.vue'),
          meta: { title: '简历管理', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'seeker/resume-template',
          name: 'ResumeTemplate',
          component: () => import('@/views/admin/resume-template/index.vue'),
          meta: { title: '简历模板', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'company/list',
          name: 'CompanyList',
          component: () => import('@/views/company/list/index.vue'),
          meta: { title: '企业列表', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'company/verify',
          name: 'CompanyVerify',
          component: () => import('@/views/company/verify/index.vue'),
          meta: { title: '认证审核', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'job/position',
          name: 'JobPosition',
          component: () => import('@/views/job/position/index.vue'),
          meta: { title: '职位列表', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'job/category',
          name: 'JobCategory',
          component: () => import('@/views/job/category/index.vue'),
          meta: { title: '职位分类', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'job/application',
          name: 'JobApplication',
          component: () => import('@/views/job/application/index.vue'),
          meta: { title: '投递记录', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'university/list',
          name: 'UniversityList',
          component: () => import('@/views/university/list/index.vue'),
          meta: { title: '高校列表', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'university/verify',
          name: 'UniversityVerify',
          component: () => import('@/views/university/verify/index.vue'),
          meta: { title: '高校认证', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'university/employment',
          name: 'UniversityEmployment',
          component: () => import('@/views/university/employment/index.vue'),
          meta: { title: '就业统计', allowedRoles: [UserType.ADMIN] }
        },
        {
          path: 'announcement',
          name: 'AnnouncementManage',
          component: () => import('@/views/admin/announcement/index.vue'),
          meta: { title: '公告管理', allowedRoles: [UserType.ADMIN] }
        }
      ]
    },
    
    // ========== 求职者端页面 ==========
    {
      path: '/seeker',
      component: SeekerLayout,
      redirect: '/seeker/home',
      meta: { requiresAuth: true, allowedRoles: [UserType.SEEKER] },
      children: [
        {
          path: 'home',
          name: 'SeekerHome',
          component: () => import('@/views/seeker/home/SeekerHome.vue'),
          meta: { title: '首页', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'jobs',
          name: 'SeekerJobs',
          component: () => import('@/views/seeker/jobs/JobSearch.vue'),
          meta: { title: '职位搜索', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'jobs/:id',
          name: 'SeekerJobDetail',
          component: () => import('@/views/seeker/jobs/JobDetail.vue'),
          meta: { title: '职位详情', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'companies',
          name: 'SeekerCompanies',
          component: () => import('@/views/seeker/companies/CompanyList.vue'),
          meta: { title: '公司列表', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'companies/:id',
          name: 'SeekerCompanyDetail',
          component: () => import('@/views/seeker/companies/CompanyDetail.vue'),
          meta: { title: '公司详情', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'announcements',
          name: 'SeekerAnnouncements',
          component: () => import('@/views/seeker/announcements/AnnouncementList.vue'),
          meta: { title: '招聘公告', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'announcements/:id',
          name: 'SeekerAnnouncementDetail',
          component: () => import('@/views/seeker/announcements/AnnouncementDetail.vue'),
          meta: { title: '公告详情', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'profile',
          name: 'SeekerProfile',
          component: () => import('@/views/seeker/profile/PersonalCenter.vue'),
          meta: { title: '个人中心', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'resume',
          name: 'SeekerResumeManage',
          component: () => import('@/views/seeker/resume/ResumeManage.vue'),
          meta: { title: '我的简历', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'resume/edit/:id',
          name: 'SeekerResumeEdit',
          component: () => import('@/views/seeker/resume/ResumeEdit.vue'),
          meta: { title: '编辑简历', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'applications',
          name: 'SeekerApplications',
          component: () => import('@/views/seeker/applications/MyApplications.vue'),
          meta: { title: '我的投递', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'chat',
          name: 'SeekerChat',
          component: () => import('@/views/seeker/chat/ChatPage.vue'),
          meta: { title: '消息', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'chat/:sessionId',
          name: 'SeekerChatSession',
          component: () => import('@/views/seeker/chat/ChatPage.vue'),
          meta: { title: '消息', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'interviews',
          name: 'SeekerInterviews',
          component: () => import('@/views/seeker/interviews/InterviewList.vue'),
          meta: { title: '面试邀约', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'assessments',
          name: 'SeekerAssessments',
          component: () => import('@/views/seeker/assessments/AssessmentList.vue'),
          meta: { title: '人才测评', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'assessments/:id',
          name: 'SeekerAssessmentDetail',
          component: () => import('@/views/seeker/assessments/AssessmentDetail.vue'),
          meta: { title: '开始测评', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'assessments/result/:resultId',
          name: 'SeekerAssessmentResult',
          component: () => import('@/views/seeker/assessments/AssessmentResult.vue'),
          meta: { title: '测评结果', allowedRoles: [UserType.SEEKER] }
        },
        {
          path: 'collections',
          name: 'SeekerCollections',
          component: () => import('@/views/seeker/collections/MyCollections.vue'),
          meta: { title: '我的收藏', allowedRoles: [UserType.SEEKER] }
        }
      ]
    },
    
    // ========== 企业端页面 ==========
    {
      path: '/company',
      component: CompanyLayout,
      redirect: '/company/positions',
      meta: { requiresAuth: true, allowedRoles: [UserType.COMPANY] },
      children: [
        {
          path: 'positions',
          name: 'CompanyPositions',
          component: () => import('@/views/company/positions/PositionManage.vue'),
          meta: { title: '职位管理', allowedRoles: [UserType.COMPANY] }
        },
        {
          path: 'applications',
          name: 'CompanyApplications',
          component: () => import('@/views/company/applications/ApplicationManage.vue'),
          meta: { title: '收到的简历', allowedRoles: [UserType.COMPANY] }
        },
        {
          path: 'talents',
          name: 'CompanyTalents',
          component: () => import('@/views/company/talents/TalentMarket.vue'),
          meta: { title: '人才市场', allowedRoles: [UserType.COMPANY] }
        },
        {
          path: 'profile',
          name: 'CompanyProfile',
          component: () => import('@/views/company/profile/CompanyProfile.vue'),
          meta: { title: '企业信息', allowedRoles: [UserType.COMPANY] }
        },
        {
          path: 'chat',
          name: 'CompanyChat',
          component: () => import('@/views/company/chat/ChatPage.vue'),
          meta: { title: '消息', allowedRoles: [UserType.COMPANY] }
        },
        {
          path: 'chat/:sessionId',
          name: 'CompanyChatSession',
          component: () => import('@/views/company/chat/ChatPage.vue'),
          meta: { title: '消息', allowedRoles: [UserType.COMPANY] }
        },
        {
          path: 'statistics',
          name: 'CompanyStatistics',
          component: () => import('@/views/company/statistics/StatisticsDashboard.vue'),
          meta: { title: '数据分析', allowedRoles: [UserType.COMPANY] }
        }
      ]
    },
    
    // ========== 高校端页面 ==========
    {
      path: '/university',
      component: UniversityLayout,
      redirect: '/university/dashboard',
      meta: { requiresAuth: true, allowedRoles: [UserType.UNIVERSITY] },
      children: [
        {
          path: 'dashboard',
          name: 'UniversityDashboard',
          component: () => import('@/views/university/dashboard/index.vue'),
          meta: { title: '数据看板', allowedRoles: [UserType.UNIVERSITY] }
        },
        {
          path: 'students',
          name: 'UniversityStudents',
          component: () => import('@/views/university/students/index.vue'),
          meta: { title: '学生管理', allowedRoles: [UserType.UNIVERSITY] }
        },
        {
          path: 'monitor',
          name: 'UniversityMonitor',
          component: () => import('@/views/university/monitor/index.vue'),
          meta: { title: '求职监控', allowedRoles: [UserType.UNIVERSITY] }
        },
        {
          path: 'cooperation',
          name: 'UniversityCooperation',
          component: () => import('@/views/university/cooperation/index.vue'),
          meta: { title: '校企合作', allowedRoles: [UserType.UNIVERSITY] }
        },
        {
          path: 'profile',
          name: 'UniversityProfile',
          component: () => import('@/views/university/profile/index.vue'),
          meta: { title: '高校信息', allowedRoles: [UserType.UNIVERSITY] }
        },
        {
          path: 'announcements',
          name: 'UniversityAnnouncements',
          component: () => import('@/views/university/announcements/AnnouncementManage.vue'),
          meta: { title: '资讯管理', allowedRoles: [UserType.UNIVERSITY] }
        },
        {
          path: 'announcements/edit/:id?',
          name: 'UniversityAnnouncementEdit',
          component: () => import('@/views/university/announcements/AnnouncementEdit.vue'),
          meta: { title: '编辑资讯', allowedRoles: [UserType.UNIVERSITY] }
        }
      ]
    },

    // ========== 根路径重定向 ==========
    {
      path: '/',
      redirect: () => {
        const userType = parseInt(localStorage.getItem('userType') || '0')
        return getHomePathByUserType(userType)
      }
    },
    
    // ========== 404页面 ==========
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/auth/Login.vue'),
      meta: { title: '页面不存在', requiresAuth: false }
    }
  ]
})

/**
 * 路由守卫 - 检查登录状态和角色权限
 */
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userType = parseInt(localStorage.getItem('userType') || '0')
  
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 智慧就业服务平台`
  }
  
  // ========== 访问登录页面 ==========
  if (to.path === '/login' || to.path === '/register') {
    if (token && userType) {
      const homePath = getHomePathByUserType(userType)
      next(homePath)
      return
    }
    next()
    return
  }
  
  // ========== 检查是否需要登录 ==========
  if (to.meta.requiresAuth !== false && !token) {
    ElMessage.warning('请先登录')
    next('/login')
    return
  }
  
  // ========== 检查角色权限 ==========
  if (to.meta.allowedRoles && Array.isArray(to.meta.allowedRoles)) {
    const allowedRoles = to.meta.allowedRoles as number[]
    
    if (!allowedRoles.includes(userType)) {
      const roleName = getRoleNameByUserType(userType)
      const targetRoles = allowedRoles.map(r => getRoleNameByUserType(r)).join('、')
      
      ElMessage.error(`您是${roleName}，无权访问${targetRoles}页面`)
      
      const homePath = getHomePathByUserType(userType)
      next(homePath)
      return
    }
  }
  
  next()
})

/**
 * 路由后置守卫
 */
router.afterEach((to, from) => {
  window.scrollTo(0, 0)
})

export default router
