import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { SysUser } from '@/types/system'

// 分页查询用户列表
export function getUserPage(params: PageQuery & { username?: string }) {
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
