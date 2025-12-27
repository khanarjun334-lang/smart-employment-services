import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { SysUser } from '@/types/system'

// 用户查询参数
export interface UserQuery extends PageQuery {
  username?: string
  email?: string
  phone?: string
  userType?: number
  status?: number
}

// 分页查询用户列表
export function getUserPage(params: UserQuery) {
  return request<Result<PageResult<SysUser>>>({
    url: '/admin/users',
    method: 'get',
    params
  })
}

// 获取用户详情
export function getUserDetail(id: number) {
  return request<Result<SysUser>>({
    url: `/admin/users/${id}`,
    method: 'get'
  })
}

// 新增用户
export function createUser(data: SysUser) {
  return request<Result<void>>({
    url: '/admin/users',
    method: 'post',
    data
  })
}

// 修改用户
export function updateUser(id: number, data: SysUser) {
  return request<Result<void>>({
    url: `/admin/users/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id: number) {
  return request<Result<void>>({
    url: `/admin/users/${id}`,
    method: 'delete'
  })
}

// 批量删除用户
export function batchDeleteUsers(ids: number[]) {
  return request<Result<void>>({
    url: '/admin/users/batch',
    method: 'delete',
    data: ids
  })
}

// 批量修改用户状�?
export function batchUpdateUserStatus(ids: number[], status: number) {
  return request<Result<void>>({
    url: '/admin/users/batch/status',
    method: 'put',
    data: { ids, status }
  })
}

// 导出用户数据
export function exportUsers(params?: UserQuery) {
  return request({
    url: '/admin/users/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导入用户数据
export function importUsers(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request<Result<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/admin/users/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载导入模板
export function downloadTemplate() {
  return request({
    url: '/admin/users/template',
    method: 'get',
    responseType: 'blob'
  })
}
