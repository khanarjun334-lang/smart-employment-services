import request from '@/utils/request'
import type { Result, PageResult, PageQuery } from '@/types/common'
import type { SysPermission } from '@/types/system'

export function getPermissionPage(params: PageQuery & { permissionName?: string }) {
  return request<Result<PageResult<SysPermission>>>({
    url: '/admin/permissions',
    method: 'get',
    params
  })
}

export function getPermissionDetail(id: number) {
  return request<Result<SysPermission>>({
    url: `/admin/permissions/${id}`,
    method: 'get'
  })
}

export function createPermission(data: SysPermission) {
  return request<Result<void>>({
    url: '/admin/permissions',
    method: 'post',
    data
  })
}

export function updatePermission(id: number, data: SysPermission) {
  return request<Result<void>>({
    url: `/admin/permissions/${id}`,
    method: 'put',
    data
  })
}

export function deletePermission(id: number) {
  return request<Result<void>>({
    url: `/admin/permissions/${id}`,
    method: 'delete'
  })
}
