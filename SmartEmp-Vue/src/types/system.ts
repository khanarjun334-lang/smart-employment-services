// 系统用户
export interface SysUser {
  id?: number
  username: string
  password?: string
  email?: string
  phone?: string
  avatar?: string
  userType?: number // 1:求职�?2:企业 3:高校 4:管理�?
  status?: number // 1:启用 0:禁用
  createTime?: string
  updateTime?: string
}

// 角色
export interface SysRole {
  id?: number
  roleName: string
  roleKey: string
  roleSort?: number
  status?: number
  remark?: string
  createTime?: string
  updateTime?: string
}

// 权限
export interface SysPermission {
  id?: number
  permissionName: string
  permissionKey: string
  permissionType?: number // 1:菜单 2:按钮
  parentId?: number
  path?: string
  component?: string
  icon?: string
  orderNum?: number
  status?: number
  createTime?: string
  updateTime?: string
}
