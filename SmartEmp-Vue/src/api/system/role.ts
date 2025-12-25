import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { SysRole } from '@/types/system'

export function getRolePage(params: PageQuery & { roleName?: string }) {
  return request<Result<PageResult<SysRole>>>({
    url: '/admin/roles',
    method: 'get',
    params
  })
}

export function getRoleDetail(id: number) {
  return request<Result<SysRole>>({
    url: `/admin/roles/${id}`,
    method: 'get'
  })
}

export function createRole(data: SysRole) {
  return request<Result<void>>({
    url: '/admin/roles',
    method: 'post',
    data
  })
}

export function updateRole(id: number, data: SysRole) {
  return request<Result<void>>({
    url: `/admin/roles/${id}`,
    method: 'put',
    data
  })
}

export function deleteRole(id: number) {
  return request<Result<void>>({
    url: `/admin/roles/${id}`,
    method: 'delete'
  })
}
