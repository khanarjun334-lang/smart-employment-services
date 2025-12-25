import 'vue-router'

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    requiresAuth?: boolean
    allowedRoles?: number[] // 允许访问的角色: 1-求职者, 2-企业, 3-高校, 4-管理员
  }
}
